# Law & Lawyers — Project Overview

## Architecture
Strict **MVVM + Clean Architecture** with three layers:
- **data/** — Room entities, DAOs, Repository implementations, Room database
- **domain/** — Pure Kotlin models, Repository interfaces, Use Cases
- **presentation/** — ViewModels, Compose UI screens, Navigation

Dependency: `presentation → domain ← data` (domain has no Android deps).

## Tech Stack
| Layer | Library | Version |
|-------|---------|---------|
| DI | Hilt | 2.59.2 |
| Database | Room | 2.8.4 |
| Navigation | Navigation Compose | 2.8.5 |
| Async | Kotlin Coroutines + Flow | 1.9.0 |
| UI | Jetpack Compose + Material 3 | BOM 2024.12.01 |
| Icons | Material Icons Extended | via BOM |
| Scheduling | WorkManager | 2.10.0 |
| Calendar | kizitonwose/Calendar | 2.6.2 |
| PDF | Android Print / Canvas | built-in |
| Build | AGP 9.2.1, Kotlin 2.3.21, KSP 2.3.8 | |
| Tests | JUnit 4 + kotlinx-coroutines-test + fakes | coroutines-test 1.9.0 |

## Package Structure
```
com.rudra.lawandlawyers/
├── data/
│   ├── local/
│   │   ├── entity/           # Room entities (10 files)
│   │   ├── dao/              # Room DAOs (10 files)
│   │   └── LawDatabase.kt    # v3, fallbackToDestructiveMigration
│   └── repository/           # RepositoryImpl classes (10 files)
├── domain/
│   ├── model/                # Domain models (10 files)
│   ├── repository/           # Repository interfaces (10 files)
│   └── usecase/              # Use cases (3 files)
├── presentation/
│   ├── navigation/
│   │   ├── Screen.kt         # Route definitions + bottomNavItems
│   │   └── AppNavGraph.kt    # NavHost with all composable destinations
│   ├── ui/
│   │   ├── screens/          # Compose screen files (11 files)
│   │   ├── theme/            # Material 3 theme
│   │   └── utils/            # AccessibilityUtils.kt
│   └── viewmodel/            # ViewModels (9 files)
├── widget/
│   └── TodayHearingsWidget.kt  # AppWidgetProvider
├── BackupManager.kt          # JSON backup/restore of all entities
├── BackupWorker.kt           # Daily periodic WorkManager worker
├── NotificationWorker.kt     # 6-hourly notification check worker
├── LawDatabaseHolder.kt      # Singleton DB accessor for workers
├── AuditLogger.kt            # @Singleton change-tracking service
├── DocumentManager.kt        # File copy from URI to filesDir/documents/
├── LawApp.kt                 # @HiltAndroidApp, schedules workers
└── MainActivity.kt           # @AndroidEntryPoint, bottom nav + Scaffold
```

## Key Design Decisions
- **Offline-first**: No network layer, no cloud services. All data local.
- **File storage root**: `context.filesDir/{backups, documents, pdfs}`
- **Database versioning**: Destructive migration (v3 currently) — data loss on schema change
- **Backup format**: JSON via `org.json` (no kotlinx.serialization), all 10 entity types
- **Audit logs**: 10 action types tracked (STATUS_CHANGE, STEP_CHECKED, STEP_ADDED, STEP_UNCHECKED, HEARING_ADDED, HEARING_COMPLETED, FOLLOW_UP_ADDED, DOCUMENT_ATTACHED, DOCUMENT_DELETED, CASE_SOLVED)
- **Notifications**: `POST_NOTIFICATIONS` permission required (API 33+)
- **Widget**: AppWidgetProvider using RemoteViews, updated via system `updatePeriodMillis`

## Navigation (Bottom Nav Tabs)
1. **Dashboard** — Overview cards, recent cases, today's hearings
2. **Cases** — Case list, search by client/number, register new case
3. **Hearings** — Calendar view of all hearings
4. **Sections** — Legal sections + groups listing
5. **Analytics** — Charts (pie, bar), stats, section resolution times
6. **Settings** — Dark theme, reminder time, backup/restore

Additional routes: CaseDetail, CaseRegister, HearingDetail, SectionDetail, GroupDetail, GroupList, ProcedureBuilder.

## Database Entities (all in `data/local/entity/`)
1. **SectionEntity** (sections) — title, description, groupId
2. **GroupEntity** (groups) — title, description
3. **ProcedureStepEntity** (procedure_steps) — ownerType, ownerId, stepTitle, stepDescription, orderIndex, isMandatory
4. **CaseEntity** (cases) — caseNumber, clientName, clientContact, lossDate, sectionId, registrationDate, status, solvedDate
5. **CaseProcedureStepEntity** (case_procedure_steps) — caseId, stepTitle, stepDescription, orderIndex, isMandatory, isCompleted, completedDate, dueDate
6. **HearingEntity** (hearings) — caseId, date, time, venue, judgeName, notes, isCompleted
7. **FollowUpEntity** (follow_ups) — caseId, title, description, dueDate, priority, isCompleted
8. **DocumentEntity** (documents) — caseId, fileName, filePath, mimeType, fileSize, addedDate
9. **AuditLogEntity** (audit_logs) — caseId, action, entityType, entityId, description, oldValue, newValue, timestamp

## Domain Models (all in `domain/model/`)
Mirror entities but with default values and no Room annotations. Includes: Section, Group, ProcedureStep, Case (status defaults to "OPEN"), CaseProcedureStep, Hearing, FollowUp, Document, AuditLog.

## Important Services

### AuditLogger (`AuditLogger.kt`)
- `@Singleton` service, injected into ViewModels
- Methods: `logCaseStatus`, `logStepToggled`, `logStepAdded`, `logHearingAdded`, `logHearingCompleted`, `logFollowUpAdded`, `logDocumentAdded`, `logDocumentDeleted`, `logCaseSolved`
- Each method builds an `AuditLogEntity` with action, entityType, entityId, description, oldValue, newValue

### BackupManager (`BackupManager.kt`)
- Backs up all 10 entities to `filesDir/backups/law_backup_<timestamp>.json`
- Restore reads JSON, inserts all entities in dependency order
- Deletes oldest backups when count exceeds 7

### DocumentManager (`DocumentManager.kt`)
- Copies file from content URI to `filesDir/documents/`, returns `Document` model

### NotificationWorker (`NotificationWorker.kt`)
- Every 6 hours: checks today's hearings, overdue follow-ups, overdue steps → sends notifications

### BackupWorker (`BackupWorker.kt`)
- Daily: runs BackupManager, shows success/failure notification

### LawDatabaseHolder (`NotificationWorker.kt`)
- Singleton `LawDatabase` accessor for WorkManager workers (can't inject Hilt into workers easily)

## FileProvider (`res/xml/file_paths.xml`)
Path entries: `cache/`, `documents/`, `pdfs/`

## Coding Conventions
- **MVVM strictly**: ViewModel owns state (`StateFlow`), Screen composables observe state, never call repos directly
- **No comments in code** unless absolutely necessary for clarifying complex business logic
- **Repository pattern**: Interface in `domain/repository/`, Impl in `data/repository/`
- **Navigation**: All routes defined in `Screen.kt` sealed class, `AppNavGraph.kt` wires composables
- **Hilt**: `@HiltViewModel` for ViewModels, `@Singleton` for repos and services, `@AndroidEntryPoint` for Activity
- **Material 3**: Use `MaterialTheme.colorScheme`, `CardDefaults`, `TopAppBar`, etc.
- **Content descriptions**: All `Icon()` composables must have non-null `contentDescription` for accessibility
- **Testing**: Use in-memory fake repositories in `src/test/java/.../fakes/`, `kotlinx-coroutines-test` for dispatcher control
