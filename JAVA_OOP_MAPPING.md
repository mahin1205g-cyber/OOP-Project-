# SERMS Java OOP Demonstration Map

This guide documents the Java implementation in `emergency-management/src/main/java/com/emergency/management`. SERMS uses exactly three stored account roles: `CITIZEN`, `RESCUE_TEAM`, and `ADMIN`. The role selected in the login screen is only a consistency check; Spring Security authorizes using the stored account role.

## Concepts demonstrated in real project code

| Concept | Exact implementation | Teacher-friendly explanation |
|---|---|---|
| Encapsulation | `user/AbstractAccount.java`: private identity and password hash fields; controlled `changePasswordHash`, `disable`, and `enable` methods. `emergency/domain/EmergencyCase.java`: private status, priority, reporter, and team; transitions happen through `approve`, `reject`, `assign`, `reassign`, `acceptAssignment`, `updateProgress`, and `cancelAssignment`. | “The object's state is private. Other classes request an allowed change through its methods.” / “তথ্য private থাকে; নির্দিষ্ট method দিয়েই বৈধ পরিবর্তন করা হয়।” |
| Inheritance | `user/AppUser.java` extends `user/AbstractAccount.java`. | “AppUser inherits common account identity and Spring Security behavior.” / “AppUser base account-এর সাধারণ তথ্য ও behavior পায়।” |
| Abstract class and abstraction | `user/AbstractAccount.java` is abstract and declares `getRole()`. `notification/service/NotificationService.java` and `location/service/GeocodingService.java` define contracts independent of their providers. | “The base and interfaces say what is required while concrete classes provide the behavior.” / “Abstract class ও interface কাজের চুক্তি বলে; implementation কাজটি করে।” |
| Runtime polymorphism | `emergency/service/EmergencyReportWriter.java` and `assignment/service/EmergencyAssignmentService.java` call the injected `NotificationService`; Spring supplies `notification/service/DatabaseNotificationService.java`. `AdministrativeLocationService` is implemented by `location/service/DatabaseAdministrativeLocationService.java`, which delegates point lookup through `AdministrativePointResolver` to `location/service/DghsAdministrativeLocationService.java`. | “The caller uses a contract. Java chooses the implementation supplied by Spring.” / “Caller interface ব্যবহার করে, Spring দেওয়া বাস্তব implementation runtime-এ কাজ করে।” |
| Method overriding | `AppUser.getRole()` overrides the abstract method in `AbstractAccount`; `DatabaseNotificationService` implements `NotificationService`; `NominatimGeocodingService` implements `GeocodingService`. | “A child or implementation supplies behavior declared by its parent contract.” / “Child class বা implementation parent/interface-এর নির্ধারিত method-এর নিজস্ব কাজ দেয়।” |
| Composition and association | `EmergencyCase` references its citizen and optional assigned `RescueTeam`; `EmergencyStatusHistory` references its emergency and authenticated actor; `EmergencyProgressUpdate` references its emergency and staff account; `AssignmentHistory` associates the emergency, selected/prior team, and admin; `Notification` associates a recipient account. `DatabaseAdministrativeLocationService` composes the location repository and point-resolver interface. | “The emergency workflow is built from related objects; the report does not copy user or team records into itself.” / “Report, user, team ও history আলাদা object হিসেবে সম্পর্কিত।” |
| Constructors and objects | `AppUser`, `RescueTeam`, `EmergencyCase`, `EmergencyStatusHistory`, `EmergencyProgressUpdate`, `AssignmentHistory`, and `Notification` initialize required state in constructors. JPA-only no-argument constructors are protected. | “A constructor creates an object in a known initial state.” / “Constructor object তৈরির সময় প্রয়োজনীয় তথ্য দিয়ে প্রাথমিক অবস্থা ঠিক করে।” |
| Exception handling | `shared/exception/BusinessRuleException.java` carries a safe HTTP status and error code. `shared/exception/GlobalExceptionHandler.java` translates business-rule and validation failures into API responses. Services convert invalid lifecycle changes into conflict errors. | “Expected failures become consistent API errors rather than leaking internal details.” / “নিয়মভঙ্গের error এক জায়গায় নিরাপদ API response-এ রূপান্তরিত হয়।” |
| Dependency injection | Controllers and services accept repositories and service contracts in constructors, including `EmergencyReportService`, `AdminEmergencyService`, `EmergencyAssignmentService`, `RescueProgressService`, and `GeocodingController`. | “Spring supplies collaborators; business code does not construct its own database or geocoding provider.” / “Spring প্রয়োজনীয় collaborator দেয়; service নিজে database বা provider বানায় না।” |
| SOLID examples | Single responsibility: controllers map HTTP while services own policy and entities own lifecycle invariants. Open/closed and dependency inversion: reporting depends on `NotificationService`; geocoding controller depends on `GeocodingService`. | “Each class has a focused job and higher-level workflows use contracts.” / “প্রতিটি class নির্দিষ্ট কাজ করে এবং workflow interface-এর ওপর নির্ভর করে।” |

## Runtime polymorphism demonstration

1. `EmergencyReportWriter` declares its dependency as `NotificationService`, not as a database implementation.
2. Spring constructs and injects `DatabaseNotificationService` because it implements that interface.
3. When a citizen submits a report, `EmergencyReportService.submit()` calls `EmergencyReportWriter.create()`, and that writer calls `notificationService.notifyRole(...)`.
4. At runtime Java dispatches the call to `DatabaseNotificationService.notifyRole()`, which persists notifications through `NotificationRepository`.
5. The workflow can use a different `NotificationService` implementation later without changing report submission.

The same runtime dispatch pattern is visible when `GeocodingController` calls `GeocodingService.searchBangladesh()` and Spring supplies `NominatimGeocodingService`. For administrative forms, `AdministrativeLocationController` calls `AdministrativeLocationService.findOptions()` while Spring supplies `DatabaseAdministrativeLocationService`; that service calls the JPA repository for dropdowns and delegates map-point lookup through `AdministrativePointResolver`.

বাংলায় উপস্থাপনা: `EmergencyReportService` শুধু `NotificationService` interface জানে। Spring `DatabaseNotificationService` দেয়। report জমা হলে interface method call runtime-এ database implementation চালায়। তাই caller বদলানো ছাড়াই notification implementation বদলানো সম্ভব।

Location example: `AdministrativeLocationController` stores its dependency as `AdministrativeLocationService`. Spring injects `DatabaseAdministrativeLocationService`, which overrides `findOptions()` and `resolvePoint()`. Dropdown options come from `BangladeshAdministrativeLocationRepository`; `resolvePoint()` is delegated to the separate `AdministrativePointResolver` implementation.

## Small code demonstration

`EmergencyCase` owns its own status transition:

```java
public void approve() {
    requireStatus(EmergencyStatus.PENDING);
    this.status = EmergencyStatus.APPROVED;
    this.rejectionReason = null;
}
```

The status field is private, and `requireStatus` rejects an invalid transition before the state changes. / `status` private; বৈধ PENDING অবস্থা না হলে approve কাজটি হবে না।

## Important Java class map

Paths below are relative to `emergency-management/src/main/java/com/emergency/management/`.

### Accounts, security, and recovery

| File | Responsibility and concrete OOP evidence |
|---|---|
| `user/AbstractAccount.java` | Abstract account base; encapsulates account fields; declares `getRole()`; implements `UserDetails`; `getAuthorities()` dispatches to the concrete role implementation. |
| `user/AppUser.java` | Persists one account; extends `AbstractAccount`; overrides `getRole()`; associates rescue staff with a `RescueTeam`; contains no NID field. |
| `user/Role.java` | Restricts roles to the three approved account types. |
| `user/UserRepository.java` | Spring Data persistence abstraction for username/email, uniqueness, enabled accounts, and role lookups. |
| `security/AuthenticatedUserService.java` | Gets the current account from Spring Security; services never accept a caller-supplied actor ID. |
| `security/AccountDetailsService.java` | Implements Spring Security's `UserDetailsService` and resolves persisted users. |
| `security/SecurityConfig.java` | Configures BCrypt, JWT, CORS, stateless authentication, and URL role rules. |
| `auth/service/AuthService.java` | Authenticates credentials and checks the selected login tab against the stored role; public registration creates citizens only. |
| `auth/service/JwtTokenService.java` | Issues the signed token and safe account response; derives `teamLeader` from the persisted active membership and `leaderMemberId`, not a stale legacy team link. |
| `application/service/ApplicationAccountFactory.java` | Validates unique account details, selects permitted account roles through server-side callers, applies BCrypt, and constructs stored accounts. |
| `auth/service/RecoveryService.java` | Matches the submitted registered username/contact or full-name/contact; direct password recovery hashes the new password with the injected BCrypt encoder. |
| `application/service/TeamLeaderService.java` | Resolves the authenticated leader’s own team, validates and links an existing eligible RESCUE_TEAM account, enforces capacity and minimum roster size, and writes membership history. |
| `application/controller/TeamLeaderController.java` | Exposes leader-only eligible-account, membership, join-application review, and member-removal routes; ownership comes from the server security context. |
| `rescue/dto/RegisterRescueTeamMemberRequest.java` | Validates the account fields accepted by ADMIN-only rescue-member registration. |
| `shared/exception/BusinessRuleException.java` | Custom exception with an HTTP status and stable error code. |
| `shared/exception/GlobalExceptionHandler.java` | Converts validation and business exceptions into safe responses. |

### Map, emergency reporting, and tracking

| File | Responsibility and concrete OOP evidence |
|---|---|
| `location/service/GeocodingService.java` | Provider-independent search and reverse-geocoding contract. |
| `location/service/NominatimGeocodingService.java` | Implements `GeocodingService`; sends identified, throttled, cached requests, rejects out-of-country points, and falls back to official area names or the verified coordinates when street geocoding is unavailable. |
| `location/service/AdministrativeLocationService.java` | Contract for administrative dropdown options and point-to-area lookup; callers do not depend on a storage or GIS provider. |
| `location/service/DatabaseAdministrativeLocationService.java` | Implements `AdministrativeLocationService`; queries Neon-backed options and composes an independent point resolver. |
| `location/service/AdministrativePointResolver.java` | Small abstraction for reverse point lookup, separate from dropdown storage. |
| `location/service/DghsAdministrativeLocationService.java` | Implements `AdministrativePointResolver`; uses DGHS ward geometry only to resolve map/GPS coordinates. |
| `location/domain/BangladeshAdministrativeLocation.java` | Encapsulated JPA entity for one official ward and its division-to-union names, official codes, and source. |
| `location/repository/BangladeshAdministrativeLocationRepository.java` | Parent-filtered, parameterized distinct-name queries for each cascading dropdown level. |
| `location/controller/AdministrativeLocationController.java` | CITIZEN-only read routes for divisions, districts, upazilas, unions, wards, and map-point resolution. |
| `location/dto/AdministrativeLocationLevel.java` | Type-safe enum prevents client input from selecting arbitrary GIS fields. |
| `location/dto/AdministrativeAddressDetails.java` | Immutable API value object; converts between report request/response data and the embedded address object. |
| `location/service/BangladeshBoundaryService.java` | Loads the bundled Bangladesh GeoJSON and encapsulates polygon point checks used for search and report validation. |
| `location/controller/GeocodingController.java` | Validates explicit citizen search/reverse requests and delegates through the geocoding interface. |
| `location/dto/GeocodingResult.java` | Immutable result containing the display label, exact coordinates, and a fallback flag so the UI can disclose area/coordinate labels. |
| `emergency/domain/EmergencyCase.java` | Owns valid lifecycle transitions and priority rules; associates citizen/team; stores required contact number and optional coordinates. |
| `emergency/domain/AdministrativeAddress.java` | Encapsulated JPA embeddable composed into `EmergencyCase`; stores division, district, upazila/metropolitan area, union, ward, locality, and landmark as a report snapshot. |
| `emergency/domain/EmergencyStatus.java` | Typed lifecycle: `PENDING`, `APPROVED`, `REJECTED`, `ASSIGNED`, `ACCEPTED`, `IN_PROGRESS`, `RESOLVED`. |
| `emergency/domain/EmergencyPriority.java` | Typed admin priority levels: LOW, MEDIUM, HIGH, CRITICAL. |
| `emergency/domain/EmergencyStatusHistory.java` | Stores each real transition, prior/current status, actor, note, and timestamp. |
| `emergency/domain/EmergencyProgressUpdate.java` | Stores a rescue team's progress/final report and authenticated staff member. |
| `emergency/repository/EmergencyRepository.java` | Defines citizen/team-scoped queries and pessimistic locking for concurrent changes. |
| `emergency/repository/EmergencyStatusHistoryRepository.java` | Loads chronological lifecycle events. |
| `emergency/repository/EmergencyProgressUpdateRepository.java` | Persists and loads chronological rescue notes. |
| `emergency/service/EmergencyReportService.java` | Validates contact/coordinates, gets the authenticated citizen, returns same-user idempotent retries, recovers a concurrent UUID-key winner, and logs SQLState/constraint metadata for a rejected insert without logging report values. |
| `emergency/service/CreateEmergencyReportCommand.java` | Immutable command carries validated facts and citizen ID into the writer transaction; the writer reloads a managed AppUser association. |
| `emergency/service/EmergencyReportWriter.java` | Runs the report insert, PENDING history, and admin notification in a separate atomic transaction. A unique-key race rolls back this writer before the caller reads the winning report. |
| `emergency/service/AdminEmergencyService.java` | Filters the admin queue; approves/rejects with a reason; changes priority; composes admin details from histories. |
| `emergency/service/RescueProgressService.java` | Resolves the authenticated account through active `RescueTeamMember` membership; lists only that team's assignments and records the real member ID/time for progress. |
| `emergency/controller/CitizenEmergencyController.java` | Exposes citizen submit/list/own-tracking endpoints. |
| `emergency/controller/AdminEmergencyController.java` | Exposes admin-only queue, details, review, priority, and assignment endpoints. |
| `emergency/controller/RescueTeamController.java` | Exposes own worklist, accept, and progress actions; does not expose ownership assignment. |
| `emergency/dto/CitizenEmergencyRequest.java` | Validated report data with Bangladesh contact format, optional coordinate pair, structured address DTO, and idempotency UUID; no citizen ID, priority, status, or team ID. |
| `emergency/dto/EmergencyResponse.java` | Authorized response includes emergency contact; ownership/admin/assigned-team endpoints control who can receive it. |
| `emergency/dto/EmergencyTrackingResponse.java` | Composition of safe report data, status history, and progress notes. |
| `emergency/dto/AdminEmergencyQueueItem.java` | Admin-only report projection with citizen contact details. |
| `emergency/dto/AdminEmergencyDetailsResponse.java` | Composition of admin queue item and status/progress/assignment histories. |
| `emergency/dto/RejectionRequest.java` | Requires an admin rejection reason. |
| `emergency/dto/PriorityUpdateRequest.java` | Uses the priority enum as typed admin input. |

### Rescue assignment and notifications

| File | Responsibility and concrete OOP evidence |
|---|---|
| `rescue/domain/RescueTeam.java` | Encapsulates activation and availability through `activate`, `deactivate`, `markBusy`, `markAvailable`, and `markUnavailable`; associates the selected leader account. |
| `rescue/domain/RescueTeamMember.java` | Associates one real `AppUser` with a team and encapsulates active membership through `activate`/`deactivate`. |
| `rescue/domain/TeamAvailabilityStatus.java` | Type-safe `AVAILABLE`, `BUSY`, `UNAVAILABLE` states. Team services control these transitions. |
| `rescue/domain/TeamCapacityGuard.java` | Entity for the database singleton row pessimistically locked before team/member capacity writes. |
| `rescue/repository/RescueTeamRepository.java` | Abstracts team persistence, availability counts, and locked reads. |
| `rescue/repository/RescueTeamMemberRepository.java` | Abstracts member/team membership lookups and active-team uniqueness checks. |
| `rescue/repository/TeamCapacityGuardRepository.java` | Exposes a `PESSIMISTIC_WRITE` lock for serialized capacity operations. |
| `rescue/service/RescueTeamManagementService.java` | Encapsulates Admin team lifecycle; transactionally enforces the 20-team cap, five-to-thirty active-member rule, one active team per member, leader selection and availability rules. Stores passwords as BCrypt hashes. |
| `rescue/controller/AdminRescueTeamController.java` | Exposes only `/api/admin/rescue-teams/**`; route and service both require ADMIN. |
| `rescue/dto/CreateRescueTeamRequest.java` | Immutable validated team name/district input. |
| `rescue/dto/RegisterRescueTeamMemberRequest.java` | Immutable validated real member account input; has no role selector, and service fixes the role to RESCUE_TEAM. |
| `rescue/dto/TeamActivationRequest.java` | Selects activation state and a leader membership ID, which the service verifies belongs to that team. |
| `rescue/dto/TeamAvailabilityRequest.java` | Uses `TeamAvailabilityStatus`; clients cannot directly set BUSY because assignments manage it. |
| `rescue/dto/RescueTeamMemberResponse.java` | Safe member projection that omits password hashes. |
| `rescue/dto/RescueTeamManagementResponse.java` | Composes team state, selected leader, actual members, and active assignment workload for admin. |
| `rescue/dto/RescueTeamCapacityResponse.java` | Immutable aggregate for total/active/available/busy teams and registered member count. |
| `rescue/dto/TeamActiveAssignmentResponse.java` | Safe current emergency summary displayed on the team management card. |
| `rescue/dto/TeamAssignmentHistoryResponse.java` | Safe historical assignment event with emergency ID, old/new team, admin username, and timestamp. |
| `assignment/domain/AssignmentHistory.java` | Records old/new team, authenticated admin, action, and time. |
| `assignment/domain/AssignmentAction.java` | Finite enum for assignment, reassignment, and cancellation. |
| `assignment/repository/AssignmentHistoryRepository.java` | Abstracts assignment audit persistence. |
| `assignment/service/EmergencyAssignmentService.java` | Transactionally checks admin identity, emergency status, team role/eligibility/availability; changes assignment and persists history/notifications together. |
| `assignment/dto/AssignmentRequest.java` | Accepts only a requested team ID; server checks existence and eligibility. |
| `assignment/dto/AssignmentHistoryResponse.java` | Immutable safe history projection. |
| `notification/service/NotificationService.java` | Contract for storing user/role notifications and account-scoped reads. |
| `notification/service/DatabaseNotificationService.java` | Implements the notification contract with persistent recipient-scoped inbox and read actions. |
| `notification/domain/Notification.java` | Encapsulates recipient, event, content, creation time, and read timestamp. |
| `notification/domain/NotificationType.java` | Finite set of server-generated workflow events. |
| `notification/repository/NotificationRepository.java` | Restricts list/read lookup to the recipient. |
| `notification/controller/NotificationController.java` | Exposes the authenticated user's inbox and mark-read endpoint. |

### API boundary records

Records such as `EmergencyResponse`, `NotificationResponse`, `EmergencyStatusHistoryResponse`, `EmergencyProgressUpdateResponse`, `GeocodingResult`, `AdminEmergencyQueueItem`, and `AdminEmergencyDetailsResponse` are immutable projections. They prevent controllers from serializing JPA entity graphs or password data.

## Database and lifecycle demonstration

`EmergencyCase` is the aggregate that guards legal transitions. Services obtain the current actor from `AuthenticatedUserService` and perform the aggregate change plus the matching status/assignment/progress history and notifications in a transaction. Citizens are filtered by their account; rescue staff are scoped through their active `RescueTeamMember` association (with a compatibility path for pre-existing legacy assignments); admin endpoints and service methods both enforce ADMIN authority.

Emergency IDs remain database-generated `IDENTITY` values; the request never supplies an emergency ID. `submissionKey` is a separate UUID used only to make retries idempotent. If two requests race on that unique key, `EmergencyReportWriter` rolls back its complete report/history/notification transaction and `EmergencyReportService` returns the winning same-citizen report instead of reporting a false save failure. V6 also advances the existing identity sequence to at least the greatest stored/generated ID without rewriting report rows.

Flyway migration files live under `emergency-management/src/main/resources/db/migration/`. `V1__initial_serms_schema.sql` describes a fresh schema. `V2__emergency_lifecycle_map_and_notifications.sql` adds nullable coordinates for existing rows, priority/rejection fields, status-history and notification tables, and maps legacy `SUBMITTED`/`UNDER_REVIEW` values to `PENDING`. `V3__structured_emergency_location_and_idempotency.sql` adds nullable administrative address snapshot columns and a unique nullable submission UUID index; it does not delete report rows. `V4`/`V5` manage the official Bangladesh location lookup table. `V6__emergency_contact_and_rescue_team_management.sql` backfills report contacts from existing citizen mobile numbers, resynchronizes the emergency identity sequence without deleting reports, creates persisted team-member and capacity-guard tables, migrates each legacy team account into a member row, and adds the initial capacity controls. `V7__admin_applications_and_team_membership_workflow.sql` adds historical admin-application and membership-history tables and the then-used admin privilege column, then replaces V6's old five-person/global member limits with a five-to-thirty active-member rule. `V8__remove_super_admin_privilege.sql` drops only that old privilege index, constraint, and column; it preserves all account rows and their ADMIN roles. Hibernate remains in `validate` mode.

## Rescue team OOP walkthrough

1. `RescueTeamManagementService.createTeam()` receives a validated request, locks `TeamCapacityGuard`, checks the 20-team limit, and constructs a draft `RescueTeam`. This is encapsulation plus constructor-based object creation.
2. `registerMember()` checks the registered-account and per-team limits, hashes the supplied password with injected `PasswordEncoder`, creates an `AppUser` with the fixed `RESCUE_TEAM` role, and composes it with the selected team in a `RescueTeamMember` object.
3. `setActivation()` verifies at least five active persisted members, no more than thirty, and that the chosen leader is one of them. It invokes `RescueTeam.activate(leader)`. The database's deferred constraint trigger validates the final committed state; the partial unique index prevents one member from belonging to two active teams.
4. `EmergencyAssignmentService.findEligibleTeam()` locks the team and checks persisted activation, availability, five-to-thirty enabled member accounts, and current workload. It then calls `EmergencyCase.assign()` and `RescueTeam.markBusy()` in one transaction.
5. `RescueProgressService` resolves each staff account from Spring Security, looks up its active membership, and allows updates only when that membership's team owns the emergency. The member account ID and timestamp are stored in `EmergencyProgressUpdate`.

Practical presentation: approve a team application; its applicant becomes the first RESCUE_TEAM leader and the team starts in `NEEDS_MEMBERS`. Approve four real member applications; after the fifth active member joins, the team becomes `ACTIVE`. A 31st active member is rejected. Assign an approved emergency: the team moves from AVAILABLE to BUSY, and each active member receives a notification. A team member can update only that team's work; another team receives HTTP 403.

## Website Admin setup and membership workflow

The account `Role` enum remains exactly `CITIZEN`, `RESCUE_TEAM`, and `ADMIN`; all ADMIN accounts have the same authority. `GET /api/auth/admin-setup` reports whether any ADMIN exists. `POST /api/auth/admin-setup` creates the first one only: `AdminAccountService.createFirstAdmin()` takes a transaction-scoped PostgreSQL advisory lock, rechecks the role count, hashes the password through the injected BCrypt `PasswordEncoder`, validates unique identity fields, and saves with the server-selected `Role.ADMIN`. A concurrent second request receives HTTP 409. The page redirects to Admin login; no setup credentials are needed in the environment.

After setup, the public creation endpoint is closed. An authenticated ADMIN can list or create peer accounts through `/api/admin/accounts`; both the controller and service require `hasRole('ADMIN')`. The request has no role field, and public citizen registration continues to assign `Role.CITIZEN` in `AuthService`. `AdminAccountResponse` never includes password data. The old admin-application table from V7 is retained for data preservation but no longer has an API or entity mapping. `StoredRoleJwtAuthenticationConverter` reloads the current database role for every request.

The application routes are:

- First Admin setup: `GET /api/auth/admin-setup`, `POST /api/auth/admin-setup` (public status; creation is transactionally one-time).
- Admin Dashboard accounts: `GET /api/admin/accounts`, `POST /api/admin/accounts` (ADMIN-only; creates equal-permission ADMIN accounts).
- Public submissions and safe team chooser: `POST /api/auth/applications/rescue-team`, `GET /api/auth/applications/teams`, `POST /api/auth/applications/team-join`.
- Admin rescue-team application review: `GET /api/admin/applications/rescue-teams`, `POST /api/admin/applications/rescue-teams/{id}/approve|reject`.
- Team leader's own team and membership: `GET /api/rescue-team/team`, `GET /api/rescue-team/team/eligible-members`, `POST /api/rescue-team/team/members` (adds a previously registered eligible account), `DELETE /api/rescue-team/team/members/{memberId}`, `GET /api/rescue-team/team/membership-history`, `GET /api/rescue-team/team/join-applications`, `POST /api/rescue-team/team/join-applications/{id}/approve|reject`.
- Admin membership management, history, and leader appointment: `DELETE /api/admin/rescue-teams/{teamId}/members/{memberId}`, `GET /api/admin/rescue-teams/{teamId}/membership-history`, `PATCH /api/admin/rescue-teams/{teamId}/leader`.

| File | Responsibility and exact OOP evidence | Teacher explanation |
|---|---|---|
| `application/domain/ApplicationStatus.java` | Type-safe `PENDING`, `APPROVED`, `REJECTED` state shared by the application entities. | “Enum দিয়ে application status-এর অনুমোদিত মান সীমিত করেছি।” |
| `application/domain/AbstractAccountApplication.java` | Abstract mapped superclass with private applicant fields; `approve()` and `reject()` enforce a one-way review lifecycle and clear the pending BCrypt hash; `RescueTeamApplication` and `TeamJoinApplication` inherit it. Hash is hidden from JSON. | “একই applicant ও review behavior parent class-এ আছে, কিন্তু প্রতিটি application আলাদা table ও নিজের তথ্য রাখে।” |
| `application/domain/RescueTeamApplication.java` | Extends common review data with proposed team name, district, description and leader information. | “Team-এর proposal review হলে service team ও leader account এক transaction-এ তৈরি করে।” |
| `application/domain/TeamJoinApplication.java` | Extends common review lifecycle and associates one request with its selected `RescueTeam`. | “আবেদনকারী team বেছে দিলেও server ওই team-এর appointed leader ছাড়া membership দেয় না।” |
| `application/domain/TeamMembershipHistory.java` and `MembershipHistoryAction.java` | Immutable association of team, member, authenticated actor, action, timestamp and note; actions are a closed enum. | “Join, remove ও leader appointment-এর history আলাদা table-এ থাকে।” |
| `application/service/ApplicationAccountFactory.java` | Constructor-injected `UserRepository` and `PasswordEncoder`; `encodeSubmittedPassword()` stores BCrypt hashes; `create()` always receives a server-selected `Role` and rechecks unique username/email/mobile. | “Client role পাঠাতে পারে না; approval service CITIZEN/ADMIN/RESCUE_TEAM নির্ধারণ করে।” |
| `auth/controller/AdminSetupController.java` | Exposes setup availability and the one-time first-admin request; validates input and returns only safe account fields. | “প্রথম Admin website form থেকে তৈরি হয়; password বা role response-এ আসে না।” |
| `application/controller/AdminAccountController.java` | `/api/admin/accounts` endpoints are guarded with `@PreAuthorize("hasRole('ADMIN')")` for listing and creating peer administrators. | “প্রতিটি ADMIN একই role দিয়ে অন্য ADMIN তৈরি করতে পারে।” |
| `application/service/AdminAccountService.java` | `createFirstAdmin()` runs transactionally, takes `pg_advisory_xact_lock`, rechecks `countByRole(ADMIN)`, and calls the factory with `Role.ADMIN`; additional creation is method-authorized and shares the same safe creation path. | “দুটি প্রথম setup request একসঙ্গে এলে database lock serialize করে; দ্বিতীয়টি account তৈরি করতে পারে না।” |
| `application/service/RescueTeamApplicationService.java` | Admin-only review; approval creates the team, BCrypt-backed leader account, first membership and both membership-history events in one transaction. | “Proposal approve হলে applicant-ই initial leader; শুরুতে এক সদস্য থাকায় status NEEDS_MEMBERS।” |
| `application/service/TeamJoinApplicationService.java` | Public submission, public safe team options, leader-only pending list and decisions; approval caps active membership at 30, creates a RESCUE_TEAM account, adds it to the ArrayList and persists status/history. | “Team ID request-এ থাকলেও service authenticated leader-এর team-এর সঙ্গে মিলিয়ে দেখে।” |
| `application/service/TeamLeaderService.java` | Resolves the leader's team from the authenticated identity; lists only enabled, unassigned RESCUE_TEAM accounts; under a row lock, validates and adds an existing account, or removes a non-leader while preserving the five-member floor; records the authenticated actor in membership history. | “Request-এ user ID থাকলেও server role, enabled state, existing membership, own-team ownership ও capacity যাচাই করে; leader নিজের team-ই manage করে।” |
| `application/dto/AddExistingTeamMemberRequest.java` and `EligibleRescueMemberResponse.java` | Immutable request/response records. The request accepts only a positive account ID; the response exposes safe profile fields and no password or role mutation. | “ID শুধু কোন account বোঝায়; server সেটিকে যাচাই করে, আর response-এ কোনো credential নেই।” |
| `application/controller/TeamLeaderController.java` | Role-protected routes expose `GET /eligible-members`, `POST /members`, and `DELETE /members/{memberId}`; the service performs team-leader ownership checks. | “Controller route guard করে; service authenticated leader-এর appointment ও own team মিলিয়ে দেখে।” |
| `application/service/AdminTeamLeaderService.java` | Admin-only leader appointment; validates active membership belongs to the path team and records authenticated Admin actor/time. | “Admin leader বেছে দেয়; team member নিজে leader হয়ে যেতে পারে না।” |
| `application/service/TeamMembershipHistoryService.java` | Admin can query any team's history; a leader can query only their own team; maps private entities to safe immutable DTOs. | “History endpoint-এ role-এর পাশাপাশি team ownership-ও যাচাই হয়।” |
| `security/StoredRoleJwtAuthenticationConverter.java` | Implements Spring `Converter<Jwt, AbstractAuthenticationToken>` and overrides `convert()`; each request loads current account authorities rather than trusting the old role claim. | “Runtime polymorphism: Spring interface-এর `convert()` call করে; SERMS implementation DB থেকে বর্তমান role ফেরত দেয়।” |
| `rescue/domain/RescueTeam.java` | JPA association is initialized with `new ArrayList<>()`; `addMember()` uses `contains()`/`add()`, `removeMember()` uses `remove()`, `activeMemberCount()` iterates and counts, and activation checks team size and leader. Status and availability are encapsulated in domain methods. | “ArrayList শুধু cache নয়—domain aggregate-এর member changes ও readiness গণনা করে; JPA table-ই স্থায়ী তথ্য রাখে।” |
| `rescue/service/RescueTeamManagementService.java` | Uses `ArrayList<RescueTeamMember>` snapshots, `.add()`, `.size()` and iteration to validate up to 30 members during activation; constructor-injected repositories, encoder, identity and history abstractions keep create/register/remove/lifecycle operations transactional. | “পাঁচজন হলে দল active হয়, ত্রিশজন পর্যন্ত নেওয়া যায়; ArrayList-এ eligibility check করা হয়।” |

### Real runtime polymorphism example: stored account role during JWT verification

1. Spring Security declares the dependency as `Converter<Jwt, AbstractAuthenticationToken>`.
2. `SecurityConfig` injects `StoredRoleJwtAuthenticationConverter` into the OAuth resource-server chain.
3. For each signed JWT, Spring calls the overridden `convert(Jwt)` method through the `Converter` interface.
4. At runtime this implementation asks `AccountDetailsService` for the current database account and returns that account's current authorities.
5. Revoking an ADMIN role changes authorization immediately for that existing token; the client cannot keep old ADMIN access by reusing its role claim.

`NotificationService` → `DatabaseNotificationService` remains a second concrete example: emergency/application workflows call the interface method while Spring dispatches to the database implementation at runtime.

The location lookup routes remain `GET /api/locations/divisions`, `/districts?division=...`, `/upazilas?division=...&district=...`, `/unions?division=...&district=...&upazila=...`, `/wards?division=...&district=...` (optional `upazila` and `union` filters), and `/resolve?latitude=...&longitude=...`. Spring Security and the controller restrict these routes to CITIZEN. Dropdown options now query Neon; `/resolve` still uses the DGHS-hosted `All_Wards_main` polygon service because the imported table contains names and codes, not boundary geometry. Set `DGHS_LOCATION_LAYER_URL` only when configuring a verified replacement for map-point lookup. Source administrative names are English; UI labels are translated separately.

### Current team pages and emergency-save diagnostics

- Admin Team List uses the existing ADMIN-only `GET /api/admin/rescue-teams` endpoint. It displays real team state, eligibility, leader, member roster, assignment workload, and current assignments, with a link to the existing Team Management page.
- The appointed rescue leader gets a separate Member Management page. It calls `GET /api/rescue-team/team`, `GET /api/rescue-team/team/eligible-members`, `POST /api/rescue-team/team/members` with `{ "userId": ... }`, and `DELETE /api/rescue-team/team/members/{memberId}`. The server derives the team and actor from Spring Security, accepts only enabled RESCUE_TEAM accounts without another active membership, serializes additions on the team's row, and rejects removals from an active team that would leave fewer than five active members. No account is created and no password is accepted by this flow.
- ADMIN can also remove an active non-leader member through `DELETE /api/admin/rescue-teams/{teamId}/members/{memberId}`. Both leader and admin removal are transactional, preserve inactive membership rows for audit, and write the authenticated actor and action to membership history. Removing the current leader requires an Admin to appoint a different active member first.
- Citizen report submission remains `POST /api/citizen/emergencies`; it already validates the authenticated citizen, coordinates, normalized contact, and idempotency key, then commits the emergency, initial history, and admin notification together through `EmergencyReportWriter`. Previously, the service swallowed the database cause and returned only `REPORT_SAVE_CONFLICT`. It now logs only SQLState, constraint name, and exception type, while keeping submitted values and SQL bind values out of logs and retaining a generic safe client response. This reveals the exact Neon constraint after a manual retry; the screenshot alone cannot identify a database-specific runtime cause.

## Local configuration

Set `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, and `SERMS_JWT_SECRET` (at least 32 UTF-8 bytes). For map lookup, `NOMINATIM_BASE_URL` and an identifying `NOMINATIM_USER_AGENT` can be set; map requests are user-triggered, cached, and throttled. Dropdowns use the imported Neon table. DGHS GIS and OSM tiles still require internet access for map point resolution and map display. Set `FRONTEND_ORIGIN` and `FRONTEND_BASE_URL` for the actual frontend host. Password/username recovery email remains disabled until SMTP configuration is supplied.

Frontend: from `frontend`, run `npm install` if dependencies have not been installed, then `npm run dev`.

Backend: from `emergency-management`, run `./mvnw spring-boot:run` (Windows PowerShell: `./mvnw.cmd spring-boot:run`) after setting the environment variables.
