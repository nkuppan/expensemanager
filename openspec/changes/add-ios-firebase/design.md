# Design: add-ios-firebase

## Decisions
### D1. Swift implements Kotlin bridges
SPM packages can't be called from Kotlin/Native without cinterop; a Swift implementation of a
Kotlin interface keeps Firebase in Swift. *Alternatives:* GitLive's firebase-kotlin-sdk — lost
(decided 27 Nov: no KMP wrapper); cinterop on the Firebase frameworks — lost: brittle with SPM.

### D2. Privacy filter in shared code
`AnalyticsPrivacy` runs before the bridge, so Swift never sees a money parameter. A test sends a
money-named parameter on iOS and expects it dropped.

## Risks
- Plist missing on a dev machine → Firebase not configured, bridges become no-ops (logged once).
- SDK size → measure the IPA before and after; report in the change.

## Migration and rollback
No data; revert.
