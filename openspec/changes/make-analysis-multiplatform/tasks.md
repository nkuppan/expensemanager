# Tasks: make-analysis-multiplatform

- [x] 1 Build file, view model/state/mapper to commonMain, screens and previews to androidMain
- [x] 2 Strings to composeResources; java.time and Android resource ids removed from shared code
- [x] 3 CLAUDE.md
- [ ] 4 Verify: `./gradlew spotlessApply :feature:analysis:lintDebug :feature:analysis:testAndroidHostTest :app:testDebugUnitTest --tests "*AndroidKoinGraphTest*" assembleDebug --continue > build-log.txt 2>&1`
- [ ] 5 Phone test: Analysis tab (charts, period comparison card, average and projected, insights, filter)
