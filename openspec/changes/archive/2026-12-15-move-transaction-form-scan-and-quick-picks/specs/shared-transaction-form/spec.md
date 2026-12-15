# Delta: shared-transaction-form

## ADDED Requirements

### Requirement: Scan receipt sits in the top bar
Where the platform offers receipt scanning and the transaction is new, the form SHALL offer
"Scan receipt" as a top-bar icon button (a progress indicator while a receipt is read), and SHALL
NOT show a scan chip in the details card.

#### Scenario: Scan icon on a new transaction
- **WHEN** `TransactionFormRenderTest` renders a new expense with scanning available
- **THEN** a node described "Scan receipt" exists, and none exists when scanning is unavailable
