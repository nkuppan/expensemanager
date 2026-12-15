# Proposal: match-transaction-form-to-board

## Why

Asked 15 Dec in the canvas ("Proceed exactly like this one", on the board "New / edit transaction
— chosen design (to implement)", the 11 Dec board): the form should match that board, not only
the three pieces taken by move-transaction-form-scan-and-quick-picks.

## What Changes

Shared form (feature:transaction `commonMain`):
- **Top bar:** close (×) instead of back; the delete icon in the normal icon colour (no red).
- **Recurring series** card (editing a transaction made by a schedule) moves to the top, as a
  highlighted card, without a "Repeat" header.
- **Quick picks** at the top without the "Frequent" caption, each chip with its category's icon.
  The number pad's header keeps the caption and history icons.
- **Type switch:** "+ Income", "− Expense" and "Transfer" (only Transfer keeps an icon).
- **Details:** amount, date and time, and notes as separate fields (no card), 8 dp apart; the
  amount is large (the screen-title size) with the currency symbol in the field (before or after,
  as the currency is set up).
- **Accounts:** the header says "From Account" for an expense, "To Account" for an income
  (transfer: both, as before); the balance is grey text under the account name.
- **Repeat:** under Details, its title, chips and next-copy line in one card (asked 15 Dec in the
  canvas); "Doesn't repeat" shows a check when chosen.
- **White chips and fields** (asked 15 Dec in the canvas): the quick-pick and repeat chips and
  the amount, date, time and notes fields get the card colour (white in light theme) inside their
  outline, as on the board.

- **Number pad** (asked 15 Dec in the canvas: "convert the current numberpad to this one"): a
  bottom sheet instead of a centred dialog. The expression (small) and the result (36 sp, with the
  currency symbol, without ".00" for a whole amount) sit on the right; the grid is 7-8-9 on top with `/`, `*`, `-`, `+` in the right
  column, then C, backspace and a two-column Done. No Cancel button: swiping the sheet away or
  tapping outside keeps the old amount, as Cancel did. On the add form one chip row sits over the
  result (asked 15 Dec in the canvas): "Scan receipt" first, then the recent quick picks with
  their category icons, all white. The debt entry
  and recurring edit screens use the same keypad and get the new look too.

core:designsystem:
- `EmTextField` gains `prefix`, `suffix` and `textStyle` (defaults unchanged).
- `EmAmountField` gains `currencySymbol`, `symbolAfterAmount` and `large` (defaults unchanged).
- `EmTextRole.Calculator` (36 sp semi-bold, tabular figures) and `EmTextColor.OnPrimaryContainer`,
  for the keypad's result and its operator keys.
- `EmSegmented.icons` takes `List<ImageVector?>`, so some options can go without an icon.
- `EmChip`, `EmTextField`, `EmAmountField` and `EmPickerField` gain `filled` (default off: today's
  transparent background).

## Impact

- User-visible: **yes**, Android's add/edit form (above). Every other screen is unchanged (the
  design-system additions are optional parameters with today's defaults).
- Modules: feature:transaction (form, number pad), core:designsystem; the debt entry and
  recurring edit screens show the new keypad without code changes. No strings, models or stored data change.
- Release size: unchanged (±10 KB).

## Rollback

Revert this change's commit. Nothing stored changes.
