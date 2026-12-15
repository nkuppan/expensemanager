# Delta: shared-transaction-form

## ADDED Requirements

### Requirement: The amount shows its currency symbol
The form's amount field SHALL show the selected currency's symbol inside the field, before the
amount or after it as the currency's position says, in the large amount style.

#### Scenario: Symbol in the amount field
- **WHEN** `TransactionFormRenderTest` renders a new expense with an amount and the "$" currency
- **THEN** a node with the text "$ " exists in the form
