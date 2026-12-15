import Shared
import SwiftUI

/// The shared Compose transaction form in SwiftUI (OpenSpec change
/// make-transaction-form-multiplatform, design D8). `onClose` runs when the form goes back.
struct SharedFormView: UIViewControllerRepresentable {
    let onClose: () -> Void

    func makeUIViewController(context: Context) -> UIViewController {
        SharedScreens.shared.transactionForm(onClose: onClose)
    }

    func updateUIViewController(_ uiViewController: UIViewController, context: Context) {}
}
