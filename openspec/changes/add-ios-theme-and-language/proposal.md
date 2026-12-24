# Proposal: add-ios-theme-and-language

## Why
Parity plan step 2 (roadmap, 21 Dec): Settings, Theme and Language crash on iOS (no theme or
locale repository there).

## What changes (decided 22 Dec)
- **Theme:** `IosThemeRepository` saves the choice in the same settings file and key as Android
  (`ThemeDataStore`); Light, Dark, System (no Battery saver on iOS). `SharedScreens.app()` reads
  it and draws light or dark, and sets the window's `overrideUserInterfaceStyle` so the status bar
  matches.
- **Language:** iOS sets an app's language in the Settings app. Settings → Language on iPhone
  opens the app's page in iOS Settings (`rememberOpenSystemLanguageSettings`, null on Android, so
  Android keeps its dialog); `IosLocaleRepository` reports the language the app runs in. The smoke
  app lists the 16 languages in `CFBundleLocalizations` so iOS offers them.
- core:data: the language list (`APP_LOCALES`, `defaultLocale`) moves to commonMain; Android's
  `getLocales()` is `APP_LOCALES.withDeviceLocaleFirst()` as before.
- No change on Android.
