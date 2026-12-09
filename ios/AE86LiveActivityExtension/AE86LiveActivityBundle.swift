import ActivityKit
import SwiftUI
import WidgetKit

@main
struct AE86LiveActivityBundle: WidgetBundle {
    var body: some Widget {
        if #available(iOS 16.2, *) {
            AE86SpeedLiveActivity()
        }
    }
}

@available(iOS 16.2, *)
struct AE86SpeedLiveActivity: Widget {
    private let inkBlack = Color(red: 0.05, green: 0.05, blue: 0.06)
    private let paperWhite = Color(red: 0.96, green: 0.96, blue: 0.94)
    private let truenoRed = Color(red: 0.90, green: 0.12, blue: 0.17)
    private let amberGlow = Color(red: 1.00, green: 0.76, blue: 0.08)

    var body: some WidgetConfiguration {
        ActivityConfiguration(for: AE86SpeedActivityAttributes.self) { context in
            // Lock Screen / Banner Live Activity UI
            lockScreenView(state: context.state)
                .activityBackgroundTint(inkBlack)
                .activitySystemActionForegroundColor(paperWhite)
        } dynamicIsland: { context in
            let state = context.state
            return DynamicIsland {
                DynamicIslandExpandedRegion(.leading) {
                    VStack(alignment: .leading, spacing: 2) {
                        Text("藤原とうふ店")
                            .font(.system(size: 12, weight: .black))
                            .foregroundColor(paperWhite)
                        HStack(spacing: 4) {
                            Text("AE86")
                                .font(.system(size: 10, weight: .black, design: .monospaced))
                                .foregroundColor(state.isOverspeed ? truenoRed : amberGlow)
                            if state.isCarPlayAudioActive {
                                Text("CAR")
                                    .font(.system(size: 8, weight: .black, design: .monospaced))
                                    .foregroundColor(inkBlack)
                                    .padding(.horizontal, 4)
                                    .padding(.vertical, 1)
                                    .background(amberGlow)
                            }
                        }
                    }
                    .padding(.leading, 4)
                }

                DynamicIslandExpandedRegion(.trailing) {
                    HStack(alignment: .firstTextBaseline, spacing: 2) {
                        Text("\(state.speedKmh)")
                            .font(.system(size: 30, weight: .black, design: .rounded))
                            .italic()
                            .monospacedDigit()
                            .foregroundColor(state.isOverspeed ? truenoRed : paperWhite)
                        Text("KM/H")
                            .font(.system(size: 9, weight: .black, design: .monospaced))
                            .foregroundColor(state.isOverspeed ? amberGlow : paperWhite.opacity(0.7))
                    }
                    .padding(.trailing, 4)
                }

                DynamicIslandExpandedRegion(.bottom) {
                    VStack(spacing: 6) {
                        segmentedSpeedBar(
                            speedKmh: state.speedKmh,
                            thresholdKmh: state.thresholdKmh,
                            isOverspeed: state.isOverspeed
                        )
                        HStack {
                            Text("预警 \(state.thresholdKmh) km/h")
                                .font(.system(size: 10, weight: .bold, design: .monospaced))
                                .foregroundColor(paperWhite.opacity(0.7))
                            Spacer()
                            if state.isOverspeed {
                                Label("キンコン！超速预警！", systemImage: "bell.and.waves.left.and.right.fill")
                                    .font(.system(size: 11, weight: .black))
                                    .italic()
                                    .foregroundColor(paperWhite)
                                    .padding(.horizontal, 8)
                                    .padding(.vertical, 2)
                                    .background(truenoRed)
                            } else {
                                Text("后台测速中")
                                    .font(.system(size: 10, weight: .bold))
                                    .foregroundColor(Color.green)
                            }
                        }
                    }
                    .padding(.horizontal, 4)
                    .padding(.top, 2)
                }
            } compactLeading: {
                HStack(spacing: 3) {
                    if state.isOverspeed {
                        Image(systemName: "bell.fill")
                            .font(.system(size: 10, weight: .black))
                            .foregroundColor(truenoRed)
                    }
                    Text("AE86")
                        .font(.system(size: 11, weight: .black, design: .monospaced))
                        .foregroundColor(state.isOverspeed ? truenoRed : paperWhite)
                }
                .padding(.leading, 2)
            } compactTrailing: {
                HStack(alignment: .firstTextBaseline, spacing: 1) {
                    Text("\(state.speedKmh)")
                        .font(.system(size: 14, weight: .black, design: .rounded))
                        .italic()
                        .monospacedDigit()
                        .foregroundColor(state.isOverspeed ? truenoRed : amberGlow)
                    Text("km")
                        .font(.system(size: 8, weight: .bold, design: .monospaced))
                        .foregroundColor(paperWhite.opacity(0.65))
                }
                .padding(.trailing, 2)
            } minimal: {
                Text("\(state.speedKmh)")
                    .font(.system(size: 12, weight: .black, design: .rounded))
                    .italic()
                    .monospacedDigit()
                    .foregroundColor(state.isOverspeed ? truenoRed : paperWhite)
            }
            .keylineTint(state.isOverspeed ? truenoRed : paperWhite)
        }
    }

    @ViewBuilder
    private func lockScreenView(state: AE86SpeedActivityAttributes.ContentState) -> some View {
        VStack(spacing: 8) {
            HStack {
                VStack(alignment: .leading, spacing: 2) {
                    Text("藤原とうふ店（自家用）")
                        .font(.system(size: 13, weight: .black))
                        .foregroundColor(paperWhite)
                    Text(state.isCarPlayAudioActive ? "CARPLAY / 车载音频已连接 · 后台监测" : "AE86 后台 GPS 测速中")
                        .font(.system(size: 10, weight: .bold, design: .monospaced))
                        .foregroundColor(paperWhite.opacity(0.65))
                }
                Spacer()
                HStack(alignment: .firstTextBaseline, spacing: 3) {
                    Text("\(state.speedKmh)")
                        .font(.system(size: 36, weight: .black, design: .rounded))
                        .italic()
                        .monospacedDigit()
                        .foregroundColor(state.isOverspeed ? truenoRed : paperWhite)
                    Text("KM/H")
                        .font(.system(size: 11, weight: .black, design: .monospaced))
                        .foregroundColor(state.isOverspeed ? amberGlow : paperWhite.opacity(0.7))
                }
            }

            segmentedSpeedBar(
                speedKmh: state.speedKmh,
                thresholdKmh: state.thresholdKmh,
                isOverspeed: state.isOverspeed
            )

            HStack {
                Text("预警阈值 \(state.thresholdKmh) km/h")
                    .font(.system(size: 10, weight: .bold, design: .monospaced))
                    .foregroundColor(paperWhite.opacity(0.7))
                Spacer()
                if state.isOverspeed {
                    Text("🔔 キンコン！叮叮叮！")
                        .font(.system(size: 11, weight: .black))
                        .italic()
                        .foregroundColor(paperWhite)
                        .padding(.horizontal, 8)
                        .padding(.vertical, 3)
                        .background(truenoRed)
                } else {
                    Text("正常行驶")
                        .font(.system(size: 10, weight: .bold))
                        .foregroundColor(Color.green)
                }
            }
        }
        .padding(14)
        .overlay(
            Rectangle()
                .stroke(state.isOverspeed ? truenoRed : paperWhite.opacity(0.4), lineWidth: 2)
        )
    }

    @ViewBuilder
    private func segmentedSpeedBar(speedKmh: Int, thresholdKmh: Int, isOverspeed: Bool) -> some View {
        let total = 16
        let maxSpeed = 200.0
        HStack(spacing: 3) {
            ForEach(0..<total, id: \.self) { idx in
                let segSpeed = (Double(idx + 1) / Double(total)) * maxSpeed
                let isLit = Double(speedKmh) >= segSpeed - 6.0 && speedKmh > 0
                let isRed = segSpeed >= Double(thresholdKmh)
                RoundedRectangle(cornerRadius: 1.5)
                    .fill(
                        !isLit
                            ? (isRed ? truenoRed.opacity(0.24) : Color.white.opacity(0.16))
                            : (isRed ? (isOverspeed ? truenoRed : amberGlow) : paperWhite)
                    )
                    .frame(height: isLit ? 8 : 5)
            }
        }
    }
}
