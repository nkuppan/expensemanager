# Tasks: make-country-and-currency-multiplatform

## 1. feature:country to Kotlin Multiplatform

- [x] 1.1 Build file: KMP + Compose plugins, `com.android.lint` + `lintDebug` -> `lint`, lint checks and baseline as feature:transaction; remove the Android feature plugin
- [x] 1.2 Move the sources to `commonMain` and the `*Previews` to `androidMain`; `koinViewModel` and `collectAsStateWithLifecycle` multiplatform imports
- [x] 1.3 Strings (5 x 16 languages) to `commonMain/composeResources` with their own `Res`; `getCurrencyName` without `Context`
- [ ] 1.4 `CountryStringsTest` (16 languages, arguments); 19 Dec: checked by script (keys, arguments, no bare `%s` or `\'` in 16 languages), test not written yet
- [x] 1.5 Verify: `./gradlew :feature:country:allTests :feature:country:lintDebug :feature:onboarding:compileDebugKotlin assembleDebug spotlessCheck --continue > build-log.txt 2>&1` is green

## 2. feature:currency to Kotlin Multiplatform

- [x] 2.1 Same build conversion; `CurrencyViewModelTest` to `androidHostTest`
- [x] 2.2 Sources to `commonMain`, previews to `androidMain`; strings (15 x 16 languages) to composeResources with numbered arguments (`prefix_amount`, `suffix_amount`, `currency_description`)
- [ ] 2.3 `CurrencyStringsTest`
- [x] 2.4 Verify: `./gradlew :feature:currency:allTests :feature:currency:testAndroidHostTest lintDebug assembleDebug spotlessCheck --continue >> build-log.txt 2>&1` is green

## 3. iOS

- [x] 3.1 `IosKoinGraphTest` resolves `CountryListViewModel` and `CurrencyViewModel`; add their Koin modules to `iosAppModules` if not present
- [x] 3.2 Verify: `./gradlew :shared:allTests :shared:linkDebugFrameworkIosSimulatorArm64 spotlessCheck --continue >> build-log.txt 2>&1` is green (Mac)

## 4. Docs

- [x] 4.1 CLAUDE.md: the two modules are multiplatform
- [ ] 4.2 Roadmap doc row 24 and "Remaining work" (14 Android-only features left)

## 5. Final verification

- [ ] 5.1 `./gradlew assembleDebug test lintDebug spotlessCheck --continue > build-log.txt 2>&1` ends with BUILD SUCCESSFUL
- [ ] 5.2 `./gradlew --no-configuration-cache bundleRelease >> build-log.txt 2>&1`; size within +-100 KB
- [ ] 5.3 Phone test: onboarding country picker, Settings -> currency (select, position, format), search, language switch
