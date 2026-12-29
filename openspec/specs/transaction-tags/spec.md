# transaction-tags Specification

## Purpose

The user's own labels on transactions, any number per transaction, to group them across categories:
how tags are saved with a transaction, named, deleted and used as a filter. Established by change
add-transaction-tags. Recurring rules don't store tags.

## Requirements

### Requirement: A transaction has any number of tags
A transaction SHALL be saved, edited, deleted and restored by undo together with its tags. Deleting a
tag SHALL remove it from its transactions and SHALL NOT delete or change them.

#### Scenario: Tags are saved and changed
- **WHEN** `TransactionRepositoryImplTest` saves a transaction with two tags and then updates it with one
- **THEN** it reads back with exactly the tags of the last save

#### Scenario: Deleting a tag
- **WHEN** a tag on a transaction is deleted
- **THEN** the transaction is still there, without the tag

### Requirement: Tag names are unique
Two tags SHALL NOT have the same name, ignoring case in any script. Creating a name that exists SHALL
return the existing tag; renaming to another tag's name SHALL be refused.

#### Scenario: Same name in another case
- **WHEN** `TagRepositoryImplTest` adds "Ärzte" and then "ärzte"
- **THEN** there is one tag, "Ärzte"

### Requirement: Filtering by tag
The shared filter SHALL keep transactions with at least one of the picked tags, wherever the account
and category filters apply. A deleted tag SHALL stop filtering.

#### Scenario: Any of the picked tags
- **WHEN** `GetTransactionWithFilterUseCaseTest` picks two tags
- **THEN** transactions with either tag are listed and untagged ones are not

#### Scenario: The filtered tag is deleted
- **WHEN** the only picked tag is deleted
- **THEN** `GetSelectedTagsUseCase` emits no tags and every transaction is listed again
