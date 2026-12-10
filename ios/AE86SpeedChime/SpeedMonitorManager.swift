import Foundation
import CoreLocation
import AVFoundation
import Combine
import UIKit

@MainActor
final class SpeedMonitorManager: NSObject, ObservableObject, CLLocationManagerDelegate {
    // MARK: - Published Telemetry State
    @Published var currentSpeedKmh: Double = 0.0
    @Published var maxSpeedKmh: Double = 0.0
    @Published var gpsAccuracy: Double = -1.0
    @Published var authorizationStatus: CLAuthorizationStatus = .notDetermined
    @Published var isMonitoring: Bool = false
    @Published var isOverspeed: Bool = false
    @Published var chimePulse: Bool = false
    @Published var isCarPlayConnected: Bool = false
    @Published var lastErrorMessage: String? = nil

    // MARK: - Demo Mode (for indoor testing without driving)
    @Published var isDemoMode: Bool = false {
        didSet {
            if isDemoMode {
                configureAudioSession()
                startBackgroundAudioKeepAlive()
                syncLiveActivity(startIfMissing: true, force: true)
                evaluateOverspeed(for: demoSpeedKmh)
            } else {
                evaluateOverspeed(for: currentSpeedKmh)
                if !isMonitoring {
                    stopBackgroundAudioKeepAlive()
                    LiveActivityCoordinator.shared.stop()
                }
            }
        }
    }
    @Published var demoSpeedKmh: Double = 0.0 {
        didSet {
            if isDemoMode {
                if demoSpeedKmh > maxSpeedKmh {
                    maxSpeedKmh = demoSpeedKmh
                }
                evaluateOverspeed(for: demoSpeedKmh)
            }
        }
    }

    // MARK: - User Settings (Persisted)
    @Published var speedThresholdKmh: Double {
        didSet {
            UserDefaults.standard.set(speedThresholdKmh, forKey: Keys.threshold)
            evaluateOverspeed(for: displayedSpeedKmh)
        }
    }

    @Published var chimeIntervalSeconds: Double {
        didSet {
            UserDefaults.standard.set(chimeIntervalSeconds, forKey: Keys.interval)
            if isOverspeed {
                restartChimeTimer()
            }
        }
    }

    @Published var chimeVolume: Float {
        didSet {
            UserDefaults.standard.set(chimeVolume, forKey: Keys.volume)
            audioPlayer?.volume = chimeVolume
        }
    }

    @Published var customSoundName: String? {
        didSet {
            UserDefaults.standard.set(customSoundName, forKey: Keys.customSoundName)
        }
    }

    var displayedSpeedKmh: Double {
        isDemoMode ? demoSpeedKmh : currentSpeedKmh
    }

    // MARK: - Private Properties
    private let locationManager = CLLocationManager()
    private var audioPlayer: AVAudioPlayer?
    private var keepAlivePlayer: AVAudioPlayer?
    private let chimeQueue = DispatchQueue(label: "com.fujiwara.ae86.chime", qos: .userInteractive)
    private var chimeDispatchTimer: DispatchSourceTimer?
    private var isAudioSessionConfigured: Bool = false
    private var smoothedSpeedKmh: Double = 0.0

    private enum Keys {
        static let threshold = "ae86_speed_threshold_kmh"
        static let interval = "ae86_chime_interval_sec"
        static let volume = "ae86_chime_volume"
        static let customSoundName = "ae86_custom_sound_name"
        static let customSoundFile = "ae86_custom_sound_filename"
    }

    // MARK: - Init
    override init() {
        let savedThreshold = UserDefaults.standard.object(forKey: Keys.threshold) as? Double
        self.speedThresholdKmh = savedThreshold ?? 120.0

        let savedInterval = UserDefaults.standard.object(forKey: Keys.interval) as? Double
        self.chimeIntervalSeconds = savedInterval ?? 1.20

        let savedVolume = UserDefaults.standard.object(forKey: Keys.volume) as? Float
        self.chimeVolume = savedVolume ?? 1.0

        self.customSoundName = UserDefaults.standard.string(forKey: Keys.customSoundName)

        super.init()

        locationManager.delegate = self
        locationManager.desiredAccuracy = kCLLocationAccuracyBestForNavigation
        locationManager.distanceFilter = kCLDistanceFilterNone
        locationManager.activityType = .automotiveNavigation
        locationManager.pausesLocationUpdatesAutomatically = false
        authorizationStatus = locationManager.authorizationStatus

        configureAudioSession()
        loadAudioPlayer()
        loadKeepAlivePlayer()
        refreshCarPlayRouteState()
        registerAudioSessionObservers()
    }

    // MARK: - Monitoring Controls
    func startMonitoring() {
        lastErrorMessage = nil
        configureAudioSession()

        let status = locationManager.authorizationStatus
        authorizationStatus = status

        if status == .notDetermined {
            locationManager.requestAlwaysAuthorization()
        } else if status == .denied || status == .restricted {
            lastErrorMessage = "定位权限未开启，请前往系统设置允许定位权限。"
            return
        }

        if hasBackgroundLocationMode() {
            locationManager.allowsBackgroundLocationUpdates = true
            locationManager.showsBackgroundLocationIndicator = true
        }

        locationManager.startUpdatingLocation()
        isMonitoring = true
        UIApplication.shared.isIdleTimerDisabled = true
        startBackgroundAudioKeepAlive()
        syncLiveActivity(startIfMissing: true, force: true)
    }

    func stopMonitoring() {
        locationManager.stopUpdatingLocation()
        isMonitoring = false
        currentSpeedKmh = 0.0
        smoothedSpeedKmh = 0.0
        if !isDemoMode {
            stopChimeLoop()
            isOverspeed = false
            stopBackgroundAudioKeepAlive()
            LiveActivityCoordinator.shared.stop()
        }
        UIApplication.shared.isIdleTimerDisabled = false
    }

    func toggleMonitoring() {
        if isMonitoring {
            stopMonitoring()
        } else {
            startMonitoring()
        }
    }

    func resetMaxSpeed() {
        maxSpeedKmh = displayedSpeedKmh
    }

    // MARK: - Audio Engine (Background & CarPlay Safe)
    private func configureAudioSession() {
        do {
            let session = AVAudioSession.sharedInstance()
            // Note: .playback natively routes to CarPlay, Bluetooth A2DP, and AirPlay.
            // Passing .allowBluetoothA2DP / .allowAirPlay to .playback causes OSStatus -50 (paramErr).
            try session.setCategory(.playback, mode: .default, options: [.mixWithOthers])
            try session.setActive(true)
            isAudioSessionConfigured = true
            if lastErrorMessage?.hasPrefix("音频会话初始化失败") == true {
                lastErrorMessage = nil
            }
            refreshCarPlayRouteState()
        } catch {
            // Avoid overwriting existing UI errors when re-activating in background
            if !isAudioSessionConfigured {
                lastErrorMessage = "音频会话初始化失败: \(error.localizedDescription)"
            }
        }
    }

    private func registerAudioSessionObservers() {
        NotificationCenter.default.addObserver(
            forName: AVAudioSession.interruptionNotification,
            object: nil,
            queue: .main
        ) { [weak self] notification in
            guard let userInfo = notification.userInfo,
                  let rawType = userInfo[AVAudioSessionInterruptionTypeKey] as? UInt,
                  let type = AVAudioSession.InterruptionType(rawValue: rawType) else { return }
            Task { @MainActor [weak self] in
                guard let self = self else { return }
                if type == .ended {
                    self.configureAudioSession()
                    if self.isMonitoring || self.isDemoMode {
                        self.startBackgroundAudioKeepAlive()
                    }
                    if self.isOverspeed {
                        self.startChimeLoop()
                    }
                }
            }
        }

        NotificationCenter.default.addObserver(
            forName: AVAudioSession.routeChangeNotification,
            object: nil,
            queue: .main
        ) { [weak self] _ in
            Task { @MainActor [weak self] in
                guard let self = self else { return }
                self.refreshCarPlayRouteState()
                if self.isMonitoring || self.isDemoMode {
                    self.configureAudioSession()
                    self.startBackgroundAudioKeepAlive()
                }
                self.syncLiveActivity(startIfMissing: false, force: true)
            }
        }
    }

    private func refreshCarPlayRouteState() {
        let outputs = AVAudioSession.sharedInstance().currentRoute.outputs
        isCarPlayConnected = outputs.contains { output in
            output.portType == .carAudio || output.portType == .bluetoothA2DP
        }
    }

    private func loadKeepAlivePlayer() {
        guard let url = Bundle.main.url(forResource: "silent_keepalive", withExtension: "wav") else { return }
        if let player = try? AVAudioPlayer(contentsOf: url) {
            player.numberOfLoops = -1
            player.volume = 0.0
            player.prepareToPlay()
            keepAlivePlayer = player
        }
    }

    private func startBackgroundAudioKeepAlive() {
        if keepAlivePlayer == nil {
            loadKeepAlivePlayer()
        }
        guard let player = keepAlivePlayer else { return }
        if !player.isPlaying {
            player.volume = 0.0
            player.play()
        }
    }

    private func stopBackgroundAudioKeepAlive() {
        keepAlivePlayer?.stop()
    }

    private func syncLiveActivity(startIfMissing: Bool, force: Bool = false) {
        let speedInt = Int(round(displayedSpeedKmh))
        let thresholdInt = Int(round(speedThresholdKmh))
        if startIfMissing {
            LiveActivityCoordinator.shared.startIfSupported(
                speedKmh: speedInt,
                thresholdKmh: thresholdInt,
                isOverspeed: isOverspeed,
                isCarPlayAudioActive: isCarPlayConnected
            )
        } else {
            LiveActivityCoordinator.shared.updateIfNeeded(
                speedKmh: speedInt,
                thresholdKmh: thresholdInt,
                isOverspeed: isOverspeed,
                isCarPlayAudioActive: isCarPlayConnected,
                force: force
            )
        }
    }

    private func loadAudioPlayer() {
        var targetURL: URL?

        if let filename = UserDefaults.standard.string(forKey: Keys.customSoundFile) {
            let docURL = documentsDirectory().appendingPathComponent(filename)
            if FileManager.default.fileExists(atPath: docURL.path) {
                targetURL = docURL
            }
        }

        if targetURL == nil {
            targetURL = Bundle.main.url(forResource: "ae86_chime", withExtension: "wav")
        }

        guard let url = targetURL else {
            lastErrorMessage = "未找到提示音文件"
            return
        }

        do {
            let player = try AVAudioPlayer(contentsOf: url)
            player.volume = chimeVolume
            player.prepareToPlay()
            self.audioPlayer = player
        } catch {
            lastErrorMessage = "音频加载失败: \(error.localizedDescription)"
        }
    }

    func playChimeOnce() {
        if !isAudioSessionConfigured {
            configureAudioSession()
        }
        if audioPlayer == nil {
            loadAudioPlayer()
        }
        guard let player = audioPlayer else { return }
        player.currentTime = 0
        player.volume = chimeVolume
        if !player.play() {
            configureAudioSession()
            player.prepareToPlay()
            player.play()
        }

        chimePulse = true
        DispatchQueue.main.asyncAfter(deadline: .now() + 0.18) { [weak self] in
            self?.chimePulse = false
        }
    }

    func importCustomSound(from sourceURL: URL) {
        let accessed = sourceURL.startAccessingSecurityScopedResource()
        defer {
            if accessed {
                sourceURL.stopAccessingSecurityScopedResource()
            }
        }

        do {
            let ext = sourceURL.pathExtension.isEmpty ? "m4a" : sourceURL.pathExtension
            let destFilename = "custom_ae86_chime.\(ext)"
            let destURL = documentsDirectory().appendingPathComponent(destFilename)

            if FileManager.default.fileExists(atPath: destURL.path) {
                try FileManager.default.removeItem(at: destURL)
            }
            try FileManager.default.copyItem(at: sourceURL, to: destURL)

            // Verify playable
            let testPlayer = try AVAudioPlayer(contentsOf: destURL)
            testPlayer.volume = chimeVolume
            testPlayer.prepareToPlay()

            UserDefaults.standard.set(destFilename, forKey: Keys.customSoundFile)
            self.customSoundName = sourceURL.lastPathComponent
            self.audioPlayer = testPlayer
            self.lastErrorMessage = nil
            playChimeOnce()
        } catch {
            lastErrorMessage = "导入自定义音频失败: \(error.localizedDescription)"
        }
    }

    func resetToDefaultSound() {
        if let filename = UserDefaults.standard.string(forKey: Keys.customSoundFile) {
            let fileURL = documentsDirectory().appendingPathComponent(filename)
            try? FileManager.default.removeItem(at: fileURL)
        }
        UserDefaults.standard.removeObject(forKey: Keys.customSoundFile)
        self.customSoundName = nil
        loadAudioPlayer()
        playChimeOnce()
    }

    // MARK: - Overspeed Logic
    private func evaluateOverspeed(for speedKmh: Double) {
        let hysteresis: Double = 2.0
        var stateChanged = false
        if !isOverspeed && speedKmh >= speedThresholdKmh {
            isOverspeed = true
            stateChanged = true
            startChimeLoop()
        } else if isOverspeed && speedKmh < max(0, speedThresholdKmh - hysteresis) {
            isOverspeed = false
            stateChanged = true
            stopChimeLoop()
        }
        if isMonitoring || isDemoMode {
            syncLiveActivity(startIfMissing: isDemoMode && !isMonitoring, force: stateChanged)
        }
    }

    private func startChimeLoop() {
        stopChimeLoop()
        playChimeOnce()

        let intervalNs = UInt64(max(0.35, chimeIntervalSeconds) * 1_000_000_000)
        let timer = DispatchSource.makeTimerSource(queue: chimeQueue)
        timer.schedule(
            deadline: .now() + .nanoseconds(Int(intervalNs)),
            repeating: .nanoseconds(Int(intervalNs)),
            leeway: .milliseconds(30)
        )
        timer.setEventHandler { [weak self] in
            Task { @MainActor [weak self] in
                guard let self = self, self.isOverspeed else { return }
                self.playChimeOnce()
            }
        }
        timer.resume()
        chimeDispatchTimer = timer
    }

    private func restartChimeTimer() {
        if isOverspeed {
            startChimeLoop()
        }
    }

    private func stopChimeLoop() {
        chimeDispatchTimer?.cancel()
        chimeDispatchTimer = nil
    }

    // MARK: - CLLocationManagerDelegate
    nonisolated func locationManagerDidChangeAuthorization(_ manager: CLLocationManager) {
        let status = manager.authorizationStatus
        Task { @MainActor [weak self] in
            guard let self = self else { return }
            self.authorizationStatus = status
            if status == .authorizedWhenInUse {
                // Prompt upgrade to Always for background speed monitoring
                manager.requestAlwaysAuthorization()
            }
            if (status == .authorizedAlways || status == .authorizedWhenInUse) && self.isMonitoring {
                if self.hasBackgroundLocationMode() {
                    manager.allowsBackgroundLocationUpdates = true
                }
                manager.startUpdatingLocation()
            }
        }
    }

    nonisolated func locationManager(_ manager: CLLocationManager, didUpdateLocations locations: [CLLocation]) {
        guard let latest = locations.last else { return }
        Task { @MainActor [weak self] in
            guard let self = self else { return }
            self.gpsAccuracy = latest.horizontalAccuracy

            // Ignore invalid speed readings (CLLocation.speed < 0 means invalid)
            guard latest.speed >= 0, latest.horizontalAccuracy >= 0, latest.horizontalAccuracy < 65 else {
                return
            }

            let rawKmh = latest.speed * 3.6
            // Light EMA smoothing to reduce GPS jitter while remaining responsive
            if self.smoothedSpeedKmh == 0 {
                self.smoothedSpeedKmh = rawKmh
            } else {
                self.smoothedSpeedKmh = self.smoothedSpeedKmh * 0.35 + rawKmh * 0.65
            }

            self.currentSpeedKmh = self.smoothedSpeedKmh < 1.5 ? 0.0 : self.smoothedSpeedKmh

            if !self.isDemoMode {
                if self.currentSpeedKmh > self.maxSpeedKmh {
                    self.maxSpeedKmh = self.currentSpeedKmh
                }
                self.evaluateOverspeed(for: self.currentSpeedKmh)
            }
        }
    }

    nonisolated func locationManager(_ manager: CLLocationManager, didFailWithError error: Error) {
        Task { @MainActor [weak self] in
            self?.lastErrorMessage = "GPS 信号异常: \(error.localizedDescription)"
        }
    }

    // MARK: - Helpers
    private func documentsDirectory() -> URL {
        FileManager.default.urls(for: .documentDirectory, in: .userDomainMask)[0]
    }

    private func hasBackgroundLocationMode() -> Bool {
        guard let modes = Bundle.main.object(forInfoDictionaryKey: "UIBackgroundModes") as? [String] else {
            return false
        }
        return modes.contains("location")
    }
}
