import Shared
import SwiftUI

/// Expense Manager for iOS (OpenSpec change add-ios-app): the shared Compose app is the only
/// screen. Every screen, the data layer and the platform services are Kotlin in `Shared`.
@main
struct ExpenseManagerApp: App {
    init() {
        // Starts the shared data layer (Koin, database, settings files), seeds the default
        // categories and accounts on the first launch, and the notification and backup services.
        // Firebase first, when the app has its GoogleService-Info.plist (OpenSpec change add-ios-firebase).
        SharedApp.shared.firebase = FirebaseBridgeImpl.configure()
        #if DEBUG
        // Settings → Developer → "Load demo data", for App Store screenshots; never in App Store builds.
        SharedApp.shared.demoDataEnabled = true
        #endif
        SharedApp.shared.start()
    }

    /// The splash stays over the app until its first screen is drawn, as on Android.
    @State private var isReady = false

    var body: some Scene {
        WindowGroup {
            ZStack {
                AppView(onReady: {
                    withAnimation(.easeInOut(duration: 0.35)) { isReady = true }
                })
                // Exactly the screen: sized to its content, Compose's lists would have nothing to
                // scroll and spring back.
                .frame(maxWidth: .infinity, maxHeight: .infinity)
                .ignoresSafeArea()
                if !isReady {
                    // Fades while it grows a little, like an app opening on iOS; the green runs
                    // past the screen's edges, so only the wallet is seen to grow.
                    SplashView().transition(.opacity.combined(with: .scale(scale: 1.15)))
                }
            }
        }
    }
}
