# Proposal: add-ios-contact-picker

## Why
Parity plan step 2 (roadmap, 21 Dec): debt entry crashes on iOS (no `ContactRepository`) and has
no "pick from contacts".

## What changes (decided 22 Dec: pass the picked name)
- `rememberContactPicker` gets `onNamePicked`; iOS uses Apple's `CNContactPickerViewController`
  (out of process: no Contacts permission, only the tapped contact) and reports the full name.
- New `DebtEntryAction.ContactNamePicked(name)`; the view model uses it like a contact read on
  Android (same "existing person or new name" rule, `useContactName`).
- iOS registers `IosContactRepository` (returns null; the iOS flow never reads a contact Uri) so
  `DebtEntryViewModel` resolves.
- Android unchanged (picker Uri → `ContactRepository`).
