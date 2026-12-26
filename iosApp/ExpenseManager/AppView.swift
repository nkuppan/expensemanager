import Shared
import SwiftUI

/// The shared Compose app (`SharedScreens.app()`): Home with its bottom bar and every screen.
/// Compose draws edge to edge and handles the safe areas and the keyboard itself.
struct AppView: UIViewControllerRepresentable {
    func makeUIViewController(context: Context) -> UIViewController {
        SharedScreens.shared.app()
    }

    func updateUIViewController(_ uiViewController: UIViewController, context: Context) {}
}
