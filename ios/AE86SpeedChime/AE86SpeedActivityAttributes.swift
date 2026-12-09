import Foundation
#if canImport(ActivityKit)
import ActivityKit

@available(iOS 16.2, *)
public struct AE86SpeedActivityAttributes: ActivityAttributes {
    public struct ContentState: Codable, Hashable {
        public var speedKmh: Int
        public var thresholdKmh: Int
        public var isOverspeed: Bool
        public var isCarPlayAudioActive: Bool

        public init(
            speedKmh: Int,
            thresholdKmh: Int,
            isOverspeed: Bool,
            isCarPlayAudioActive: Bool
        ) {
            self.speedKmh = speedKmh
            self.thresholdKmh = thresholdKmh
            self.isOverspeed = isOverspeed
            self.isCarPlayAudioActive = isCarPlayAudioActive
        }
    }

    public var label: String

    public init(label: String = "AE86 TRUENO") {
        self.label = label
    }
}
#endif
