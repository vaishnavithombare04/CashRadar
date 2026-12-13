# Smart ATM Cash Availability & Locator System — Module Requirements & Checklist

This document breaks down the exact requirements, database tables, backend components, JSP views, validations, security rules, and test cases for all **10 modules** as individual checklists.

---

## Module 1: Authentication & Authorization

### Needs & Specifications
- **Roles:** `ROLE_CUSTOMER`, `ROLE_OPS_ADMIN`, `ROLE_SYS_ADMIN` (plus unauthenticated Public Visitor).
- **Security Rules:**
  - Never store plain-text passwords; use `BCryptPasswordEncoder`.
  - Enable CSRF protection on all state-changing forms (`<sec:csrfInput/>`).
  - Enforce email uniqueness during customer registration.
  - Restrict `/admin/**` and `/sysadmin/**` routes strictly by role; return custom `access-denied.jsp` on `403`.
  - Prevent customers from self-assigning administrative roles.
- **Database Table:** `users`
- **Backend Classes:** `User`, `Role`, `UserRepository`, `CustomUserDetails`, `CustomUserDetailsService`, `SecurityConfig`, `AuthService`, `AuthController`, `RegisterDto`
- **JSP Views:** `auth/login.jsp`, `auth/register.jsp`, `auth/access-denied.jsp`

### Checklist
- [ ] `Role` enum (`ROLE_CUSTOMER`, `ROLE_OPS_ADMIN`, `ROLE_SYS_ADMIN`)
- [ ] `User` entity (`user_id`, `full_name`, `email` unique, `password_hash`, `role`, `active`, `created_at`)
- [ ] `UserRepository` (`findByEmail`, `existsByEmail`)
- [ ] `CustomUserDetails` & `CustomUserDetailsService`
- [ ] `SecurityConfig` (`BCryptPasswordEncoder`, role-based URL rules, form login, logout, CSRF, 403 access-denied handler)
- [ ] `AuthService` (customer registration with email uniqueness check & BCrypt encoding)
- [ ] `AuthController` (`/login`, `/register`, `/access-denied`)
- [ ] `login.jsp`, `register.jsp`, `access-denied.jsp` with validation messages and CSRF tokens
- [ ] Tests: valid registration, duplicate email rejection, valid login, invalid login, BCrypt verification, unauthorized URL access blocked

---

## Module 2: ATM Master Management

### Needs & Specifications
- **ATM Fields:** `atm_id`, `atm_code` (unique), `branch_name`, `address_line`, `area`, `city`, `state`, `pin_code`, `contact_details`, `operational_status` (`ACTIVE`, `OUT_OF_SERVICE`, `TEMPORARILY_CLOSED`), `active` flag, `created_at`.
- **Business Rules:**
  - Validate duplicate `atm_code` on create and edit.
  - Deactivating an ATM must preserve all historical cash updates, issue reports, and audit logs (never hard-delete).
  - Record operational status changes in history/audit logs.
- **Database Table:** `atms`
- **Backend Classes:** `Atm`, `OperationalStatus`, `AtmRepository`, `AtmService`, `AdminAtmController`, `AtmFormDto`
- **JSP Views:** `atm/admin-atm-list.jsp`, `atm/atm-add-edit.jsp`

### Checklist
- [ ] `OperationalStatus` enum (`ACTIVE`, `OUT_OF_SERVICE`, `TEMPORARILY_CLOSED`)
- [ ] `Atm` entity with unique `atm_code` and search indexes (`city`, `area`, `pin_code`, `operational_status`)
- [ ] `AtmRepository` (`existsByAtmCode`, `existsByAtmCodeAndAtmIdNot`, `findByAtmCode`)
- [ ] `AtmFormDto` with server-side Bean Validation (`@NotBlank`, `@Pattern` for PIN code)
- [ ] `AtmService` (add, edit, activate/deactivate, update operational status, duplicate code validation, audit logging)
- [ ] `AdminAtmController` (`/admin/atms`, `/admin/atms/new`, `/admin/atms/edit/{id}`, `/admin/atms/toggle/{id}`)
- [ ] `admin-atm-list.jsp` & `atm-add-edit.jsp`
- [ ] Tests: add ATM, update ATM, duplicate `atm_code` rejected, deactivate ATM preserves history

---

## Module 3: ATM Search & Locator

### Needs & Specifications
- **Public & Customer Access:** Browse and search ATMs without requiring login.
- **Search & Filter Criteria:**
  - Search by `city`, `area`, and `pin_code`.
  - Filter by `operational_status` and `supportedServices`.
  - **Rule:** Normal customer search results must return **only active** ATM records (`active = true`, default `ACTIVE` status unless filtered).
  - Support pagination (`Pageable` / `Page<AtmSearchResultDto>`).
  - Display ATM address, operational status, latest cash estimate, last-updated timestamp, freshness label, and a clear no-results message when empty.
- **Backend Classes:** `AtmSearchService`, `AtmSearchController`, `AtmSearchCriteriaDto`, `AtmSearchResultDto`, `AtmDetailsDto`
- **JSP Views:** `customer/atm-search.jsp`, `customer/atm-search-results.jsp`, `customer/atm-details.jsp`

### Checklist
- [ ] Dynamic search query in `AtmRepository` (city, area, PIN code, status, service filter, active-only, `Pageable`)
- [ ] `AtmSearchService` (combines ATM details + latest cash estimate + freshness status)
- [ ] `AtmSearchController` (`/`, `/atms/search`, `/atms/{id}`)
- [ ] `atm-search.jsp`, `atm-search-results.jsp` (with pagination & no-results message), `atm-details.jsp`
- [ ] Tests: search by valid PIN, search by unknown area (empty result), filter by service, inactive ATMs excluded from customer search, pagination

---

## Module 4: ATM Service Management

### Needs & Specifications
- **Master List of Services:** e.g., Cash Withdrawal, Balance Enquiry, Cash Deposit, Mini Statement, PIN Change.
- **Relationship:** Many-to-Many between `atms` and `atm_services` via `atm_service_mapping` (`atm_id`, `service_id`).
- **Admin Capability:** Assign/unassign multiple supported services when creating or editing an ATM.
- **Database Tables:** `atm_services`, `atm_service_mapping`
- **Backend Classes:** `AtmServiceType`, `AtmServiceTypeRepository`, `AtmServiceTypeService`

### Checklist
- [ ] `AtmServiceType` entity (`service_id`, `service_name` unique)
- [ ] `@ManyToMany` mapping on `Atm` using `@JoinTable(name = "atm_service_mapping", ...)`
- [ ] `AtmServiceTypeRepository` & `AtmServiceTypeService`
- [ ] Seed default services (`Cash Withdrawal`, `Balance Enquiry`, `Cash Deposit`)
- [ ] Multi-select / checkbox binding in `atm-add-edit.jsp` and `AtmFormDto`
- [ ] Tests: map multiple services to an ATM, filter ATMs by mapped service

---

## Module 5: Cash Availability Management

### Needs & Specifications
- **Configurable Denominations:** Initial seeded denominations: ₹100, ₹200, ₹500 (`cash_denominations` with `is_active` flag).
- **Admin Workflow:** Select ATM → enter note count for each active denomination → add optional remarks → submit.
- **Validations & Calculations:**
  - Note counts must be non-negative whole numbers (`>= 0`); reject negative or invalid values.
  - `estimated_amount = denomination_value * note_count`
  - `total_estimated_cash = SUM(estimated_amount)`
- **Immutability:** Never overwrite previous cash updates; always insert a new `cash_updates` record and `cash_update_details` rows inside a `@Transactional` method.
- **Database Tables:** `cash_denominations`, `cash_updates`, `cash_update_details`
- **Backend Classes:** `CashDenomination`, `CashUpdate`, `CashUpdateDetail`, repositories, `CashAvailabilityService`, `CashController`, `CashUpdateFormDto`
- **JSP Views:** `cash/cash-update-form.jsp`, `cash/cash-update-history.jsp`

### Checklist
- [ ] `CashDenomination`, `CashUpdate`, `CashUpdateDetail` entities + repositories
- [ ] Seed initial denominations (₹100, ₹200, ₹500)
- [ ] `CashUpdateFormDto` with `@Min(0)` validation on note counts
- [ ] `@Transactional` `CashAvailabilityService.recordCashUpdate(...)` calculating denomination & total amounts server-side
- [ ] `CashController` (`/admin/cash/update/{atmId}`, `/admin/cash/history/{atmId}`)
- [ ] `cash-update-form.jsp` & `cash-update-history.jsp` (clearly labeled as **Estimated Cash**)
- [ ] Tests: valid counts, zero counts, negative counts rejected, exact total calculation, previous history preserved

---

## Module 6: Cash Freshness Indicator

### Needs & Specifications
- **Configurable Limit:** `smartatm.cash.freshness-hours=24` in `application.properties`.
- **Freshness States (`FreshnessStatus` enum):**
  - `RECENTLY_UPDATED` — latest `update_time` is within the configured limit.
  - `OUTDATED` ("Update May Be Old") — latest `update_time` is older than the configured limit.
  - `NOT_AVAILABLE` ("Not Available / No Update Recorded") — ATM has zero `cash_updates` rows.
- **Rule:** Never display a missing cash record as `₹0`. Always display the `update_time` timestamp alongside the estimate.

### Checklist
- [ ] `FreshnessStatus` enum (`RECENTLY_UPDATED`, `OUTDATED`, `NOT_AVAILABLE`)
- [ ] `CashFreshnessService` (or method in `CashAvailabilityService`) reading `@Value("${smartatm.cash.freshness-hours:24}")`
- [ ] Badge styling in JSP views (green for Recently Updated, orange for Update May Be Old, grey/red for Not Available)
- [ ] Tests: missing cash update → `NOT_AVAILABLE`, fresh update → `RECENTLY_UPDATED`, older than limit → `OUTDATED`

---

## Module 7: ATM Issue Reporting

### Needs & Specifications
- **Issue Types (`IssueType` enum):** `ATM_OUT_OF_SERVICE`, `CASH_UNAVAILABLE`, `CASH_NOT_DISPENSED`, `OTHER`.
- **Issue Statuses (`IssueStatus` enum):** `OPEN`, `IN_PROGRESS`, `RESOLVED`.
- **Customer Workflow (Authenticated `ROLE_CUSTOMER`):**
  - Select ATM, choose issue type, enter description, submit.
  - Generate and display unique complaint reference (e.g., `ISS-20261212-0001`).
  - View **only** personal complaints and track their status.
- **Operations Admin Workflow (`ROLE_OPS_ADMIN`):**
  - View issue queue, inspect complaint details, update status (`OPEN` → `IN_PROGRESS` → `RESOLVED`), add resolution notes, record `resolved_at`.
- **Security Rule:** Customers must be blocked from viewing another customer's complaints.
- **Database Tables:** `issue_reports`, `issue_history`
- **Backend Classes:** `IssueReport`, `IssueHistory`, `IssueType`, `IssueStatus`, repositories, `IssueService`, `IssueController`, `IssueReportDto`, `IssueStatusUpdateDto`
- **JSP Views:** `issues/report-issue.jsp`, `issues/my-issues.jsp`, `issues/issue-management.jsp`

### Checklist
- [ ] `IssueType` & `IssueStatus` enums
- [ ] `IssueReport` & `IssueHistory` entities + repositories
- [ ] `IssueService` (unique reference generator, owner-filtered queries, ownership check on detail access, `@Transactional` status update + `IssueHistory` insert)
- [ ] `IssueController` (`/issues/report`, `/issues/my`, `/admin/issues`, `/admin/issues/{id}/status`)
- [ ] `report-issue.jsp`, `my-issues.jsp`, `issue-management.jsp`
- [ ] Tests: submit complaint + unique reference, invalid ATM rejected, unauthorized access to another user's issue blocked, status update + resolution notes + history saved

---

## Module 8: History Management & Audit Logging

### Needs & Specifications
- **Tracked Histories:**
  1. Cash update history (`cash_updates` + `cash_update_details`)
  2. ATM operational status history (captured in `audit_logs` with previous & new status)
  3. Complaint status history (`issue_history`)
  4. Administrative audit history (`audit_logs`: actor user, action, entity type, entity ID, details/previous/new values, timestamp)
- **Rule:** Historical records must never be deleted when an ATM is deactivated.
- **Database Table:** `audit_logs`
- **Backend Classes:** `AuditLog`, `AuditLogRepository`, `AuditService`, `SystemAdminController`
- **JSP Views:** `admin/audit-log.jsp`, `cash/cash-update-history.jsp`

### Checklist
- [ ] `AuditLog` entity (`audit_id`, `actor_user_id`, `action`, `entity_type`, `entity_id`, `details`, `created_at`)
- [ ] `AuditLogRepository` & `AuditService` (`logAction(...)`, paginated retrieval, filtering)
- [ ] Integrate `AuditService` into ATM CRUD/status changes, cash updates, issue status changes, and user role changes
- [ ] `audit-log.jsp` accessible to `ROLE_SYS_ADMIN`
- [ ] Tests: audit log created on admin actions, history preserved after ATM deactivation

---

## Module 9: Reports

### Needs & Specifications
Generate **9 required reports** using MySQL queries and service-layer calculations:
1. ATMs by city
2. ATMs by area
3. ATMs by operational status
4. ATMs with outdated / missing cash information
5. Cash estimates by ATM
6. Cash estimates by denomination
7. Complaints by type
8. Complaints by status
9. Administrative activities (audit summary)
- **Backend Classes:** `ReportService`, `ReportController`, report summary DTOs
- **JSP Views:** `reports/atm-report.jsp`, `reports/cash-report.jsp`, `reports/issue-report.jsp`

### Checklist
- [ ] Repository aggregation queries (`GROUP BY` city, area, status, denomination, issue type, issue status)
- [ ] `ReportService` methods for all 9 reports
- [ ] `ReportController` (`/admin/reports/atms`, `/admin/reports/cash`, `/admin/reports/issues`)
- [ ] `atm-report.jsp`, `cash-report.jsp`, `issue-report.jsp`
- [ ] Tests: accurate ATM counts, operational status counts, stale update counts, and complaint summaries

---

## Module 10: Dashboards & User Management

### Needs & Specifications
- **Customer Dashboard / Home:** ATM search, recently updated active ATMs, quick link to ATM details and personal complaints.
- **Operations Admin Dashboard:** Total ATMs, Active ATMs, Out-of-service ATMs, Temporarily closed ATMs, Stale cash updates count, Open complaints count, Recent cash updates.
- **System Admin Dashboard & User Management:** Total users, customer accounts count, admin accounts count, recent audit activities, manage users & assign roles (`ROLE_CUSTOMER`, `ROLE_OPS_ADMIN`, `ROLE_SYS_ADMIN`).
- **Backend Classes:** `DashboardController`, `SystemAdminController`, `DashboardSummaryDto`
- **JSP Views:** `admin/admin-dashboard.jsp`, `admin/user-management.jsp`, shared `common/` fragments (`header.jsp`, `navbar.jsp`, `sidebar.jsp`, `footer.jsp`, `alerts.jsp`)

### Checklist
- [ ] Shared responsive banking UI layout (`common/header.jsp`, `navbar.jsp`, `sidebar.jsp`, `footer.jsp`, `alerts.jsp`, `static/css/style.css`)
- [ ] `DashboardController` (`/admin/dashboard`) computing Operations & System Admin metrics
- [ ] `SystemAdminController` (`/sysadmin/users`, `/sysadmin/users/{id}/role`, `/sysadmin/audit-logs`)
- [ ] `admin-dashboard.jsp` & `user-management.jsp`
- [ ] Tests: role-based access to dashboards, system admin user/role management, public/customer blocked from admin dashboards

