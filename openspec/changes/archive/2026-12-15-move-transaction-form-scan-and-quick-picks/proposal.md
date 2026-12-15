# Proposal: move-transaction-form-scan-and-quick-picks

## Why

Asked 15 Dec: build the "proposed" New / edit transaction screen (the 11 Dec board, now on the
canvas as "New / edit transaction — proposed (11 Dec board)"). Decided 15 Dec which of its
differences from today's form to take: **scan receipt in the top bar, quick picks at the top, and
the "Transaction Type" / "Details" headers back**. Not taken: loose fields without the card, the
balance under the account name, a large "₹" amount, a close (×) icon, "+ / −" labels.

## What Changes

In the shared form (`TransactionCreateScreen.kt`, feature:transaction `commonMain`):
- **Scan receipt** moves from the chip under the amount to an icon button in the top bar
  (`DocumentScanner`, described "Scan receipt"), shown where the chip was shown (a new
  transaction on a platform with a scanner); while a receipt is read the icon is a small spinner.
  The number pad's header keeps its scan chip and quick picks as they are.
- **Quick picks** ("Frequent" and its chips) move out of the details card to the top of the form,
  above the type switch.
- **Section headers** "Transaction Type" (over the type switch, no card) and "Details" (over the
  card with amount, date and time, and notes) come back, using the strings already in `Res`.

## Impact

- User-visible: **yes**, Android's add/edit form layout (above). iOS gets the same; it has no
  scanner, so no icon.
- Modules: feature:transaction (form, `TransactionFormRenderTest`). No strings, models or data
  change.
- Release notes: none planned unless asked (a layout tweak; 1.4.39's notes already list 3 items).
- Release size: unchanged (±10 KB).

## Rollback

Revert this change's commit. Nothing stored changes.
