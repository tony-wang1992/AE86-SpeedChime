import SwiftUI
import CoreLocation

struct ContentView: View {
    @EnvironmentObject private var speedManager: SpeedMonitorManager
    @State private var showSettings = false

    private var speedIntensity: Double {
        min(1.0, max(0.0, speedManager.displayedSpeedKmh / max(1.0, speedManager.speedThresholdKmh)))
    }

    var body: some View {
        ZStack {
            // Base Touge night black + manga speed lines
            MangaTheme.inkBlack.ignoresSafeArea()
            MangaSpeedLinesView(intensity: speedIntensity, isDanger: speedManager.isOverspeed)

            // Red edge vignette flash when overspeed
            if speedManager.isOverspeed {
                Rectangle()
                    .stroke(MangaTheme.truenoRed.opacity(speedManager.chimePulse ? 0.95 : 0.45), lineWidth: 10)
                    .ignoresSafeArea()
                    .allowsHitTesting(false)
            }

            GeometryReader { geo in
                let gaugeScale = min(1.0, max(0.80, (geo.size.height - 340.0) / 305.0))
                VStack(spacing: geo.size.height < 760 ? 10 : 14) {
                    headerBanner
                    Spacer(minLength: 2)
                    gaugePanel(scale: gaugeScale)
                    telemetryRow
                    alertStatusBanner
                    if speedManager.isDemoMode {
                        demoSliderPanel
                    }
                    if let errorMsg = speedManager.lastErrorMessage {
                        Text(errorMsg)
                            .font(.system(size: 12, weight: .bold))
                            .foregroundColor(MangaTheme.amberGlow)
                            .multilineTextAlignment(.center)
                            .padding(.horizontal, 12)
                    }
                    Spacer(minLength: 2)
                    controlButtons
                }
                .padding(.horizontal, 16)
                .padding(.vertical, geo.size.height < 760 ? 8 : 12)
                .frame(width: geo.size.width, height: geo.size.height)
            }
        }
        .sheet(isPresented: $showSettings) {
            SettingsView()
                .environmentObject(speedManager)
        }
    }

    // MARK: - Top Fujiwara Tofu Shop Manga Header
    private var headerBanner: some View {
        MangaPanel(
            borderColor: speedManager.isOverspeed ? MangaTheme.truenoRed : MangaTheme.paperWhite,
            fillColor: MangaTheme.paperWhite
        ) {
            HStack {
                VStack(alignment: .leading, spacing: 2) {
                    Text("藤原とうふ店（自家用）")
                        .font(.system(size: 18, weight: .black))
                        .foregroundColor(MangaTheme.inkBlack)
                    HStack(spacing: 6) {
                        Circle()
                            .fill(statusDotColor)
                            .frame(width: 8, height: 8)
                        Text(statusLabel)
                            .font(.system(size: 11, weight: .heavy, design: .monospaced))
                            .foregroundColor(MangaTheme.inkBlack.opacity(0.78))
                    }
                }
                Spacer()
                Button {
                    showSettings = true
                } label: {
                    HStack(spacing: 4) {
                        Image(systemName: "gearshape.fill")
                        Text("设置")
                            .font(.system(size: 13, weight: .black))
                    }
                    .foregroundColor(MangaTheme.paperWhite)
                    .padding(.horizontal, 12)
                    .padding(.vertical, 8)
                    .background(MangaTheme.inkBlack)
                }
            }
            .padding(.horizontal, 14)
            .padding(.vertical, 10)
        }
    }

    // MARK: - Center Speedometer Panel
    private func gaugePanel(scale: CGFloat) -> some View {
        MangaPanel(
            borderColor: speedManager.isOverspeed ? MangaTheme.truenoRed : MangaTheme.paperWhite,
            fillColor: MangaTheme.panelDark.opacity(0.92)
        ) {
            VStack(spacing: 0) {
                HStack {
                    Text("INITIAL D // SPEED CHIME")
                        .font(.system(size: 10, weight: .black, design: .monospaced))
                        .foregroundColor(MangaTheme.dimGray)
                    Spacer()
                    Text(speedManager.customSoundName ?? "AE86 定制叮叮声")
                        .font(.system(size: 10, weight: .bold))
                        .foregroundColor(MangaTheme.amberGlow)
                        .lineLimit(1)
                }
                .padding(.horizontal, 14)
                .padding(.top, 10)

                AE86SpeedGaugeView(
                    speedKmh: speedManager.displayedSpeedKmh,
                    thresholdKmh: speedManager.speedThresholdKmh,
                    isOverspeed: speedManager.isOverspeed,
                    chimePulse: speedManager.chimePulse
                )
                .scaleEffect(scale)
                .frame(height: 300 * scale)
            }
            .frame(maxWidth: .infinity)
            .padding(.bottom, 8)
        }
    }

    // MARK: - Telemetry Strip
    private var telemetryRow: some View {
        HStack(spacing: 10) {
            telemetryCell(
                title: "预警车速",
                value: "\(Int(speedManager.speedThresholdKmh))",
                unit: "KM/H",
                accent: MangaTheme.truenoRed
            )
            telemetryCell(
                title: "本次极速",
                value: "\(Int(round(speedManager.maxSpeedKmh)))",
                unit: "KM/H",
                accent: MangaTheme.amberGlow
            )
            .onTapGesture {
                speedManager.resetMaxSpeed()
            }
            telemetryCell(
                title: "GPS 精度",
                value: speedManager.gpsAccuracy >= 0 ? "±\(Int(speedManager.gpsAccuracy))" : "--",
                unit: "M",
                accent: MangaTheme.paperWhite
            )
        }
    }

    private func telemetryCell(title: String, value: String, unit: String, accent: Color) -> some View {
        MangaPanel(borderColor: MangaTheme.paperWhite.opacity(0.85), fillColor: MangaTheme.panelDark) {
            VStack(spacing: 3) {
                Text(title)
                    .font(.system(size: 11, weight: .bold))
                    .foregroundColor(MangaTheme.dimGray)
                HStack(alignment: .firstTextBaseline, spacing: 2) {
                    Text(value)
                        .font(.system(size: 22, weight: .black, design: .rounded))
                        .italic()
                        .foregroundColor(accent)
                        .monospacedDigit()
                    Text(unit)
                        .font(.system(size: 10, weight: .bold, design: .monospaced))
                        .foregroundColor(MangaTheme.dimGray)
                }
            }
            .frame(maxWidth: .infinity)
            .padding(.vertical, 10)
        }
    }

    // MARK: - Indoor Demo Mode Slider
    private var demoSliderPanel: some View {
        MangaPanel(borderColor: MangaTheme.amberGlow, fillColor: MangaTheme.panelDark) {
            VStack(alignment: .leading, spacing: 6) {
                HStack {
                    Text("模拟测速（室内测试用）")
                        .font(.system(size: 12, weight: .black))
                        .foregroundColor(MangaTheme.amberGlow)
                    Spacer()
                    Text("\(Int(speedManager.demoSpeedKmh)) km/h")
                        .font(.system(size: 13, weight: .black, design: .monospaced))
                        .foregroundColor(MangaTheme.paperWhite)
                }
                Slider(value: $speedManager.demoSpeedKmh, in: 0...180, step: 1)
                    .tint(MangaTheme.truenoRed)
            }
            .padding(.horizontal, 12)
            .padding(.vertical, 10)
        }
    }

    // MARK: - Yellow Ready / Red Overspeed Manga Banner (Image 2)
    private var alertStatusBanner: some View {
        let isDanger = speedManager.isOverspeed
        return HStack(spacing: 6) {
            Image(systemName: isDanger ? "bell.and.waves.left.and.right.fill" : "exclamationmark.triangle.fill")
                .font(.system(size: 13, weight: .black))
            Text(
                isDanger
                    ? "超速预警！キンコン！叮叮叮！"
                    : "极速提示音已就绪 · 超过\(Int(speedManager.speedThresholdKmh))km/h触发叮叮声！"
            )
            .font(.system(size: 12, weight: .black))
            .lineLimit(1)
        }
        .foregroundColor(isDanger ? MangaTheme.paperWhite : MangaTheme.inkBlack)
        .frame(maxWidth: .infinity)
        .padding(.vertical, 8)
        .padding(.horizontal, 10)
        .background(isDanger ? MangaTheme.truenoRed : MangaTheme.amberGlow)
        .overlay(Rectangle().stroke(MangaTheme.inkBlack, lineWidth: 2))
        .scaleEffect(isDanger && speedManager.chimePulse ? 1.03 : 1.0)
        .animation(.easeOut(duration: 0.14), value: speedManager.chimePulse)
    }

    // MARK: - Bottom Action Buttons
    private var controlButtons: some View {
        VStack(spacing: 10) {
            Button {
                speedManager.toggleMonitoring()
            } label: {
                ZStack {
                    // Manga speed-line accents on left & right of white CTA button
                    if !speedManager.isMonitoring {
                        Canvas { ctx, sz in
                            for i in 0..<7 {
                                let y = sz.height * (0.12 + Double(i) * 0.125)
                                var lp = Path()
                                lp.move(to: CGPoint(x: 0, y: y))
                                lp.addLine(to: CGPoint(x: sz.width * 0.20, y: sz.height * 0.5))
                                ctx.stroke(lp, with: .color(.black.opacity(0.28)), lineWidth: 1.2)

                                var rp = Path()
                                rp.move(to: CGPoint(x: sz.width, y: y))
                                rp.addLine(to: CGPoint(x: sz.width * 0.80, y: sz.height * 0.5))
                                ctx.stroke(rp, with: .color(.black.opacity(0.28)), lineWidth: 1.2)
                            }
                        }
                    }

                    HStack(spacing: 8) {
                        Image(systemName: speedManager.isMonitoring ? "stop.fill" : "sparkles")
                        Text(speedManager.isMonitoring ? "停止监测（后台运行中）" : "开始监测车速")
                            .font(.system(size: 17, weight: .black))
                            .italic()
                    }
                    .foregroundColor(speedManager.isMonitoring ? MangaTheme.paperWhite : MangaTheme.inkBlack)
                }
                .frame(maxWidth: .infinity)
                .frame(height: 52)
                .background(speedManager.isMonitoring ? MangaTheme.truenoRed : MangaTheme.paperWhite)
                .overlay(Rectangle().stroke(MangaTheme.paperWhite, lineWidth: 2.5))
            }

            HStack(spacing: 10) {
                Button {
                    speedManager.playChimeOnce()
                } label: {
                    HStack(spacing: 6) {
                        Image(systemName: "speaker.wave.2.fill")
                        Text("试听提示音")
                            .font(.system(size: 13, weight: .black))
                    }
                    .foregroundColor(MangaTheme.paperWhite)
                    .frame(maxWidth: .infinity)
                    .padding(.vertical, 11)
                    .background(MangaTheme.panelDark)
                    .overlay(Rectangle().stroke(MangaTheme.paperWhite.opacity(0.75), lineWidth: 2))
                }

                Button {
                    speedManager.isDemoMode.toggle()
                    if !speedManager.isDemoMode {
                        speedManager.demoSpeedKmh = 0
                    }
                } label: {
                    HStack(spacing: 6) {
                        Image(systemName: speedManager.isDemoMode ? "gauge.with.dots.needle.67percent" : "slider.horizontal.3")
                        Text(speedManager.isDemoMode ? "关闭模拟" : "模拟测速")
                            .font(.system(size: 13, weight: .black))
                    }
                    .foregroundColor(speedManager.isDemoMode ? MangaTheme.inkBlack : MangaTheme.amberGlow)
                    .frame(maxWidth: .infinity)
                    .padding(.vertical, 11)
                    .background(speedManager.isDemoMode ? MangaTheme.amberGlow : MangaTheme.panelDark)
                    .overlay(Rectangle().stroke(MangaTheme.amberGlow, lineWidth: 2))
                }
            }
        }
    }

    private var statusDotColor: Color {
        if speedManager.isDemoMode { return MangaTheme.amberGlow }
        if speedManager.isMonitoring { return Color.green }
        return MangaTheme.dimGray
    }

    private var statusLabel: String {
        if speedManager.isDemoMode { return "DEMO 模拟 · 灵动岛与后台已激活" }
        if speedManager.isMonitoring {
            if speedManager.isCarPlayConnected {
                return "CarPlay/车载音频 · 后台保活监测中"
            }
            if speedManager.authorizationStatus == .authorizedAlways {
                return "GPS 监测中 · 灵动岛与后台保活"
            }
            return "GPS 监测中 · 建议设为“始终允许定位”"
        }
        return "待机中 · 点击下方开始监测"
    }
}
