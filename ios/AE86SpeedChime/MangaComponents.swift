import SwiftUI

// MARK: - Initial D Manga Color Palette
enum MangaTheme {
    static let inkBlack = Color(red: 0.05, green: 0.05, blue: 0.06)
    static let panelDark = Color(red: 0.10, green: 0.10, blue: 0.12)
    static let paperWhite = Color(red: 0.96, green: 0.96, blue: 0.94)
    static let truenoRed = Color(red: 0.90, green: 0.12, blue: 0.17)
    static let amberGlow = Color(red: 1.00, green: 0.76, blue: 0.08)
    static let engineOrange = Color(red: 1.00, green: 0.62, blue: 0.05)
    static let dimGray = Color(red: 0.55, green: 0.55, blue: 0.58)
}

// MARK: - Manga Radial Speed Lines Background
struct MangaSpeedLinesView: View {
    let intensity: Double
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

// MARK: - Check Engine Warning Icon (Vector)
struct CheckEngineIcon: View {
    let isLit: Bool
    let isFlashBright: Bool

    var body: some View {
        Canvas { context, size in
            let w = size.width
            let h = size.height
            let color: Color = isLit
                ? (isFlashBright ? MangaTheme.amberGlow : MangaTheme.engineOrange)
                : MangaTheme.dimGray.opacity(0.24)

            var bodyPath = Path()
            // Top cap & neck
            bodyPath.move(to: CGPoint(x: w * 0.34, y: h * 0.16))
            bodyPath.addLine(to: CGPoint(x: w * 0.62, y: h * 0.16))
            bodyPath.move(to: CGPoint(x: w * 0.48, y: h * 0.16))
            bodyPath.addLine(to: CGPoint(x: w * 0.48, y: h * 0.30))

            // Main engine block silhouette
            bodyPath.move(to: CGPoint(x: w * 0.24, y: h * 0.32))
            bodyPath.addLine(to: CGPoint(x: w * 0.68, y: h * 0.32))
            bodyPath.addLine(to: CGPoint(x: w * 0.75, y: h * 0.44))
            bodyPath.addLine(to: CGPoint(x: w * 0.86, y: h * 0.44))
            bodyPath.addLine(to: CGPoint(x: w * 0.90, y: h * 0.50))
            bodyPath.addLine(to: CGPoint(x: w * 0.90, y: h * 0.74))
            bodyPath.addLine(to: CGPoint(x: w * 0.86, y: h * 0.80))
            bodyPath.addLine(to: CGPoint(x: w * 0.74, y: h * 0.80))
            bodyPath.addLine(to: CGPoint(x: w * 0.68, y: h * 0.88))
            bodyPath.addLine(to: CGPoint(x: w * 0.32, y: h * 0.88))
            bodyPath.addLine(to: CGPoint(x: w * 0.24, y: h * 0.76))
            bodyPath.closeSubpath()

            // Left intake pipe
            bodyPath.move(to: CGPoint(x: w * 0.12, y: h * 0.40))
            bodyPath.addLine(to: CGPoint(x: w * 0.12, y: h * 0.72))
            bodyPath.move(to: CGPoint(x: w * 0.12, y: h * 0.56))
            bodyPath.addLine(to: CGPoint(x: w * 0.24, y: h * 0.56))

            if isLit {
                context.fill(bodyPath, with: .color(color.opacity(isFlashBright ? 0.32 : 0.16)))
            }
            context.stroke(
                bodyPath,
                with: .color(color),
                style: StrokeStyle(lineWidth: 2.4, lineCap: .round, lineJoin: .round)
            )
        }
        .frame(width: 44, height: 30)
        .shadow(
            color: isLit ? MangaTheme.engineOrange.opacity(isFlashBright ? 0.95 : 0.55) : .clear,
            radius: isFlashBright ? 10 : 5
        )
    }
}

// MARK: - Manga AE86 Car Silhouette (Rides Outer Rim)
struct AE86RimCarView: View {
    let isOverspeed: Bool

    var body: some View {
        Canvas { context, size in
            let w = size.width
            let h = size.height

            // Panda White upper body
            var upper = Path()
            upper.move(to: CGPoint(x: w * 0.06, y: h * 0.64))
            upper.addLine(to: CGPoint(x: w * 0.14, y: h * 0.36))
            upper.addLine(to: CGPoint(x: w * 0.32, y: h * 0.18))
            upper.addLine(to: CGPoint(x: w * 0.60, y: h * 0.18))
            upper.addLine(to: CGPoint(x: w * 0.74, y: h * 0.42))
            upper.addLine(to: CGPoint(x: w * 0.94, y: h * 0.48))
            upper.addLine(to: CGPoint(x: w * 0.96, y: h * 0.68))
            upper.addLine(to: CGPoint(x: w * 0.06, y: h * 0.68))
            upper.closeSubpath()

            context.fill(upper, with: .color(MangaTheme.paperWhite))
            context.stroke(upper, with: .color(.black), lineWidth: 1.8)

            // Black lower two-tone panda trim
            let lowerRect = CGRect(x: w * 0.06, y: h * 0.56, width: w * 0.90, height: h * 0.15)
            context.fill(Path(lowerRect), with: .color(Color(red: 0.10, green: 0.10, blue: 0.12)))

            // Side windows
            var windows = Path()
            windows.move(to: CGPoint(x: w * 0.22, y: h * 0.42))
            windows.addLine(to: CGPoint(x: w * 0.34, y: h * 0.24))
            windows.addLine(to: CGPoint(x: w * 0.58, y: h * 0.24))
            windows.addLine(to: CGPoint(x: w * 0.68, y: h * 0.42))
            windows.closeSubpath()
            context.fill(windows, with: .color(Color(red: 0.16, green: 0.18, blue: 0.22)))
            context.stroke(windows, with: .color(.black), lineWidth: 1.2)

            // Pop-up headlight glow
            let headlight = CGRect(x: w * 0.87, y: h * 0.41, width: w * 0.09, height: h * 0.10)
            context.fill(Path(roundedRect: headlight, cornerRadius: 1.5), with: .color(MangaTheme.amberGlow))

            // Rear taillight
            let tail = CGRect(x: w * 0.04, y: h * 0.48, width: w * 0.06, height: h * 0.09)
            context.fill(Path(tail), with: .color(MangaTheme.truenoRed))

            // Wheels (rear & front)
            for cx in [w * 0.24, w * 0.77] {
                let outerWheel = CGRect(x: cx - h * 0.17, y: h * 0.58, width: h * 0.34, height: h * 0.34)
                let rim = CGRect(x: cx - h * 0.09, y: h * 0.66, width: h * 0.18, height: h * 0.18)
                context.fill(Path(ellipseIn: outerWheel), with: .color(.black))
                context.stroke(Path(ellipseIn: outerWheel), with: .color(MangaTheme.paperWhite.opacity(0.6)), lineWidth: 1.0)
                context.fill(Path(ellipseIn: rim), with: .color(Color(white: 0.72)))
            }

            if isOverspeed {
                // Subtle headlight beam flash
                var beam = Path()
                beam.move(to: CGPoint(x: w * 0.96, y: h * 0.45))
                beam.addLine(to: CGPoint(x: w * 1.0, y: h * 0.38))
                beam.addLine(to: CGPoint(x: w * 1.0, y: h * 0.56))
                beam.closeSubpath()
                context.fill(beam, with: .color(MangaTheme.amberGlow.opacity(0.55)))
            }
        }
        .frame(width: 66, height: 32)
        .shadow(color: .black.opacity(0.8), radius: 3, x: 0, y: 2)
    }
}

// MARK: - Image-2 Mechanical + Manga Speedometer with Orbiting AE86 & Dynamic Smoke
struct AE86SpeedGaugeView: View {
    let speedKmh: Double
    let thresholdKmh: Double
    let isOverspeed: Bool
    let chimePulse: Bool

    private let maxGaugeSpeed: Double = 180.0
    private let startAngleDeg: Double = 135.0
    private let sweepAngleDeg: Double = 270.0

    private func angleDeg(for speed: Double) -> Double {
        let clamped = min(maxGaugeSpeed, max(0.0, speed))
        return startAngleDeg + (clamped / maxGaugeSpeed) * sweepAngleDeg
    }

    var body: some View {
        TimelineView(.animation(minimumInterval: 1.0 / 30.0)) { timeline in
            let t = timeline.date.timeIntervalSinceReferenceDate
            let engineFlashBright = isOverspeed && (sin(t * 10.0) > 0 || chimePulse)
            let speedAngle = angleDeg(for: speedKmh)
            let speedRad = speedAngle * .pi / 180.0
            let thresholdAngle = angleDeg(for: thresholdKmh)

            ZStack {
                Canvas { context, size in
                    let center = CGPoint(x: size.width / 2, y: size.height / 2 + 8)
                    let dialRadius = min(size.width, size.height) * 0.365
                    let rimOuterRadius = dialRadius + 14

                    // 1. Drift tire skid marks + dynamic white smoke trailing behind the kicked-out rear tires
                    let smokeDensity = max(0.32, min(1.0, speedKmh / 120.0 + 0.32))
                    var skidArc = Path()
                    skidArc.addArc(
                        center: center,
                        radius: rimOuterRadius + 6,
                        startAngle: .degrees(speedAngle - (28.0 + smokeDensity * 26.0)),
                        endAngle: .degrees(speedAngle - 6.0),
                        clockwise: false
                    )
                    context.stroke(
                        skidArc,
                        with: .color(Color.black.opacity(0.45 * smokeDensity)),
                        style: StrokeStyle(lineWidth: 5, lineCap: .round, dash: [6, 4])
                    )

                    let puffCount = 12
                    for i in 0..<puffCount {
                        let phase = (t * (1.25 + smokeDensity * 1.45) + Double(i) / Double(puffCount))
                            .truncatingRemainder(dividingBy: 1.0)
                        // Trail counter-clockwise from kicked-out tail along the outer rim
                        let trailDeg = speedAngle - 10.0 - phase * (42.0 + smokeDensity * 38.0)
                        let trailRad = trailDeg * .pi / 180.0
                        let wobble = sin(t * 4.5 + Double(i) * 1.7) * (3.5 + phase * 6.5)
                        let smokeR = rimOuterRadius + 10.0 + phase * 16.0 + wobble
                        let puffCenter = CGPoint(
                            x: center.x + CGFloat(cos(trailRad) * smokeR),
                            y: center.y + CGFloat(sin(trailRad) * smokeR)
                        )
                        let puffRadius = CGFloat(7.0 + phase * (14.0 * smokeDensity))
                        let alpha = (1.0 - phase) * (0.52 + smokeDensity * 0.40)

                        let puffRect = CGRect(
                            x: puffCenter.x - puffRadius,
                            y: puffCenter.y - puffRadius,
                            width: puffRadius * 2,
                            height: puffRadius * 2
                        )
                        context.fill(
                            Path(ellipseIn: puffRect),
                            with: .color(MangaTheme.paperWhite.opacity(alpha))
                        )
                        if phase < 0.65 {
                            context.stroke(
                                Path(ellipseIn: puffRect),
                                with: .color(Color.black.opacity(alpha * 0.35)),
                                lineWidth: 1.0
                            )
                        }
                    }

                    // 2. Outer metallic-manga bezel ring
                    let outerRect = CGRect(
                        x: center.x - rimOuterRadius,
                        y: center.y - rimOuterRadius,
                        width: rimOuterRadius * 2,
                        height: rimOuterRadius * 2
                    )
                    context.fill(Path(ellipseIn: outerRect), with: .color(Color(white: 0.16)))
                    context.stroke(Path(ellipseIn: outerRect), with: .color(MangaTheme.paperWhite.opacity(0.75)), lineWidth: 2.2)

                    let dialRect = CGRect(
                        x: center.x - dialRadius,
                        y: center.y - dialRadius,
                        width: dialRadius * 2,
                        height: dialRadius * 2
                    )
                    context.fill(Path(ellipseIn: dialRect), with: .color(Color(red: 0.07, green: 0.07, blue: 0.09)))
                    context.stroke(Path(ellipseIn: dialRect), with: .color(MangaTheme.paperWhite), lineWidth: 2.4)

                    // 3. Red overspeed zone glow arc (thresholdKmh -> 180)
                    var redArc = Path()
                    redArc.addArc(
                        center: center,
                        radius: dialRadius - 12,
                        startAngle: .degrees(thresholdAngle),
                        endAngle: .degrees(startAngleDeg + sweepAngleDeg),
                        clockwise: false
                    )
                    context.stroke(
                        redArc,
                        with: .color(MangaTheme.truenoRed.opacity(isOverspeed ? 0.45 : 0.28)),
                        style: StrokeStyle(lineWidth: 20, lineCap: .butt)
                    )

                    // 4. Radial tick marks (0...180 every 2 km/h)
                    for step in stride(from: 0, through: 180, by: 2) {
                        let aDeg = angleDeg(for: Double(step))
                        let aRad = aDeg * .pi / 180.0
                        let isMajor = (step % 20 == 0)
                        let isMid = (step % 10 == 0) && !isMajor
                        let isRedZone = Double(step) >= thresholdKmh

                        let rOuter = dialRadius - 4
                        let rInner = dialRadius - (isMajor ? 18 : (isMid ? 13 : 9))
                        var tick = Path()
                        tick.move(to: CGPoint(x: center.x + CGFloat(cos(aRad) * rInner), y: center.y + CGFloat(sin(aRad) * rInner)))
                        tick.addLine(to: CGPoint(x: center.x + CGFloat(cos(aRad) * rOuter), y: center.y + CGFloat(sin(aRad) * rOuter)))

                        let tickColor: Color = isRedZone
                            ? MangaTheme.truenoRed
                            : (isMajor ? MangaTheme.paperWhite : MangaTheme.paperWhite.opacity(0.65))
                        context.stroke(tick, with: .color(tickColor), lineWidth: isMajor ? 2.6 : (isMid ? 1.6 : 1.0))

                        // Major speed labels
                        if isMajor {
                            let labelR = dialRadius - 32
                            let pt = CGPoint(
                                x: center.x + CGFloat(cos(aRad) * labelR),
                                y: center.y + CGFloat(sin(aRad) * labelR)
                            )
                            let text = Text("\(step)")
                                .font(.system(size: 13, weight: .black, design: .rounded))
                                .italic()
                                .foregroundColor(isRedZone ? MangaTheme.paperWhite : MangaTheme.paperWhite.opacity(0.92))
                            context.draw(text, at: pt, anchor: .center)
                        }
                    }

                    // 5. Sound wave arcs ((  0  )) on left and right of center number
                    let waveColor: Color = isOverspeed
                        ? (chimePulse ? MangaTheme.amberGlow : MangaTheme.truenoRed.opacity(0.85))
                        : MangaTheme.paperWhite.opacity(0.28)
                    for ring in 0..<3 {
                        let rWave = CGFloat(38 + ring * 9)
                        let waveAlpha = isOverspeed ? (1.0 - Double(ring) * 0.22) : (0.35 - Double(ring) * 0.08)
                        var leftWave = Path()
                        leftWave.addArc(center: CGPoint(x: center.x, y: center.y + 8), radius: rWave, startAngle: .degrees(145), endAngle: .degrees(215), clockwise: false)
                        context.stroke(leftWave, with: .color(waveColor.opacity(waveAlpha)), style: StrokeStyle(lineWidth: 2.2, lineCap: .round))

                        var rightWave = Path()
                        rightWave.addArc(center: CGPoint(x: center.x, y: center.y + 8), radius: rWave, startAngle: .degrees(-35), endAngle: .degrees(35), clockwise: false)
                        context.stroke(rightWave, with: .color(waveColor.opacity(waveAlpha)), style: StrokeStyle(lineWidth: 2.2, lineCap: .round))
                    }

                    // 6. Sharp white manga speedometer needle
                    let needleLength = dialRadius - 10
                    let tip = CGPoint(
                        x: center.x + CGFloat(cos(speedRad) * needleLength),
                        y: center.y + CGFloat(sin(speedRad) * needleLength)
                    )
                    let perpRad = speedRad + .pi / 2
                    let baseHalf: CGFloat = 5.0
                    let b1 = CGPoint(x: center.x + CGFloat(cos(perpRad) * baseHalf), y: center.y + CGFloat(sin(perpRad) * baseHalf))
                    let b2 = CGPoint(x: center.x - CGFloat(cos(perpRad) * baseHalf), y: center.y - CGFloat(sin(perpRad) * baseHalf))

                    var needle = Path()
                    needle.move(to: b1)
                    needle.addLine(to: tip)
                    needle.addLine(to: b2)
                    needle.closeSubpath()

                    context.fill(needle, with: .color(isOverspeed && chimePulse ? MangaTheme.amberGlow : MangaTheme.paperWhite))
                    context.stroke(needle, with: .color(.black), lineWidth: 1.5)
                }

                // 7. Orbiting AE86 car in dramatic Initial D drift posture (nose tucked in, tail kicked out)
                GeometryReader { geo in
                    let center = CGPoint(x: geo.size.width / 2, y: geo.size.height / 2 + 8)
                    let dialRadius = min(geo.size.width, geo.size.height) * 0.365
                    let carOrbitR = dialRadius + 25
                    let carPos = CGPoint(
                        x: center.x + CGFloat(cos(speedRad) * carOrbitR),
                        y: center.y + CGFloat(sin(speedRad) * carOrbitR)
                    )
                    let driftIntensity = min(1.0, max(0.0, speedKmh / 140.0))
                    let driftSlipAngle = 22.0 + driftIntensity * 12.0 + sin(t * 14.0) * (isOverspeed ? 2.2 : 0.8)
                    AE86RimCarView(isOverspeed: isOverspeed)
                        .rotationEffect(.degrees(speedAngle + 90 + driftSlipAngle))
                        .position(carPos)
                }

                // 8. Center Check Engine Light + Big Italic Digital Readout
                VStack(spacing: 2) {
                    CheckEngineIcon(isLit: isOverspeed, isFlashBright: engineFlashBright)
                        .padding(.bottom, 2)

                    ZStack {
                        Text("\(Int(round(speedKmh)))")
                            .font(.system(size: 66, weight: .black, design: .rounded))
                            .italic()
                            .foregroundColor(.black)
                            .offset(x: 3, y: 3)
                        Text("\(Int(round(speedKmh)))")
                            .font(.system(size: 66, weight: .black, design: .rounded))
                            .italic()
                            .foregroundColor(isOverspeed ? MangaTheme.truenoRed : MangaTheme.paperWhite)
                    }
                    .monospacedDigit()

                    Text("KM/H")
                        .font(.system(size: 16, weight: .black, design: .monospaced))
                        .italic()
                        .tracking(2)
                        .foregroundColor(isOverspeed ? MangaTheme.amberGlow : MangaTheme.paperWhite)
                }
                .offset(y: 4)
            }
            .frame(width: 318, height: 306)
        }
    }
}
