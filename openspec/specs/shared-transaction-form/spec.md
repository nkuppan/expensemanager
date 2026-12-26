# shared-transaction-form Specification

## Purpose

The New / edit transaction form as shared Compose Multiplatform code (feature:transaction `commonMain`): what it guarantees on both platforms, which platform features it hides where they are missing, and what stays identical on Android. Established by change make-transaction-form-multiplatform.

## Requirements

### Requirement: The transaction form is shared code
The New / edit transaction form (screen content, state, actions, events, ViewModel) and the
number pad SHALL compile for Android and iOS from feature:transaction's `commonMain`, and Android
SHALL show the same form, texts and behaviour as before the change.

#### Scenario: The form compiles and renders on iOS
- **WHEN** `./gradlew :feature:transaction:allTests` runs on a Mac
- **THEN** `TransactionFormRenderTest` renders a new expense form on the iOS simulator

#### Scenario: Android behaviour is unchanged
- **WHEN** `./gradlew :feature:transaction:testAndroidHostTest` runs
- **THEN** the existing form, number pad and journey tests pass unchanged

### Requirement: Platform-only form features hide when missing
Receipt scanning and attachments SHALL be offered only where the platform provides them; where
the platform returns none, the form SHALL hide the scan chip and the attachment row.

#### Scenario: iOS has no scan or attachments
- **WHEN** the form renders on the iOS simulator
- **THEN** neither "Scan receipt" nor the attachment row is shown

### Requirement: New transaction ids keep their form
New transaction ids SHALL be random version-4 UUID strings of 36 lowercase characters with
dashes, as before.

#### Scenario: Id format
- **WHEN** `UuidFormatTest` runs on the JVM and the iOS simulator
- **THEN** every generated id matches `^[0-9a-f]{8}-[0-9a-f]{4}-4[0-9a-f]{3}-[89ab][0-9a-f]{3}-[0-9a-f]{12}$`

### Requirement: The module's strings are Compose resources
feature:transaction's strings SHALL be read from its own generated `Res` in 16 languages, with
the same English text as before; strings copied from core:common SHALL stay equal to them.

#### Scenario: Strings and parity
- **WHEN** `./gradlew :feature:transaction:testAndroidHostTest` runs
- **THEN** `TransactionStringsTest` and `TransactionStringsParityTest` pass

### Requirement: Number pad text matches BigDecimal
The number pad's plain decimal text of an amount SHALL equal
`BigDecimal.valueOf(amount).stripTrailingZeros().toPlainString()`.

#### Scenario: Equivalence
- **WHEN** `./gradlew :core:foundation:testAndroidHostTest` runs
- **THEN** `DecimalTextEquivalenceTest` passes

### Requirement: Scan receipt sits in the top bar
Where the platform offers receipt scanning and the transaction is new, the form SHALL offer
"Scan receipt" as a top-bar icon button (a progress indicator while a receipt is read), and SHALL
NOT show a scan chip in the details card.

#### Scenario: Scan icon on a new transaction
- **WHEN** `TransactionFormRenderTest` renders a new expense with scanning available
- **THEN** a node described "Scan receipt" exists, and none exists when scanning is unavailable

### Requirement: Receipt scanning on iOS
On iOS the transaction form SHALL offer receipt scanning with the document camera and Vision text
recognition, and fill the form through the shared receipt parser.

#### Scenario: Recorded Vision text parses
- **WHEN** the iOS reader test feeds recorded Vision results of the sample receipts
- **THEN** the parser returns the same amount, date and merchant as the Android samples
