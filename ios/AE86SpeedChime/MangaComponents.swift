import SwiftUI

// MARK: - Initial D Manga Color Palette
enum MangaTheme {
    static let inkBlack = Color(red: 0.05, green: 0.05, blue: 0.06)
    static let panelDark = Color(red: 0.10, green: 0.10, blue: 0.12)
    static let paperWhite = Color(red: 0.96, green: 0.96, blue: 0.94)
    static let truenoRed = Color(red: 0.90, green: 0.12, blue: 0.17)
    static let amberGlow = Color(red: 1.00, green: 0.76, blue: 0.08)
    static let dimGray = Color(red: 0.55, green: 0.55, blue: 0.58)
}

// MARK: - Manga Radial Speed Lines Background
struct MangaSpeedLinesView: View {
    let intensity: Double // 0.0 ... 1.0
    let isDanger: Bool

    var body: some View {
        Canvas { context, size in
            let center = CGPoint(x: size.width * 0.5, y: size.height * 0.44)
            let maxRadius = hypot(size.width, size.height) * 0.72
            let lineCount = 48
            let innerRadius = max(110.0, 210.0 - intensity * 85.0)

            for i in 0..<lineCount {
                let angle = (Double(i) / Double(lineCount)) * 2.0 * .pi
                let jitter = Double((i * 17) % 11) * 6.0
                let rStart = innerRadius + jitter
                let start = CGPoint(
                    x: center.x + CGFloat(cos(angle) * rStart),
                    y: center.y + CGFloat(sin(angle) * rStart)
                )
                let end = CGPoint(
                    x: center.x + CGFloat(cos(angle) * maxRadius),
                    y: center.y + CGFloat(sin(angle) * maxRadius)
                )

                var path = Path()
                path.move(to: start)
                path.addLine(to: end)

                let baseOpacity = 0.07 + intensity * 0.24
                let color = isDanger
                    ? MangaTheme.truenoRed.opacity(baseOpacity + 0.12)
                    : MangaTheme.paperWhite.opacity(baseOpacity)
                let lineWidth: CGFloat = (i % 3 == 0) ? 2.2 : 1.0
                context.stroke(path, with: .color(color), lineWidth: lineWidth)
            }
        }
        .ignoresSafeArea()
        .allowsHitTesting(false)
    }
}

// MARK: - Manga Comic Panel Container
struct MangaPanel<Content: View>: View {
    var borderColor: Color = MangaTheme.paperWhite
    var fillColor: Color = MangaTheme.panelDark
    @ViewBuilder let content: Content

    var body: some View {
        content
            .background(fillColor)
            .overlay(
                Rectangle()
                    .stroke(borderColor, lineWidth: 2.5)
            )
            .background(
                Rectangle()
                    .fill(MangaTheme.inkBlack)
                    .offset(x: 4, y: 4)
            )
    }
}

// MARK: - AE86 Retro-Digital + Manga Arc Gauge
struct AE86SpeedGaugeView: View {
    let speedKmh: Double
    let thresholdKmh: Double
    let isOverspeed: Bool
    let chimePulse: Bool

    private let maxGaugeSpeed: Double = 200.0
    private let totalSegments: Int = 36

    var body: some View {
        ZStack {
            // Segmented retro AE86 digital arc
            ForEach(0..<totalSegments, id: \.self) { index in
                let fraction = Double(index) / Double(totalSegments - 1)
                let segmentSpeed = fraction * maxGaugeSpeed
                let isLit = speedKmh >= segmentSpeed && speedKmh > 0.5
                let isRedZone = segmentSpeed >= thresholdKmh

                // Arc spans from -215 deg to +35 deg (250 degrees total)
                let angleDeg = -215.0 + fraction * 250.0

                Capsule()
                    .fill(segmentColor(isLit: isLit, isRedZone: isRedZone))
                    .frame(width: isRedZone ? 6 : 5, height: isLit ? 24 : 16)
                    .offset(y: -128)
                    .rotationEffect(.degrees(angleDeg + 90))
            }

            // Threshold marker triangle
            let thresholdFraction = min(1.0, max(0.0, thresholdKmh / maxGaugeSpeed))
            let thresholdAngle = -215.0 + thresholdFraction * 250.0
            VStack(spacing: 2) {
                Image(systemName: "arrowtriangle.down.fill")
                    .font(.system(size: 12, weight: .black))
                    .foregroundColor(MangaTheme.truenoRed)
            }
            .offset(y: -152)
            .rotationEffect(.degrees(thresholdAngle + 90))

            // Center Digital Readout
            VStack(spacing: 2) {
                Text("AE86 TRUENO")
                    .font(.system(size: 11, weight: .black, design: .monospaced))
                    .tracking(2.5)
                    .foregroundColor(isOverspeed ? MangaTheme.truenoRed : MangaTheme.dimGray)

                ZStack {
                    // Manga ink shadow offset
                    Text("\(Int(round(speedKmh)))")
                        .font(.system(size: 92, weight: .black, design: .rounded))
                        .italic()
                        .foregroundColor(isOverspeed ? MangaTheme.truenoRed.opacity(0.65) : Color.black)
                        .offset(x: 4, y: 4)

                    Text("\(Int(round(speedKmh)))")
                        .font(.system(size: 92, weight: .black, design: .rounded))
                        .italic()
                        .foregroundColor(isOverspeed ? MangaTheme.truenoRed : MangaTheme.paperWhite)
                }
                .monospacedDigit()

                Text("KM/H")
                    .font(.system(size: 18, weight: .black, design: .monospaced))
                    .italic()
                    .tracking(3)
                    .foregroundColor(isOverspeed ? MangaTheme.amberGlow : MangaTheme.paperWhite.opacity(0.85))
            }

            // Overspeed Manga SFX Banner ("キンコン！")
            if isOverspeed {
                VStack {
                    Spacer()
                    HStack(spacing: 6) {
                        Image(systemName: "bell.and.waves.left.and.right.fill")
                        Text("キンコン！叮叮叮！")
                            .font(.system(size: 16, weight: .black))
                            .italic()
                    }
                    .foregroundColor(MangaTheme.paperWhite)
                    .padding(.horizontal, 14)
                    .padding(.vertical, 6)
                    .background(MangaTheme.truenoRed)
                    .overlay(Rectangle().stroke(MangaTheme.paperWhite, lineWidth: 2))
                    .rotationEffect(.degrees(-4))
                    .scaleEffect(chimePulse ? 1.12 : 1.0)
                    .animation(.easeOut(duration: 0.14), value: chimePulse)
                }
                .frame(height: 268)
            }
        }
        .frame(width: 310, height: 300)
    }

    private func segmentColor(isLit: Bool, isRedZone: Bool) -> Color {
        if !isLit {
            return isRedZone ? MangaTheme.truenoRed.opacity(0.22) : Color.white.opacity(0.14)
        }
        if isRedZone {
            return chimePulse ? MangaTheme.amberGlow : MangaTheme.truenoRed
        }
        return MangaTheme.paperWhite
    }
}
