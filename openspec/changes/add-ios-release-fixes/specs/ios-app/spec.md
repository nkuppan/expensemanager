## ADDED Requirements

### Requirement: The iOS app never points to Google Play
The iOS app SHALL NOT link to the Google Play Store: the share-the-app text SHALL carry the app's
website, and "Rate us" SHALL open the App Store review page when `APP_STORE_ID` is set, else the
website.

#### Scenario: Sharing the app on iOS
- **WHEN** Share app is tapped on the simulator
- **THEN** the shared text carries the website link, not a Play Store link

### Requirement: Android release notes stay on Android
The notification centre SHALL list the release notes only on Android, and on iOS the bell's dot
SHALL NOT count them.

#### Scenario: The bell on iOS
- **WHEN** the notification centre is opened on the simulator
- **THEN** no release notes are listed

### Requirement: iOS search matches the names shown
Transaction search on iOS SHALL match built-in categories by the name shown in the app's language,
as on Android.

#### Scenario: A translated category name
- **WHEN** the app runs in German on the simulator and the search text is a built-in category's German name
- **THEN** that category's transactions are found
