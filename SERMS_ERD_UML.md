# SERMS ERD and UML Diagrams

This document describes the existing SERMS implementation. The diagrams are based on the Java entities and Flyway migrations in `emergency-management`; they do not represent a new design or change the website.

## 1. Entity Relationship Diagram

```mermaid
erDiagram
    APP_USERS {
        BIGINT id PK
        VARCHAR username UK
        VARCHAR full_name
        VARCHAR email UK
        VARCHAR mobile_number UK
        VARCHAR password_hash
        BOOLEAN enabled
        VARCHAR role "CITIZEN | RESCUE_TEAM | ADMIN"
    }

    RESCUE_TEAMS {
        BIGINT id PK
        VARCHAR name UK
        VARCHAR district
        VARCHAR description
        BOOLEAN active
        BOOLEAN eligible
        VARCHAR team_status
        VARCHAR availability_status
        BIGINT account_id FK "nullable unique leader account"
        BIGINT leader_member_id FK "nullable unique"
    }

    RESCUE_TEAM_MEMBERS {
        BIGINT id PK
        BIGINT team_id FK
        BIGINT member_id FK
        BOOLEAN active
        TIMESTAMPTZ joined_at
    }

    EMERGENCIES {
        BIGINT id PK
        VARCHAR title
        VARCHAR description
        VARCHAR category
        VARCHAR location
        VARCHAR contact_number
        DOUBLE latitude "nullable"
        DOUBLE longitude "nullable"
        UUID submission_key UK "nullable"
        VARCHAR status
        VARCHAR priority
        VARCHAR rejection_reason "nullable"
        TIMESTAMPTZ submitted_at
        BIGINT citizen_id FK
        BIGINT assigned_team_id FK "nullable"
        BIGINT version
        VARCHAR admin_division "embedded address snapshot"
        VARCHAR admin_district
        VARCHAR admin_area
        VARCHAR admin_sub_area
        VARCHAR admin_ward
        VARCHAR locality
        VARCHAR landmark
    }

    EMERGENCY_STATUS_HISTORY {
        BIGINT id PK
        BIGINT emergency_id FK
        VARCHAR previous_status "nullable"
        VARCHAR status
        BIGINT changed_by_id FK
        VARCHAR note "nullable"
        TIMESTAMPTZ changed_at
    }

    EMERGENCY_PROGRESS_UPDATES {
        BIGINT id PK
        BIGINT emergency_id FK
        BIGINT updated_by_id FK
        VARCHAR status
        VARCHAR note
        TIMESTAMPTZ updated_at
    }

    ASSIGNMENT_HISTORY {
        BIGINT id PK
        BIGINT emergency_id FK
        BIGINT team_id FK
        BIGINT previous_team_id FK "nullable"
        BIGINT performed_by_id FK
        VARCHAR action
        TIMESTAMPTZ performed_at
    }

    TEAM_MEMBERSHIP_HISTORY {
        BIGINT id PK
        BIGINT team_id FK
        BIGINT member_id FK
        BIGINT performed_by_id FK
        VARCHAR action
        TIMESTAMPTZ performed_at
        VARCHAR note "nullable"
    }

    NOTIFICATIONS {
        BIGINT id PK
        BIGINT recipient_id FK
        VARCHAR type
        VARCHAR title
        VARCHAR message
        BIGINT emergency_id "nullable scalar, no FK"
        TIMESTAMPTZ created_at
        TIMESTAMPTZ read_at "nullable"
    }

    RESCUE_TEAM_APPLICATIONS {
        BIGINT id PK
        VARCHAR full_name
        VARCHAR username
        VARCHAR email
        VARCHAR mobile_number
        VARCHAR password_hash "nullable, cleared after review"
        BIGINT applicant_account_id FK "nullable"
        VARCHAR reason
        VARCHAR status
        BIGINT reviewed_by_id FK "nullable"
        BIGINT created_account_id FK "nullable"
        VARCHAR proposed_team_name
        VARCHAR district
        VARCHAR team_description
        VARCHAR leader_information
    }

    TEAM_JOIN_APPLICATIONS {
        BIGINT id PK
        BIGINT team_id FK
        VARCHAR full_name
        VARCHAR username
        VARCHAR email
        VARCHAR mobile_number
        VARCHAR password_hash "nullable, cleared after review"
        BIGINT applicant_account_id FK "nullable"
        VARCHAR reason
        VARCHAR status
        BIGINT reviewed_by_id FK "nullable"
        BIGINT created_account_id FK "nullable"
    }

    BANGLADESH_ADMINISTRATIVE_LOCATIONS {
        BIGINT id PK
        VARCHAR division_name
        VARCHAR district_name
        VARCHAR upazila_name
        VARCHAR union_name
        VARCHAR ward_name
        VARCHAR union_code
        VARCHAR ward_code
        VARCHAR data_source
        TIMESTAMPTZ imported_at
    }

    RESCUE_TEAM_CAPACITY_GUARD {
        INTEGER id PK "singleton row, value 1"
    }

    RECOVERY_TOKENS {
        BIGINT id PK
        VARCHAR token_hash UK
        VARCHAR purpose
        BIGINT account_id FK
        TIMESTAMPTZ expires_at
        TIMESTAMPTZ consumed_at "nullable"
    }

    ADMIN_APPLICATIONS {
        BIGINT id PK
        VARCHAR full_name
        VARCHAR username
        VARCHAR email
        VARCHAR mobile_number
        VARCHAR password_hash "nullable"
        BIGINT applicant_account_id FK "nullable"
        VARCHAR reason
        VARCHAR status
        BIGINT reviewed_by_id FK "nullable"
        BIGINT created_account_id FK "nullable"
    }

    APP_USERS ||--o{ EMERGENCIES : submits
    RESCUE_TEAMS o|--o{ EMERGENCIES : receives
    EMERGENCIES ||--o{ EMERGENCY_STATUS_HISTORY : has
    APP_USERS ||--o{ EMERGENCY_STATUS_HISTORY : changes
    EMERGENCIES ||--o{ EMERGENCY_PROGRESS_UPDATES : has
    APP_USERS ||--o{ EMERGENCY_PROGRESS_UPDATES : updates
    EMERGENCIES ||--o{ ASSIGNMENT_HISTORY : records
    RESCUE_TEAMS ||--o{ ASSIGNMENT_HISTORY : assigned_team
    RESCUE_TEAMS o|--o{ ASSIGNMENT_HISTORY : previous_team
    APP_USERS ||--o{ ASSIGNMENT_HISTORY : performs
    RESCUE_TEAMS ||--o{ RESCUE_TEAM_MEMBERS : contains
    APP_USERS ||--o{ RESCUE_TEAM_MEMBERS : belongs_through
    RESCUE_TEAMS o|--o| RESCUE_TEAM_MEMBERS : appoints_leader
    APP_USERS o|--o| RESCUE_TEAMS : leader_account
    RESCUE_TEAMS ||--o{ TEAM_MEMBERSHIP_HISTORY : records
    RESCUE_TEAM_MEMBERS ||--o{ TEAM_MEMBERSHIP_HISTORY : changed_membership
    APP_USERS ||--o{ TEAM_MEMBERSHIP_HISTORY : performs
    APP_USERS ||--o{ NOTIFICATIONS : receives
    APP_USERS o|--o{ RESCUE_TEAM_APPLICATIONS : submits
    APP_USERS o|--o{ TEAM_JOIN_APPLICATIONS : applies
    RESCUE_TEAMS ||--o{ TEAM_JOIN_APPLICATIONS : receives
    APP_USERS o|--o{ ADMIN_APPLICATIONS : legacy_applicant
    APP_USERS o|--o{ RECOVERY_TOKENS : legacy_recovery
```

### ERD notes

- `AbstractAccount` and `AbstractAccountApplication` are JPA `@MappedSuperclass` types, not separate database tables. Their columns are stored in `app_users` and the concrete application tables.
- `AdministrativeAddress` is `@Embeddable`; its values are stored as columns on `emergencies`. It is a report-time address snapshot and has no foreign key to the official location list.
- `role` is a string enum on `app_users`; there is no separate role table and there are exactly three values: `CITIZEN`, `RESCUE_TEAM`, `ADMIN`.
- `admin_applications` and `recovery_tokens` are present in checked-in historical migrations but have no active JPA entity in the current source tree. They are shown as legacy schema tables, not current workflows.
- `notifications.emergency_id` is a scalar value in the current entity/migration; it is not declared as a database foreign key.
- Membership uniqueness, active-team minimum/maximum rules, and status check constraints are omitted from the picture to keep it readable; the versioned SQL migrations enforce them.

## 2. UML Class Diagram

```mermaid
classDiagram
    direction LR

    class UserDetails {
        <<interface>>
    }
    class AbstractAccount {
        <<abstract>>
        -Long id
        -String username
        -String fullName
        -String email
        -String mobileNumber
        -String passwordHash
        -boolean enabled
        +Role getRole() abstract
        +Collection getAuthorities()
        +disable()
        +enable()
        +changePasswordHash(encodedPassword)
    }
    class AppUser {
        -Role role
        +Role getRole() override
        +changeRoleAfterApplicationApproval(approvedRole)
    }
    class Role {
        <<enumeration>>
        CITIZEN
        RESCUE_TEAM
        ADMIN
    }
    UserDetails <|.. AbstractAccount
    AbstractAccount <|-- AppUser
    AppUser --> Role : stored role

    class EmergencyCase {
        -Long id
        -String title
        -String description
        -EmergencyCategory category
        -EmergencyStatus status
        -EmergencyPriority priority
        -Instant submittedAt
        +approve()
        +reject(reason)
        +assign(team)
        +reassign(team)
        +acceptAssignment()
        +updateProgress(nextStatus)
        +cancelAssignment()
    }
    class AdministrativeAddress {
        <<embeddable value object>>
        -String division
        -String district
        -String administrativeArea
        -String subAdministrativeArea
        -String ward
        -String locality
        -String landmark
    }
    class RescueTeam {
        -Long id
        -String name
        -String district
        -boolean active
        -boolean eligible
        -TeamAvailabilityStatus availabilityStatus
        +activate(leader)
        +addMember(member)
        +removeMember(member)
        +markAvailable()
        +markBusy()
        +markUnavailable()
        +refreshMembershipStatus()
    }
    class RescueTeamMember {
        -Long id
        -boolean active
        -Instant joinedAt
        +activate()
        +deactivate()
    }
    class EmergencyStatusHistory {
        -EmergencyStatus status
        -Instant changedAt
        -String note
    }
    class EmergencyProgressUpdate {
        -EmergencyStatus status
        -String note
        -Instant updatedAt
    }
    class AssignmentHistory {
        -AssignmentAction action
        -Instant performedAt
    }
    class TeamMembershipHistory {
        -MembershipHistoryAction action
        -Instant performedAt
        -String note
    }
    class Notification {
        -NotificationType type
        -String title
        -String message
        -Instant createdAt
        -Instant readAt
        +markRead(readAt)
    }
    class AbstractAccountApplication {
        <<abstract mapped superclass>>
        -ApplicationStatus status
        -String reason
        -Instant submittedAt
        -Instant reviewedAt
        +approve(reviewer, account)
        +reject(reviewer, reason)
    }
    class RescueTeamApplication {
        -String proposedTeamName
        -String district
        -String teamDescription
        -String leaderInformation
    }
    class TeamJoinApplication

    AppUser "1" <-- "0..*" EmergencyCase : citizen
    RescueTeam "0..1" <-- "0..*" EmergencyCase : assigned team
    EmergencyCase "1" *-- "0..1" AdministrativeAddress : embedded snapshot
    RescueTeam "1" o-- "0..*" RescueTeamMember : membership rows
    AppUser "1" <-- "0..*" RescueTeamMember : rescue account
    RescueTeam "1" --> "0..1" RescueTeamMember : leaderMemberId
    EmergencyCase "1" <-- "0..*" EmergencyStatusHistory : status timeline
    AppUser "1" <-- "0..*" EmergencyStatusHistory : changed by
    EmergencyCase "1" <-- "0..*" EmergencyProgressUpdate : progress timeline
    AppUser "1" <-- "0..*" EmergencyProgressUpdate : updated by
    EmergencyCase "1" <-- "0..*" AssignmentHistory : assignment audit
    RescueTeam "1" <-- "0..*" AssignmentHistory : selected team
    AppUser "1" <-- "0..*" AssignmentHistory : admin actor
    RescueTeam "1" <-- "0..*" TeamMembershipHistory : membership audit
    RescueTeamMember "1" <-- "0..*" TeamMembershipHistory : member event
    AppUser "1" <-- "0..*" TeamMembershipHistory : actor
    AppUser "1" <-- "0..*" Notification : recipient
    AbstractAccountApplication <|-- RescueTeamApplication
    AbstractAccountApplication <|-- TeamJoinApplication
    RescueTeam "1" <-- "0..*" TeamJoinApplication : target team
    AppUser "0..1" <-- "0..*" AbstractAccountApplication : applicant
    AppUser "0..1" <-- "0..*" AbstractAccountApplication : reviewer
    AppUser "0..1" <-- "0..*" AbstractAccountApplication : created account

    class EmergencyReportService
    class EmergencyReportWriter
    class AdminEmergencyService
    class EmergencyAssignmentService
    class RescueProgressService
    class RescueTeamManagementService
    class NotificationService {
        <<interface>>
        +notifyUser(...)
        +notifyRole(...)
    }
    class DatabaseNotificationService {
        +notifyUser(...)
        +notifyRole(...)
    }
    NotificationService <|.. DatabaseNotificationService
    EmergencyReportService --> EmergencyReportWriter : delegates atomic save
    EmergencyReportWriter --> NotificationService : constructor injection
    AdminEmergencyService --> EmergencyCase : review and priority
    EmergencyAssignmentService --> EmergencyCase : assign and reassign
    EmergencyAssignmentService --> RescueTeam : check and reserve
    RescueProgressService --> EmergencyCase : accept and update
    RescueTeamManagementService --> RescueTeam : manage lifecycle
```

## 3. OOP checklist shown by the diagram

| Requested concept | Existing project implementation |
|---|---|
| Encapsulation | `AbstractAccount` has private account attributes and controlled state methods. `EmergencyCase` keeps lifecycle fields private and changes state through `approve()`, `assign()`, `updateProgress()`, and related methods. |
| Inheritance | `AppUser extends AbstractAccount`; `RescueTeamApplication` and `TeamJoinApplication` extend `AbstractAccountApplication`. |
| Abstraction | `AbstractAccount` is abstract and declares `getRole()`. `NotificationService` is an interface used by workflows instead of depending on its storage implementation. |
| Method overriding | `AppUser.getRole()` overrides the abstract method declared by `AbstractAccount`. |
| Polymorphism | `AbstractAccount.getAuthorities()` calls `getRole()`; the runtime object is `AppUser`, so the overridden `AppUser.getRole()` supplies the stored role. Also, `EmergencyReportWriter` uses the `NotificationService` contract and Spring injects `DatabaseNotificationService`. |
| Composition / association | `EmergencyCase` embeds an `AdministrativeAddress` snapshot and associates with its citizen and assigned team; history rows associate with the emergency/team/account that caused each event. |

## 4. Requested system feature map

| System feature | Existing implementation entry points |
|---|---|
| Login and registration | Frontend `frontend/src/components/auth/AuthPage.jsx`; backend `auth/controller/AuthController.java`, `auth/service/AuthService.java`, `user/AppUser.java`. |
| User dashboard | `frontend/src/components/Dashboard.jsx`; reads role-scoped emergency APIs. |
| Emergency report submission | `frontend/src/components/workspace/CitizenEmergencyForm.jsx`; backend `emergency/controller/CitizenEmergencyController.java`, `emergency/service/EmergencyReportService.java`, `EmergencyCase.java`. |
| Admin dashboard and case management | `frontend/src/components/workspace/AdminAssignments.jsx`; backend `emergency/controller/AdminEmergencyController.java`, `emergency/service/AdminEmergencyService.java`. |
| Rescue team management and assignment | Frontend `RescueTeamManagement.jsx`; backend `rescue/controller/AdminRescueTeamController.java`, `rescue/service/RescueTeamManagementService.java`, `assignment/service/EmergencyAssignmentService.java`. |
| Map-based location view | Frontend `EmergencyMap.jsx` and `MapLocationPicker.jsx`; backend `location/controller/GeocodingController.java`, `location/service/GeocodingService.java`, and `AdministrativeLocationController.java`. |

## Source and scope note

No website, Java source, or database was changed to create these diagrams. The ERD reflects the checked-in Flyway history and current JPA entity mappings, not a live Neon schema inspection. The class diagram reflects Java source under `emergency-management/src/main/java`.
