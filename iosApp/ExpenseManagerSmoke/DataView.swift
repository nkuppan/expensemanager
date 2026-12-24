import Shared
import SwiftUI

/// Adds an account and an expense through the shared use cases and lists what the shared
/// database holds (OpenSpec change wire-koin-for-ios). Restart the app: the data is still there.
struct DataView: View {
    private let data = SmokeData()

    @State private var summary: SmokeSummary?
    @State private var accountName = "Wallet"
    @State private var openingBalance = "100"
    @State private var expenseAmount = "25"
    @State private var expenseAccountId: String?
    @State private var errorText: String?
    @State private var showSharedForm = false

    private var accounts: [SmokeAccount] { summary?.accounts ?? [] }

    var body: some View {
        NavigationStack {
            Form {
                Section("Add account") {
                    TextField("Name", text: $accountName)
                    TextField("Opening balance", text: $openingBalance)
                        .keyboardType(.decimalPad)
                    Button("Add account") { Task { await addAccount() } }
                        .disabled(accountName.trimmingCharacters(in: .whitespaces).isEmpty || Self.number(openingBalance) == nil)
                }
                Section("Add expense") {
                    Picker("From account", selection: $expenseAccountId) {
                        Text("Choose").tag(String?.none)
                        ForEach(accounts, id: \.id) { account in
                            Text(account.name).tag(Optional(account.id))
                        }
                    }
                    TextField("Amount", text: $expenseAmount)
                        .keyboardType(.decimalPad)
                    Button("Add expense") { Task { await addExpense() } }
                        .disabled(expenseAccountId == nil || Self.number(expenseAmount) == nil)
                }
                Section("Shared Compose form") {
                    Button("Add (shared form)") { showSharedForm = true }
                }
                Section("Accounts") {
                    ForEach(accounts, id: \.id) { account in
                        LabeledContent(account.name, value: Formats.amount(account.balance))
                    }
                }
                Section("In the shared database") {
                    LabeledContent("Transactions", value: "\(summary?.transactionCount ?? 0)")
                    LabeledContent("Categories", value: "\(summary?.categoryCount ?? 0)")
                }
                if let errorText {
                    Section { Text(errorText).foregroundStyle(.red) }
                }
            }
            .navigationTitle("Shared data")
            .task { await refresh() }
            .sheet(isPresented: $showSharedForm, onDismiss: { Task { await refresh() } }) {
                SharedFormView { showSharedForm = false }
                    .ignoresSafeArea()
            }
        }
    }

    private func addAccount() async {
        guard let balance = Self.number(openingBalance) else { return }
        await run {
            let id = try await data.addAccount(name: accountName, openingBalance: balance)
            expenseAccountId = id
        }
    }

    private func addExpense() async {
        guard let accountId = expenseAccountId, let amount = Self.number(expenseAmount) else { return }
        await run {
            try await data.addExpense(accountId: accountId, amount: amount, note: "Smoke test")
        }
    }

    private func refresh() async {
        await run {}
    }

    /// Runs [action], then reloads the summary; shows any error from the shared code.
    private func run(_ action: () async throws -> Void) async {
        do {
            try await action()
            summary = try await data.summary()
            errorText = nil
        } catch {
            errorText = error.localizedDescription
        }
    }

    /// Accepts "12.5" and "12,5".
    private static func number(_ text: String) -> Double? {
        Double(text.trimmingCharacters(in: .whitespaces).replacingOccurrences(of: ",", with: "."))
    }
}
