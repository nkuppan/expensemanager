# Proposal: add-ios-demo-data

## Why
App Store screenshots need the same sample data as Play's. Settings → Developer → "Load demo
data" existed only in Android debug builds: its generator and seeder were in `app/src/debug`.

## What changes
- `DemoDataGenerator` and `DemoDataSeeder` move to `:appshell` commonMain (`appshell.demo`),
  with `DemoDataRepositoryImpl`. The platform parts are three functions (`DemoPlatform.kt`): the
  app's language, a currency's decimal places, the device's currency (Android: AppCompatDelegate
  and java.util.Currency, as before; iOS: the bundle's language and NSNumberFormatter / NSLocale).
  `UUID` → `Uuid`, `Math.round` → `roundHalfUp` (same results). The numbers and texts are unchanged.
- Android: `app/src/debug` keeps the binding, the adb activity and the generator test; release
  builds still bind nothing.
- iOS: `SharedApp.demoDataEnabled`, set only under `#if DEBUG` in the app; App Store builds never
  bind it, so Settings hides the option.

## User-visible impact
None (debug builds only).

## Rollback
Revert; no stored data.
