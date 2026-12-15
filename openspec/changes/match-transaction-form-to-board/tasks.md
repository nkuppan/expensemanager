# Tasks: match-transaction-form-to-board

## 1. Components and form

- [x] 1.1 `EmTextField` prefix/suffix/textStyle; `EmAmountField` currency symbol and large; `EmSegmented` optional icons
- [x] 1.1b `filled` on `EmChip`, `EmTextField`, `EmAmountField`, `EmPickerField`; the form's chips and fields use it
- [x] 1.1c Number pad as the board's bottom sheet (grid 7-8-9, C / backspace / wide Done, result with the currency symbol); the form opens it without a header
- [x] 1.2 Form: close icon, plain delete, series card on top, quick picks with category icons and no caption, "+ / −" type labels, loose details fields with the large amount and symbol, account headers by type and balance under the name, repeat chips without a card
- [ ] 1.3 Verify: `./gradlew :feature:transaction:allTests :feature:transaction:testAndroidHostTest :core:designsystem:testAndroidHostTest -Proborazzi.test.verify=true assembleDebug lintDebug spotlessCheck --continue > build-log.txt 2>&1` is green

## 2. Final verification

- [ ] 2.1 Phone test against the board: new expense, income repeating monthly, transfer, validation error, edit of a recurring copy + delete, discard; a currency set to "after the amount"; the keypad on the add form, debt entry and recurring edit (dismiss keeps the amount)
- [ ] 2.2 Archive
