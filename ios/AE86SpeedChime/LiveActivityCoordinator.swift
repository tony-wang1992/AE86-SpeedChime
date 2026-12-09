import Foundation
#if canImport(ActivityKit)
import ActivityKit
#endif

@MainActor
final class LiveActivityCoordinator {
    static let shared = LiveActivityCoordinator()

    private var lastUpdateTime: Date = .distantPast
    private var lastSpeed: Int = -1
    private var lastOverspeed: Bool = false

    #if canImport(ActivityKit)
    private var activeActivityStorage: Any?
    #endif

    private init() {}

    func startIfSupported(speedKmh: Int, thresholdKmh: Int, isOverspeed: Bool, isCarPlayAudioActive: Bool) {
        #if canImport(ActivityKit)
        guard #available(iOS 16.2, *) else { return }
        guard ActivityAuthorizationInfo().areActivitiesEnabled else { return }

        if activeActivityStorage != nil {
            updateIfNeeded(
                speedKmh: speedKmh,
                thresholdKmh: thresholdKmh,
                isOverspeed: isOverspeed,
                isCarPlayAudioActive: isCarPlayAudioActive,
                force: true
            )
            return
        }

        let attributes = AE86SpeedActivityAttributes(label: "AE86 TRUENO")
        let initialState = AE86SpeedActivityAttributes.ContentState(
            speedKmh: speedKmh,
            thresholdKmh: thresholdKmh,
            isOverspeed: isOverspeed,
            isCarPlayAudioActive: isCarPlayAudioActive
        )

        do {
            let content = ActivityContent(state: initialState, staleDate: nil)
            let activity = try Activity<AE86SpeedActivityAttributes>.request(
                attributes: attributes,
                content: content,
                pushType: nil
            )
            activeActivityStorage = activity
            lastUpdateTime = Date()
            lastSpeed = speedKmh
            lastOverspeed = isOverspeed
        } catch {
            // Live Activities may be unavailable on some sideloaded profiles; fail gracefully.
        }
        #endif
    }

    func updateIfNeeded(
        speedKmh: Int,
        thresholdKmh: Int,
        isOverspeed: Bool,
        isCarPlayAudioActive: Bool,
        force: Bool = false
    ) {
        #if canImport(ActivityKit)
        guard #available(iOS 16.2, *) else { return }
        guard let activity = activeActivityStorage as? Activity<AE86SpeedActivityAttributes> else { return }

        let now = Date()
        let stateChanged = (isOverspeed != lastOverspeed) || (abs(speedKmh - lastSpeed) >= 1)
        let elapsed = now.timeIntervalSince(lastUpdateTime)
        if !force && !stateChanged { return }
        if !force && isOverspeed == lastOverspeed && elapsed < 0.75 { return }

        lastUpdateTime = now
        lastSpeed = speedKmh
        lastOverspeed = isOverspeed

        let nextState = AE86SpeedActivityAttributes.ContentState(
            speedKmh: speedKmh,
            thresholdKmh: thresholdKmh,
            isOverspeed: isOverspeed,
            isCarPlayAudioActive: isCarPlayAudioActive
        )
        Task {
            let content = ActivityContent(state: nextState, staleDate: nil)
            await activity.update(content)
        }
        #endif
    }

    func stop() {
        #if canImport(ActivityKit)
        guard #available(iOS 16.2, *) else { return }
        guard let activity = activeActivityStorage as? Activity<AE86SpeedActivityAttributes> else { return }
        activeActivityStorage = nil
        Task {
            await activity.end(nil, dismissalPolicy: .immediate)
        }
        #endif
    }
}
