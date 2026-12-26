## ADDED Requirements

### Requirement: Automatic backup on iOS
On iOS an enabled automatic backup SHALL run when it is due, from a background processing task or
else at launch or return to the foreground, write to the app's Files folder and keep the last 7.

#### Scenario: Overdue at launch
- **WHEN** a daily backup is enabled and the last one is 25 hours old and the app starts
- **THEN** a new backup is written and the oldest beyond 7 is removed

#### Scenario: Not due
- **WHEN** the last daily backup is 2 hours old and the app starts
- **THEN** no backup is written
