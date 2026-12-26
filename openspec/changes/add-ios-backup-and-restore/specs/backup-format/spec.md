## ADDED Requirements

### Requirement: Backup and restore on iOS
On iOS the user SHALL be able to back up to a file picked in Files and restore from one, with the
same format, encryption and folders as Android, so a backup made on either platform restores on
the other.

#### Scenario: Android backup restores on iOS
- **WHEN** the iOS restore test restores each recorded Android fixture
- **THEN** the rows and files equal the fixture's contents

#### Scenario: Failed restore keeps the data
- **WHEN** a corrupt backup is restored on iOS
- **THEN** the restore reports an error and the previous database and files are unchanged
