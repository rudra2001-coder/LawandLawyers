You are an expert Android developer using Kotlin and Jetpack Compose. Build a fully functional, offline-first application named **"Law and Lawyers"**. The app must follow Clean Architecture, use Material 3 design, and be production‑ready.

---

## 1. OVERVIEW & CORE IDEA

The app manages **loss-related legal cases** for lawyers, loss adjusters, and claim handlers.  
The key workflow is:

- **Sections** = categories of loss (e.g. “Motor Accident”, “Work Injury”).  
- **Procedures** = ordered checklists attached to a Section or a reusable Group.  
- **Cases** = actual client loss applications. When a case is registered under a Section, the app automatically copies the linked Procedure into the case’s personal workflow.  
- **Hearings** = court/meeting dates for a case.  
- **Follow-ups** = ad‑hoc reminders for a case.  
- The case can be marked **Solved** when all procedure steps are completed and final hearing done (or manually).

---

## 2. TECH STACK & DEPENDENCIES

- **Language**: Kotlin
- **UI**: Jetpack Compose (Material 3, Navigation Compose)
- **Architecture**: MVVM + Clean Architecture (domain/data/presentation)
- **DI**: Hilt
- **Database**: Room (offline‑first, no server)
- **Background**: WorkManager for local notifications
- **Calendar UI**: `com.kizitonwose.calendar` library for custom calendar views
- **PDF**: Android PdfDocument API
- **State**: StateFlow + ViewModel
- **Min SDK**: 26

Add all necessary dependencies. Use version catalogs (libs.versions.toml) if possible.

---

## 3. PROJECT PACKAGE STRUCTURE
com.lawandlawyers
├── data
│ ├── local (Room entities, DAOs, Converters, Database)
│ └── repository (implementations)
├── domain
│ ├── model (domain models, use‑cases interfaces)
│ └── usecase (implementation)
├── presentation
│ ├── ui (screens, components, theme)
│ ├── navigation (NavGraph)
│ └── viewmodel
└── di (Hilt modules)

text

---

## 4. DATABASE & ENTITIES (Room)

### 4.1 Entities

#### Section
```kotlin
@Entity
data class Section(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val sectionNumber: String, // unique, e.g., "SEC-001"
    val title: String,
    val details: String,
    val groupId: Long? = null // nullable FK to Group (if linked)
)
Group
kotlin
@Entity
data class Group(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val defaultProcedureId: Long? = null // FK to Procedure if any
)
Procedure
kotlin
@Entity
data class Procedure(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val ownerType: String, // "SECTION", "GROUP", or "CASE" (when cloned)
    val ownerId: Long // the id of the section/group/case that owns it
)
ProcedureStep
kotlin
@Entity
data class ProcedureStep(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val procedureId: Long, // FK to Procedure
    val orderIndex: Int,
    val title: String,
    val description: String,
    val isMandatory: Boolean = false,
    val estimatedDays: Int? = null // if set, step should be due after N days from case reg
)
Case
kotlin
@Entity
data class Case(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val caseNumber: String, // unique, e.g., "CASE-1001"
    val clientName: String,
    val clientContact: String,
    val lossDate: Long, // timestamp
    val description: String,
    val sectionId: Long, // FK to Section
    val status: CaseStatus = CaseStatus.OPEN,
    val registrationDate: Long = System.currentTimeMillis()
)

enum class CaseStatus { OPEN, IN_PROGRESS, SOLVED }
CaseProcedure (join table for cloned steps)
kotlin
@Entity
data class CaseProcedureStep(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val caseId: Long,
    val stepTitle: String,
    val stepDescription: String,
    val orderIndex: Int,
    val isMandatory: Boolean,
    val isCompleted: Boolean = false,
    val completedDate: Long? = null,
    val dueDate: Long? = null
)
Hearing
kotlin
@Entity
data class Hearing(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val caseId: Long,
    val date: Long, // timestamp
    val time: String, // "HH:mm"
    val venue: String,
    val judgeName: String,
    val notes: String,
    val isCompleted: Boolean = false
)
FollowUp
kotlin
@Entity
data class FollowUp(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val caseId: Long,
    val title: String,
    val dueDate: Long,
    val isCompleted: Boolean = false,
    val priority: Int = 1 // 1=Low, 2=Medium, 3=High
)
4.2 Relationships (Room)
Section may have one Group (through groupId).

Group may have one default Procedure (defaultProcedureId).

Procedure has many ProcedureSteps.

Case has many CaseProcedureSteps (cloned).

Case has many Hearings and FollowUps.

Create appropriate DAOs with @Transaction queries for loaded relationships (e.g., CaseWithDetails).

5. NAVIGATION & SCREENS
Implement bottom navigation with 5 tabs:

Dashboard (Home)

Cases

Hearings

Sections & Groups

Settings

Screen routes (NavHost destinations):
dashboard

caseList

caseDetail/{caseId}

caseRegister (new case form)

hearingList

hearingDetail/{hearingId}

sectionList

sectionDetail/{sectionId}

groupList

groupDetail/{groupId}

procedureBuilder/{ownerType}/{ownerId} (ownerType = "SECTION"/"GROUP"/"CASE")

settings

6. FEATURE SPECIFICATIONS
6.1 Dashboard
Display "Today’s Hearings" list (date = today, not completed).

Display "Pending Follow‑ups" sorted by nearest due date.

Show overdue procedure steps across all open/in‑progress cases.

Quick stats: openCases, solvedThisMonth.

Tapping an item navigates to case/hearing detail.

6.2 Section Management (Section List / Detail)
CRUD for Sections (sectionNumber auto‑generated “SEC-XXX”, title, details).

Option to assign to an existing Group (dropdown).

If a Group with a default procedure is selected, the Section inherits that procedure (show link).

Delete section warns if cases exist; soft‑delete or disallow.

6.3 Group Management (Group List / Detail)
Create/Edit/Delete Groups.

Assign a default Procedure to a Group (optional). When a Section is linked to this Group, it will use that procedure.

View all Sections belonging to this Group.

6.4 Procedure Builder
Screen: procedureBuilder/{ownerType}/{ownerId}

If ownerType is "SECTION" or "GROUP", you are editing the template.

If "CASE", you are editing a case’s cloned procedure (only adding custom steps; template steps are locked but can be marked complete).

Interface:

List of ordered steps with drag‑and‑drop reorder (use LazyColumn + drag handles).

Add step: dialog with title, description, mandatory toggle, estimated days.

Save saves all steps.

6.5 Case Registration & Auto‑Procedure
Registration form: clientName, clientContact, lossDate (date picker), description, Section selector (dropdown/search).

On save:

Generate caseNumber (“CASE-XXXX”).

Determine the active procedure:

If Section has a directly assigned Procedure (ownerType=SECTION, ownerId=section.id), use that.
Else if Section’s Group has a default Procedure, use that.
Else no procedure.
Clone all ProcedureSteps into CaseProcedureStep table (for the new case). Calculate dueDate = registrationDate + (estimatedDays * 86400000) if estimatedDays present.

Set status = OPEN or IN_PROGRESS.

After registration, navigate to case detail.

6.6 Case Detail Screen
Case info (client, loss date, section, status).

Procedure progress as a vertical checklist. Each step shows title, checkbox (completed), and due date if set. Overdue steps highlighted red. Mandatory steps marked with an asterisk.

User can check/uncheck steps (only if not locked? Let case steps be editable).

Button "Add Custom Step" – appends to case’s procedure.

Hearings section: list of hearings for this case, with add button.

Follow‑ups section: list of follow‑ups, add button.

Mark as Solved button (enabled if all mandatory steps completed and all hearings completed? Or allow manual override). Confirm dialog.

Export PDF FAB (share intent).

6.7 Hearing Management
List screen (hearingList) shows all upcoming hearings sorted by date. Filter by date range.

Add hearing from case detail or global add button (select case first).

Fields: date (date picker), time (time picker), venue, judge, notes.

Mark hearing as completed.

Calendar view: integrated Compose calendar (kizitonwose) showing dots on dates with hearings. Tapping a dot shows hearings of that day.

6.8 Follow‑up Management
Follow‑ups always attached to a case.

From case detail, add with title, due date, priority.

Dashboard shows pending.

6.9 Search & Filter
Global search FAB on Cases list: by client name, case number, section title.

Filter chips: by CaseStatus, Section, upcoming hearings within next 7 days.

6.10 PDF Export
Generate a PDF page for a case: client info, procedure steps with checkmarks, hearing list, follow‑ups. Share via Android share sheet.

6.11 Settings
App theme (dark/light/system).

Default reminder time before hearing (e.g., 1 hour before).

Backup/restore (just a placeholder, can be implemented later).

7. NOTIFICATIONS (WorkManager)
Schedule a periodic work request to check for:

Hearings starting in the next 24 hours → push notification (with case details).

Overdue follow‑ups (dueDate < now and not completed) → notification.

Procedure steps overdue → notification.

Notifications should tap to open the relevant case detail screen.

8. UI/UX REQUIREMENTS (COMPOSE)
Material 3 theming with dynamic colors (Material You).

Use Scaffold with BottomNavigation for main navigation.

Use TopAppBar with back navigation and actions.

Use LazyColumn for lists.

Forms: OutlinedTextField, dropdown menus, date/time pickers (Material3).

Use ModalBottomSheet for adding steps/follow‑ups quickly.

Swipe-to-delete or archive (optional but nice).

Provide loading/empty/error states for every list.

9. BUSINESS LOGIC (USECASES)
Implement these UseCases (domain layer) that ViewModels will call:

RegisterCaseUseCase – orchestrates cloning procedure.

GetUpcomingHearingsUseCase

GetPendingFollowUpsUseCase

SolveCaseUseCase – validates mandatory steps, sets status SOLVED.

GenerateCasePdfUseCase

CloneProcedureUseCase – reusable cloning logic.

CalculateStepDueDatesUseCase

Each use case receives repository interfaces. Repositories wrap DAOs.

10. IMPLEMENTATION ORDER FOR THE AGENT
Please build the app incrementally in the following phases, ensuring each phase compiles and runs:

Project setup with Hilt, Room, Navigation, theme, empty screens.

Data layer: all entities, DAOs, database, type converters, repository interfaces and implementations.

Section & Group CRUD screens (no procedures yet).

Procedure builder for Sections/Groups (just linking steps).

Case registration with auto‑cloning; verify database.

Case detail screen with procedure checklist.

Hearings screens, calendar view.

Follow‑ups addition and dashboard list.

Dashboard fully wired with data.

Notifications with WorkManager.

PDF export & sharing.

Search/filter and final polish.

