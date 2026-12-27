import Shared
import SwiftUI

/// The shared Compose app (`SharedScreens.app()`): Home with its bottom bar and every screen.
/// Compose draws edge to edge and handles the safe areas and the keyboard itself. [onReady] runs
/// once the first screen is drawn.
struct AppView: UIViewControllerRepresentable {
    let onReady: () -> Void

    func makeUIViewController(context: Context) -> UIViewController {
        SharedScreens.shared.app(onReady: onReady)
    }

    func updateUIViewController(_ uiViewController: UIViewController, context: Context) {}
}

/// Android's splash screen on iOS (OpenSpec change add-ios-splash): the launch icon's wallet on
/// the brand green, the same as the launch screen, so the hand-over can't be seen.
struct SplashView: View {
    var body: some View {
        ZStack {
            Color("LaunchBackground")
            Image("LaunchIcon")
        }
        .ignoresSafeArea()
    }
}
