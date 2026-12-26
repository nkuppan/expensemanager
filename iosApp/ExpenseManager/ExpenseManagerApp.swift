import Shared
import SwiftUI

/// Expense Manager for iOS (OpenSpec change add-ios-app): the shared Compose app is the only
/// screen. Every screen, the data layer and the platform services are Kotlin in `Shared`.
@main
struct ExpenseManagerApp: App {
    init() {
        // Starts the shared data layer (Koin, database, settings files), seeds the default
        // categories and accounts on the first launch, and the notification and backup services.
        SharedApp.shared.start()
    }

    var body: some Scene {
        WindowGroup {
            AppView()
                .ignoresSafeArea()
        }
    }
}
