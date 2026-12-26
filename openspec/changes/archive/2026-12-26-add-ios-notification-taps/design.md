# Design: add-ios-notification-taps

## Decisions
### D1. Kind in `userInfo`
Each request carries `kind` (the `NotificationKind` name). *Alternative:* parse the id prefix —
lost: ids are an implementation detail of re-planning.

### D2. Same targets as Android
Only the reminder opens a screen (quick add), as Android. *Alternative:* open each kind's screen
(budgets, recurring, debts) — lost: a behaviour change on Android too; can be proposed separately.

### D3. Navigate after launch
A tap that launches the app is kept until `App()` has its `NavHost`, then sent as a
`NavigateToRoute`. *Alternative:* navigate at once — lost: the navigator's flow has no collector yet.

## Risks
- Cold start from a tap races onboarding → if onboarding isn't done, the tap is dropped (as Android).

## Migration and rollback
No data; revert.
