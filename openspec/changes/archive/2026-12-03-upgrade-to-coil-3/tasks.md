# Tasks: upgrade-to-coil-3

## 1. Coil 3 (design D1–D3)

- [x] 1.1 Version catalog: `coil = "3.6.3"`, `coil-compose = io.coil-kt.coil3:coil-compose`
- [x] 1.2 `IconOrCustomImage`, `AttachmentThumbnail`, `IconAndColorComponent`: `coil3.compose.AsyncImage` with the path `String` as model; drop the unused `java.io.File` imports
- [x] 1.3 `LocalImageLoadingTest` (core:designsystem test, Robolectric): a PNG in a folder whose name has a space loads by path; a missing path gives an `ErrorResult`
- [x] 1.4 Verify: `./gradlew :core:designsystem:testDebugUnitTest -Proborazzi.test.verify=true assembleDebug lintDebug spotlessCheck > build-log.txt 2>&1` is green

## 2. Docs

- [x] 2.1 CLAUDE.md (photos in core:designsystem load with Coil 3 from a path string); roadmap

## 3. Final verification

- [x] 3.1 `./gradlew assembleDebug test lintDebug spotlessCheck --continue > build-log.txt 2>&1` ends with BUILD SUCCESSFUL
- [x] 3.2 `./gradlew --no-configuration-cache bundleRelease >> build-log.txt 2>&1` succeeds; note the release bundle size next to 1.4.35's (14 654 207 → 14 399 396 bytes: Coil 2 brought OkHttp)
- [x] 3.3 iOS (nothing shared changes; confirms it): `./gradlew :core:data:allTests :shared:allTests :shared:linkDebugFrameworkIosSimulatorArm64 >> build-log.txt 2>&1` passes
- [x] 3.4 Phone test: a category and an account with a custom picture show it in lists and on their edit screens; a transaction's attachments show as thumbnails; a newly added attachment shows at once; removing one hides it
- [x] 3.5 `openspec validate upgrade-to-coil-3 --strict` passes; then archive the change
