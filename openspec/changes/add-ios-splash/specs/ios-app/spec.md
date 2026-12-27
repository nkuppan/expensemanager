## ADDED Requirements

### Requirement: iOS shows Android's splash until the first screen
The iOS launch screen SHALL show the launcher icon's wallet on the brand green (#22C97A), and the
same splash SHALL stay over the app until its first screen is drawn, after the first-run state
and the date and time formats are loaded, so no blank frame appears.

#### Scenario: Cold launch
- **WHEN** the app is launched on the simulator
- **THEN** the green splash with the wallet shows until onboarding or Home appears, with no white
  frame in between

### Requirement: iOS follows the date and time format settings
The iOS app SHALL load the date and time format settings when it starts and keep them current,
as Android does, so the chosen formats apply to every date and time shown.

#### Scenario: Changing the date format
- **WHEN** Settings → Date format is changed on the simulator
- **THEN** dates on Home use the new format
