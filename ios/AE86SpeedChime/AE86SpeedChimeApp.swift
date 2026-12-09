import SwiftUI

@main
struct AE86SpeedChimeApp: App {
    @StateObject private var speedManager = SpeedMonitorManager()

    var body: some Scene {
        WindowGroup {
            ContentView()
                .environmentObject(speedManager)
                .preferredColorScheme(.dark)
        }
    }
}
