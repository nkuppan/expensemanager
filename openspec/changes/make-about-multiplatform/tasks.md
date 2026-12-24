# Tasks: make-about-multiplatform

- [x] 1 Build file, sources to commonMain, previews and Android DI/repository to androidMain
- [x] 2 Strings and icons to composeResources
- [ ] 3 Verify: `./gradlew spotlessApply :feature:about:lintDebug :feature:about:testAndroidHostTest :feature:settings:compileDebugKotlin :app:testDebugUnitTest --tests "*AndroidKoinGraphTest*" assembleDebug --continue > build-log.txt 2>&1`
- [x] 4 CLAUDE.md
- [ ] 5 Phone test: Settings -> About, the four icons, version text, Licences list, search, detail, open licence link
