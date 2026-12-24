# Proposal: add-ios-open-source-licences

## Why
Parity plan step 2 (roadmap, 21 Dec): About → Open-source licences crashes on iOS. Android's list
comes from Google's oss-licenses plugin, which only sees Android dependencies.

## What changes (decided 22 Dec: AboutLibraries)
- AboutLibraries 15.3.0: the Gradle plugin on `:shared` (the iOS framework's dependencies) exports
  `feature/about/src/iosMain/composeResources/files/aboutlibraries.json` (committed; re-export when
  dependencies change). Unfiltered: the plugin finds no iOS-only variant, so the list also names a
  few Android-only libraries (decided 23 Dec); `aboutlibraries-core` parses it on iOS.
- feature:about iosMain: `IosLicensesRepository` (licence text, or its link) and `AboutIosModule`;
  iOS registers it.
- Android unchanged (oss-licenses).
