import Shared
import SwiftUI

/// Throwaway smoke app: proves the shared Kotlin framework links and runs on iOS
/// (OpenSpec change add-ios-smoke-app). Phase 3 replaces it with the real app.
@main
struct ExpenseManagerSmokeApp: App {
    init() {
        // Starts the shared data layer (Koin, database, settings files) and seeds the default
        // categories and accounts on the first launch (OpenSpec change wire-koin-for-ios).
        SharedApp.shared.start()
    }

    var body: some Scene {
        WindowGroup {
            TabView {
                ContentView()
                    .tabItem { Label("Receipt", systemImage: "doc.text.viewfinder") }
                DataView()
                    .tabItem { Label("Data", systemImage: "tray.full") }
                SharedAppView()
                    .ignoresSafeArea(.keyboard)
                    .tabItem { Label("App", systemImage: "square.grid.2x2") }
            }
        }
    }
}
