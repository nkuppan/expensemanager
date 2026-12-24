import Shared
import SwiftUI

/// The whole shared Compose app (OpenSpec change add-shared-app-shell, design D7): Home with its
/// bottom bar and every shared screen; screens still in Android code show "not available yet".
struct SharedAppView: UIViewControllerRepresentable {
    func makeUIViewController(context: Context) -> UIViewController {
        SharedScreens.shared.app()
    }

    func updateUIViewController(_ uiViewController: UIViewController, context: Context) {}
}
