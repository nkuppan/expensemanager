# Tasks: add-ios-release-workflow

## 1. Workflow
- [x] 1.1 `app_store_release_to_testflight.yml`, `iosApp/ExportOptions.plist`, `ios-testflight` job in the beta workflow; CLAUDE.md
- [ ] 1.2 Secrets added (API key id, issuer id, .p8, GoogleService-Info.plist)

## 2. Verification
- [ ] 2.1 Run "App Store - Release to TestFlight" by hand on `main`: the build appears in TestFlight with version and build number from `version.properties`
- [ ] 2.2 The next "Play Store - Release to Beta" run uploads both stores
- [ ] 2.3 `openspec validate add-ios-release-workflow --strict`; archive
