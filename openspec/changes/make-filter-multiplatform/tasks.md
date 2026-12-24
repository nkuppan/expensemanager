# Tasks: make-filter-multiplatform

- [x] 1 Build file, sources to commonMain, previews to androidMain
- [x] 2 Strings (plurals included) to composeResources, period names added
- [x] 3 `dateRangeDescription` expect/actual
- [x] 4 CLAUDE.md
- [ ] 5 Verify: `./gradlew spotlessApply :feature:filter:lintDebug :feature:transaction:compileDebugKotlin :feature:analysis:compileDebugKotlin :feature:category:compileDebugKotlin :feature:dashboard:compileDebugKotlin :feature:settings:compileDebugKotlin :feature:export:compileDebugKotlin :app:testDebugUnitTest --tests "*AndroidKoinGraphTest*" assembleDebug --continue > build-log.txt 2>&1`
- [ ] 6 Phone test: filter bar on Home/Transactions/Analysis, date range sheet (each period, custom), type/account/category sheet, "N filters selected" text, Advanced settings date filter, Export
