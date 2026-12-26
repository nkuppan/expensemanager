# Design: add-ios-export

## Decisions
### D1. Share sheet on iOS (revised at apply, 25 Dec)
iOS writes the export to its cache and opens the share sheet at once, which has "Save to Files",
Mail and AirDrop: Android's existing "no picker" path. *Alternatives:* a document picker in export
mode first — lost: a second step for the same result; the picker needs the file written first
anyway.

### D2. iOS `ExportText`
Labels copied into feature:export's Compose resources (15 strings × 16 languages, kept equal to
core:data's by `ExportLabelsParityTest`), dates/times from core:settings' display rules, amounts
like Android's `%.2f` (two decimals, current locale, no grouping, half up), built-in category
names from core:designsystem. Built in :shared (`IosExportTextSource`), which sees both modules;
core:data's `IosExportRepository` takes it as an `ExportTextSource`. *Alternative:* English-only labels — lost: 16 languages are
already in composeResources.

## Risks
- Large exports block the main thread → write on `Dispatchers.Default`; the PDF renderer already
  runs off the main thread in its test.
- Files app shows the cache path → write to a temp file with the final name before handing it over.

## Migration and rollback
No data; revert.
