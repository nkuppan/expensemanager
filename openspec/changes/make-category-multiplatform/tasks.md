# Tasks: make-category-multiplatform

- [x] 1 Build file, sources to commonMain, previews and the transaction list to androidMain
- [x] 2 Strings to composeResources; resource ids, UUID, Toast, NumberFormat and colour parsing removed from shared code
- [x] 3 CLAUDE.md
- [ ] 4 Verify: `./gradlew spotlessApply :feature:category:lintDebug :feature:category:testAndroidHostTest :app:testDebugUnitTest --tests "*AndroidKoinGraphTest*" assembleDebug --continue > build-log.txt 2>&1`
- [ ] 5 Phone test: Categories list (tabs, default badge, set default), create/edit (photo, default-category name lock, delete, error snackbar), details, multi-select sheet (search, empty-selection message), category spending list in Analysis
