# Tasks: make-theme-and-language-multiplatform

## 1. Models without Android values

- [x] 1.1 core:model: `ThemeMode` (+ `fromStored`), `Theme(mode)`, `AppLocale(tag)`; `ThemeModeTest`
- [x] 1.2 core:domain use cases and core:data repositories on the new models; `ThemeRepositoryImpl` maps to `AppCompatDelegate`; `ThemeRepositoryImplTest` updated
- [x] 1.3 `:app` (`MainViewModel`, `MainActivity`, `UserPropertiesTracker` buckets), feature:settings: titles through string mapping
- [ ] 1.4 Verify: `./gradlew :core:model:allTests :core:data:testAndroidHostTest :app:testDebugUnitTest assembleDebug lintDebug spotlessCheck --continue > build-log.txt 2>&1`

## 2. feature:theme and feature:language to Kotlin Multiplatform

- [x] 2.1 Build files as country and currency; sources to `commonMain`, previews to `androidMain`
- [x] 2.2 Strings to `composeResources` (16 languages): theme 1 + the mode titles, language 2 + the language names
- [ ] 2.3 Verify as 1.4 plus `:feature:theme:lintDebug :feature:language:lintDebug`

## 3. Docs and phone test

- [x] 3.1 CLAUDE.md, roadmap row 25
- [ ] 3.2 Phone test: Settings -> theme (all four), language (switch and back to system), restart the app, analytics user properties unchanged
