## ADDED Requirements

### Requirement: The smoke app opens the shared app shell
The iOS smoke app SHALL open the shared `App()` through `SharedScreens.app()`, showing Home's
bottom bar and the shared screens, and a "not available yet" screen for routes whose screens are
still Android-only.

#### Scenario: Simulator
- **WHEN** the smoke app's "App" tab is opened on the iPhone simulator and the user moves between the bottom-bar tabs, opens the screens whose view models resolve on iOS (as `IosKoinGraphTest` reports; Accounts and Categories at least) and goes back
- **THEN** each screen appears, back returns to the previous one, and nothing crashes
