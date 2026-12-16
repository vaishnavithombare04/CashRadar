# CashRadar — Complete Project Guide (Start-to-End Working, All Files & Testing Steps)

**Project Name:** CashRadar (Smart ATM Cash Availability & Locator System)  
**Tech Stack:** Java 21, Spring Boot 3.3.5, Spring MVC, JSP + JSTL, Spring Security (Session + Form Login for Web, Stateless JWT for REST API), Spring Data JPA / Hibernate, MySQL 8.0, Maven, JUnit 5 + Mockito + MockMvc.

---

## 1. How CashRadar Works (Start to End)

1. **Application Startup (`SmartAtmApplication.java`)**
   - Boots Embedded Tomcat on **port `8081`** (configured in `application.properties`).
   - Connects to MySQL (`smart_atm_db`) using credentials from `application-local.properties` or environment variables (`DB_USERNAME`, `DB_PASSWORD`).
   - Hibernate validates/updates all 10 tables (`users`, `atms`, `atm_services`, `atm_service_mapping`, `cash_denominations`, `cash_updates`, `cash_update_details`, `issue_reports`, `issue_history`, `audit_logs`).

2. **Dual Security Architecture (`SecurityConfig.java`)**
   - **Web Chain (`@Order(2)` — Session + CSRF + Form Login):**
     - Only `/login`, `/register`, `/access-denied`, and static assets (`/css/**`, `/js/**`, `/images/**`) are accessible without logging in.
     - **All main pages require login:** visiting `/` or `/atms/**` while signed out redirects to `/login`.
     - `/issues/**` requires `ROLE_CUSTOMER`.
     - `/admin/**` requires `ROLE_OPS_ADMIN` or `ROLE_SYS_ADMIN`.
     - `/sysadmin/**` requires `ROLE_SYS_ADMIN`.
   - **REST API Chain (`@Order(1)` — Stateless JWT for `/api/**`):**
     - `POST /api/auth/login` & `POST /api/auth/register` are public.
     - `JwtAuthenticationFilter` validates `Authorization: Bearer <token>` on every `/api/**` request.
     - `GET /api/atms/**` requires any valid JWT; `POST`/`PUT`/`DELETE /api/atms/**` require `ROLE_OPS_ADMIN` or `ROLE_SYS_ADMIN`.

3. **Customer End-to-End Flow**
   - Register at `/register` (`AuthController` → `AuthService` hashes password with BCrypt and assigns `ROLE_CUSTOMER`).
   - Sign in at `/login` (`CustomUserDetailsService` loads user from `users`).
   - Lands on `/` (`AtmSearchController`): search active ATMs by **city**, **area**, **PIN code**, **operational status**, and **supported services** with pagination (`AtmSearchService`).
   - Click **View Details** (`/atms/{id}`): view address, supported services, **estimated** cash total, denomination breakdown, **last-updated timestamp**, and **freshness badge** (`CashFreshnessService`: *Recently Updated*, *Update May Be Old*, or *Not Available / No Update Recorded*).
   - Click **Report an Issue for This ATM** (`/issues/report?atmId=...`): submit an issue (`IssueService` generates unique reference `ISS-...` and saves `OPEN` status).
   - Track personal complaints at `/issues/my` (strictly filtered to the logged-in user; accessing another user's issue throws `UnauthorizedIssueAccessException`).

4. **Operations Admin End-to-End Flow (`ROLE_OPS_ADMIN`)**
   - **Dashboard (`/admin/dashboard`):** View live ATM counts, stale cash alerts, open complaints, and recent cash updates (`DashboardController` / `DashboardService`).
   - **ATM Master & Services (`/admin/atms`):** Add/edit ATMs, validate unique `atm_code`, map multiple services (`AtmServiceTypeService` → `atm_service_mapping`), change operational status, or soft-deactivate without deleting history (`AdminAtmController` / `AtmService`).
   - **Cash Availability (`/admin/cash/update/{atmId}`, `/admin/cash/history/{atmId}`):** Enter non-negative whole-number note counts per denomination (₹100, ₹200, ₹500). `CashAvailabilityService` calculates `denominationValue × noteCount` and `totalEstimatedCash`, saves a **new immutable** `CashUpdate` + `CashUpdateDetail` snapshot, and logs `UPDATE_CASH` in `audit_logs`.
   - **Issue Queue (`/admin/issues`):** Review customer complaints, transition `OPEN` → `IN_PROGRESS` → `RESOLVED` with resolution notes, and record every transition in `issue_history`.
   - **Reports (`/admin/reports/atms`, `/admin/reports/cash`, `/admin/reports/issues`):** View all 9 operational, cash, complaint, and audit reports (`ReportController` / `ReportService`).

5. **System Admin End-to-End Flow (`ROLE_SYS_ADMIN`)**
   - **User Management (`/sysadmin/users`):** View all accounts and assign/change roles (`ROLE_CUSTOMER`, `ROLE_OPS_ADMIN`, `ROLE_SYS_ADMIN`) via `UserManagementService`.
   - **Audit Logs (`/sysadmin/audit-logs`):** Filter and review all sensitive administrative actions recorded by `AuditService` (`SystemAdminController`).

---

## 1A. Complete Program Execution Flow

### A. Browser / JSP Request Flow (Session + Form Login)
```text
Browser Request (e.g. GET / or POST /admin/cash/update/1)
   ↓
Spring Security Web Chain (@Order 2 in SecurityConfig)
   ├── Unauthenticated on /, /atms/**, /issues/**, /admin/**, /sysadmin/** ──► Redirect to /login
   ├── Wrong Role (e.g. CUSTOMER hits /admin/**) ───────────────────────────► Forward to /access-denied (403)
   └── Authorized + Valid CSRF Token (for POST)
          ↓
Spring MVC DispatcherServlet ──► @Controller (validates @Valid DTOs / BindingResult)
          ↓
@Service (@Transactional business rules, calculations, AuditService logging)
          ↓
Spring Data JPA @Repository ──► Hibernate ORM ──► MySQL 8.0 (smart_atm_db)
          ↓
Controller populates Model ──► InternalResourceViewResolver (/WEB-INF/views/*.jsp)
          ↓
Rendered HTML sent to Browser
```

### B. REST API / Postman Request Flow (Stateless JWT)
```text
Postman Request (e.g. POST /api/atms with Header "Authorization: Bearer <jwt>")
   ↓
Spring Security API Chain (@Order 1 in SecurityConfig, /api/**)
   ├── /api/auth/login or /api/auth/register ──► Permitted (issues signed HS256 JWT)
   └── Other /api/** ──► JwtAuthenticationFilter extracts Bearer token
          ├── Missing / Invalid / Expired JWT ──► 401/403 Blocked
          └── Valid JWT ──► Loads CustomUserDetails ──► Checks Role (OPS_ADMIN/SYS_ADMIN for writes)
                 ↓
@RestController (AuthRestController / AtmController) ──► @Service ──► @Repository ──► MySQL 8.0
                 ↓
JSON Response returned to Postman
```

---

## 1B. Complete URL & Role Flow Reference

### 1. Public Auth Routes (No Login Required)
| Method | URL | Controller | Target View / Redirect |
|---|---|---|---|
| `GET` | `/login` | `AuthController` | `auth/login.jsp` |
| `POST` | `/login` | Spring Security | Authenticates via `CustomUserDetailsService` + BCrypt → redirects to `/` (or `/login?error=true`) |
| `GET` | `/register` | `AuthController` | `auth/register.jsp` |
| `POST` | `/register` | `AuthController` | Validates `RegisterDto`, creates `ROLE_CUSTOMER` → redirects to `/login?registered=true` |
| `POST` | `/logout` | Spring Security | Invalidates session, clears `JSESSIONID` → redirects to `/login?logout=true` |
| `GET` | `/access-denied` | `AuthController` | `auth/access-denied.jsp` (403) |

### 2. Customer & Authenticated Locator Routes
| Method | URL | Required Role | Controller | Target View / Redirect |
|---|---|---|---|---|
| `GET` | `/` | Any Logged-in User | `AtmSearchController` | `customer/atm-search.jsp` (search form + recently updated active ATMs) |
| `GET` | `/atms/search` | Any Logged-in User | `AtmSearchController` | `customer/atm-search-results.jsp` (paginated active ATMs + filters) |
| `GET` | `/atms/{id}` | Any Logged-in User | `AtmSearchController` | `customer/atm-details.jsp` (denominations, freshness badge, timestamp) |
| `GET` | `/issues/report` | `ROLE_CUSTOMER` | `IssueController` | `issues/report-issue.jsp` (pre-selects `?atmId=...` if provided) |
| `POST` | `/issues/report` | `ROLE_CUSTOMER` | `IssueController` | Creates `OPEN` issue + unique reference → redirects to `/issues/my` |
| `GET` | `/issues/my` | `ROLE_CUSTOMER` | `IssueController` | `issues/my-issues.jsp` (only logged-in customer's complaints) |
| `GET` | `/issues/{id}` | `ROLE_CUSTOMER` | `IssueController` | `issues/my-issues.jsp` (owner check enforced) |

### 3. Operations Admin Routes (`ROLE_OPS_ADMIN` or `ROLE_SYS_ADMIN`)
| Method | URL | Controller | Target View / Redirect |
|---|---|---|---|
| `GET` | `/admin/dashboard` | `DashboardController` | `admin/admin-dashboard.jsp` (ATM, stale cash, issue, and user metrics) |
| `GET` | `/admin/atms` | `AdminAtmController` | `atm/admin-atm-list.jsp` |
| `GET` / `POST` | `/admin/atms/new` | `AdminAtmController` | `atm/atm-add-edit.jsp` → creates ATM + maps services → `/admin/atms` |
| `GET` / `POST` | `/admin/atms/edit/{id}` | `AdminAtmController` | `atm/atm-add-edit.jsp` → updates ATM + service mapping → `/admin/atms` |
| `POST` | `/admin/atms/toggle/{id}` | `AdminAtmController` | Soft-activates/deactivates ATM (preserves history) → `/admin/atms` |
| `POST` | `/admin/atms/{id}/status` | `AdminAtmController` | Updates `ACTIVE` / `OUT_OF_SERVICE` / `TEMPORARILY_CLOSED` → `/admin/atms` |
| `GET` / `POST` | `/admin/cash/update/{atmId}` | `CashController` | `cash/cash-update-form.jsp` → saves immutable `CashUpdate` → `/admin/cash/history/{atmId}` |
| `GET` | `/admin/cash/history/{atmId}` | `CashController` | `cash/cash-update-history.jsp` |
| `GET` | `/admin/issues` | `IssueController` | `issues/issue-management.jsp` (filterable issue queue) |
| `POST` | `/admin/issues/{id}/status` | `IssueController` | Updates status + resolution notes + `issue_history` → `/admin/issues?selectedId={id}` |
| `GET` | `/admin/reports/atms` | `ReportController` | `reports/atm-report.jsp` (ATMs by city, area, status, stale cash) |
| `GET` | `/admin/reports/cash` | `ReportController` | `reports/cash-report.jsp` (cash estimates by ATM & denomination) |
| `GET` | `/admin/reports/issues` | `ReportController` | `reports/issue-report.jsp` (complaints by type/status & admin activity) |

### 4. System Admin Routes (`ROLE_SYS_ADMIN` Only)
| Method | URL | Controller | Target View / Redirect |
|---|---|---|---|
| `GET` | `/sysadmin/users` | `SystemAdminController` | `admin/user-management.jsp` |
| `POST` | `/sysadmin/users/{id}/role` | `SystemAdminController` | Updates user role + logs audit → `/sysadmin/users` |
| `POST` | `/sysadmin/users/{id}/toggle` | `SystemAdminController` | Activates/deactivates user + logs audit → `/sysadmin/users` |
| `GET` | `/sysadmin/audit-logs` | `SystemAdminController` | `admin/audit-log.jsp` (searchable/paginated audit history) |

### 5. REST API Routes (`/api/**`, Stateless JWT for Postman)
| Method | URL | Auth / Role | Controller |
|---|---|---|---|
| `POST` | `/api/auth/login` | Public | `AuthRestController` (returns `token`, `role`, `email`) |
| `POST` | `/api/auth/register` | Public | `AuthRestController` (creates `ROLE_CUSTOMER`) |
| `GET` | `/api/atms` & `/api/atms/{id}` | Valid JWT (any role) | `AtmController` |
| `POST` | `/api/atms` | Valid JWT (`OPS_ADMIN` / `SYS_ADMIN`) | `AtmController` |
| `PUT` | `/api/atms/{id}` | Valid JWT (`OPS_ADMIN` / `SYS_ADMIN`) | `AtmController` |
| `DELETE` | `/api/atms/{id}` | Valid JWT (`OPS_ADMIN` / `SYS_ADMIN`) | `AtmController` (soft-deactivates ATM) |

---

## 2. Complete File Reference (All Layers)

### Entry Point & Configuration
- `src/main/java/com/smartatm/SmartAtmApplication.java` — Main Spring Boot WAR entry point.
- `src/main/resources/application.properties` — Port `8081`, JSP prefix/suffix, MySQL datasource placeholders, JPA config, `smartatm.cash.freshness-hours=24`, and JWT secret/expiration settings.
- `pom.xml` — Maven dependencies (Spring Web, Tomcat/Jasper, JSTL, JPA, Security + Taglibs, JWT `jjwt`, Validation, MySQL Driver, JUnit/Mockito/Security Test).

### Enums (`com.smartatm.enums`)
- `Role.java` — `ROLE_CUSTOMER`, `ROLE_OPS_ADMIN`, `ROLE_SYS_ADMIN`.
- `OperationalStatus.java` — `ACTIVE`, `OUT_OF_SERVICE`, `TEMPORARILY_CLOSED`.
- `FreshnessStatus.java` — `RECENTLY_UPDATED`, `OUTDATED`, `NOT_AVAILABLE`.
- `IssueType.java` — `ATM_OUT_OF_SERVICE`, `CASH_UNAVAILABLE`, `CASH_NOT_DISPENSED`, `OTHER`.
- `IssueStatus.java` — `OPEN`, `IN_PROGRESS`, `RESOLVED`.

### Entities (`com.smartatm.entity` — 10 MySQL Tables)
- `User.java` (`users`)
- `Atm.java` (`atms` + `@ManyToMany` `atm_service_mapping`)
- `AtmServiceType.java` (`atm_services`)
- `CashDenomination.java` (`cash_denominations`)
- `CashUpdate.java` (`cash_updates`)
- `CashUpdateDetail.java` (`cash_update_details`)
- `IssueReport.java` (`issue_reports`)
- `IssueHistory.java` (`issue_history`)
- `AuditLog.java` (`audit_logs`)

### Repositories (`com.smartatm.repository`)
- `UserRepository.java`, `AtmRepository.java`, `AtmServiceTypeRepository.java`, `CashDenominationRepository.java`, `CashUpdateRepository.java`, `IssueReportRepository.java`, `IssueHistoryRepository.java`, `AuditLogRepository.java`.

### DTOs (`com.smartatm.dto`) & Exceptions (`com.smartatm.exception`)
- **DTOs:** `RegisterDto`, `ApiLoginRequest`, `AtmFormDto`, `AtmSearchCriteriaDto`, `AtmSearchResultDto`, `AtmDetailsDto`, `CashUpdateFormDto`, `IssueReportDto`, `IssueStatusUpdateDto`, `IssueViewDto`, `AuditFilterCriteriaDto`, `AuditLogViewDto`, `AtmReportSummaryDto`, `CashReportSummaryDto`, `IssueReportSummaryDto`, `DashboardSummaryDto`, `UserRoleUpdateDto`, `UserSummaryDto`.
- **Exceptions:** `DuplicateEmailException`, `DuplicateAtmCodeException`, `AtmNotFoundException`, `IssueNotFoundException`, `UnauthorizedIssueAccessException`.

### Security (`com.smartatm.security`)
- `SecurityConfig.java` — Dual filter chains (Stateless JWT `/api/**` + Session FormLogin for JSP, requiring login on `/`).
- `JwtUtil.java` — HS256 JWT token generation & validation.
- `JwtAuthenticationFilter.java` — Extracts and validates `Bearer` tokens per request.
- `CustomUserDetails.java` & `CustomUserDetailsService.java` — Bridges `User` entity to Spring Security.

### Services (`com.smartatm.service`)
- `AuthService.java`, `AtmService.java`, `AtmServiceTypeService.java`, `AtmSearchService.java`, `CashAvailabilityService.java`, `CashFreshnessService.java`, `IssueService.java`, `AuditService.java`, `ReportService.java`, `DashboardService.java`, `UserManagementService.java`.

### Controllers (`com.smartatm.controller`)
- **Web (JSP):** `AuthController`, `HomeController`, `AtmSearchController`, `AdminAtmController`, `CashController`, `IssueController`, `DashboardController`, `ReportController`, `SystemAdminController`.
- **REST (JSON + JWT):** `AuthRestController` (`/api/auth/login`, `/api/auth/register`), `AtmController` (`/api/atms`).

### Frontend (`src/main/resources/static/css/` & `src/main/webapp/WEB-INF/views/`)
- **CSS:** `style.css`, `auth.css`, `atm.css`, `atm-search.css`, `audit.css`, `issues-reports.css`.
- **Common JSPs:** `common/{header,navbar,sidebar,footer,alerts,freshness-badge}.jsp`.
- **Feature JSPs:** `auth/{login,register,access-denied}.jsp`, `customer/{atm-search,atm-search-results,atm-details}.jsp`, `atm/{admin-atm-list,atm-add-edit}.jsp`, `cash/{cash-update-form,cash-update-history}.jsp`, `issues/{report-issue,my-issues,issue-management}.jsp`, `reports/{atm-report,cash-report,issue-report}.jsp`, `admin/{admin-dashboard,user-management,audit-log}.jsp`.

### Automated Tests (`src/test/java/com/smartatm/`) — 19 Test Classes
- **Services:** `AuthServiceTest`, `AtmServiceTest`, `AtmServiceTypeServiceTest`, `AtmSearchServiceTest`, `CashAvailabilityServiceTest`, `CashFreshnessServiceTest`, `IssueServiceTest`, `AuditServiceTest`, `ReportServiceTest`, `DashboardServiceTest`, `UserManagementServiceTest`.
- **Controllers & Security:** `AuthSecurityTest`, `JwtSecurityTest`, `AtmSearchControllerTest`, `AdminAtmControllerTest`, `CashControllerTest`, `IssueControllerTest`, `DashboardControllerTest`, `ReportControllerTest`, `SystemAdminControllerTest`.

---

## 3. Steps to Run & Test the Complete Project

### Step 1: Database & Sample Data Setup
1. Open MySQL Workbench / CLI and run `sql/01_create_database.sql` (creates `smart_atm_db`).
2. Ensure `src/main/resources/application-local.properties` (gitignored) has:
   ```properties
   DB_USERNAME=root
   DB_PASSWORD=your_mysql_password
   ```
3. Run `sql/02_module3_sample_data.sql` against `smart_atm_db` to seed services, denominations (₹100, ₹200, ₹500), sample ATMs, and sample cash updates.

### Step 2: Import, Refresh & Run Automated Tests in Spring Tool Suite (STS)
1. **Import (if not already imported):**
   - Open **Spring Tool Suite (STS)** → **File** → **Import...** → **Maven** → **Existing Maven Projects** → **Next**.
   - Browse to **`C:\Users\thova\OneDrive\Desktop\CashRadar`**, ensure `pom.xml` is checked, and click **Finish**.
2. **Refresh Dependencies (Important after `pom.xml` changes):**
   - Right-click the `CashRadar` project in **Package Explorer** → **Maven** → **Update Project...** → check **Force Update of Snapshots/Releases** (optional) → click **OK**.
3. **Run All Automated Tests (No MySQL Required):**
   - Right-click **`src/test/java`** → **Run As** → **JUnit Test**.
   - Confirm the **JUnit** tab shows a green bar with **0 errors, 0 failures** across all 19 test classes (ignore the harmless Java 21 Mockito `byte-buddy-agent` console warning).

### Step 3: Start the Application in STS
1. Stop any previously running `WJP` or `CashRadar` server in the **Console** tab (red square button) so port `8081` is free.
2. Right-click **`src/main/java/com/smartatm/SmartAtmApplication.java`** → **Run As** → **Spring Boot App**.
3. Wait until the **Console** tab prints:
   - `HikariPool-1 - Start completed.`
   - `Tomcat started on port 8081 (http)`
   - `Started SmartAtmApplication in ... seconds`

### Step 4: End-to-End Browser Testing (`http://localhost:8081`)
1. **Login Gate Check:** Open `http://localhost:8081/` while logged out → must redirect to `http://localhost:8081/login`.
2. **Customer Registration & Login:** Open `/register`, create a customer, then sign in at `/login`.
3. **ATM Search & Details (Modules 3 & 6):** Search by PIN `411038`, city `Pune`, or service `Cash Deposit`; open `/atms/{id}` to verify estimated cash, freshness badge, and timestamp.
4. **Customer Issue Reporting (Module 7):** Click **Report an Issue for This ATM**, submit a complaint, note the unique reference number, and view it at `/issues/my`.
5. **Role Guard Check:** While signed in as a customer, visit `/admin/dashboard` → must show **403 Access Denied**.
6. **Operations Admin Flow:** Sign out, promote a test user to `ROLE_OPS_ADMIN` in MySQL (`UPDATE users SET role = 'ROLE_OPS_ADMIN' WHERE email = '...';`), sign back in, and test:
   - `/admin/dashboard` (summary cards)
   - `/admin/atms` (add/edit ATM, assign Supported Services, toggle active)
   - `/admin/cash/update/{id}` & `/admin/cash/history/{id}` (enter note counts, verify total & immutable history)
   - `/admin/issues` (update issue status to `IN_PROGRESS` / `RESOLVED` with resolution notes)
   - `/admin/reports/atms`, `/admin/reports/cash`, `/admin/reports/issues`
7. **System Admin Flow:** Promote a test user to `ROLE_SYS_ADMIN` in MySQL, sign in, and test `/sysadmin/users` (role management) and `/sysadmin/audit-logs`.

### Step 5: Postman REST API + JWT Testing
1. **Get JWT Token (`POST http://localhost:8081/api/auth/login`):**
   - Body (`raw` JSON):
     ```json
     {
       "email": "your_ops_admin@example.com",
       "password": "your_password"
     }
     ```
   - Copy the `token` from the JSON response.
2. **Verify Unauthenticated Block (`GET http://localhost:8081/api/atms` without token):**
   - Expect `401` / `403`.
3. **List ATMs (`GET http://localhost:8081/api/atms`):**
   - Header: `Authorization: Bearer <token>` → Expect `200 OK` JSON array.
4. **Create / Update / Deactivate ATM (`POST /api/atms`, `PUT /api/atms/{id}`, `DELETE /api/atms/{id}`):**
   - With `ROLE_CUSTOMER` token → Expect `403 Forbidden`.
   - With `ROLE_OPS_ADMIN` token → Expect `200 OK`.

