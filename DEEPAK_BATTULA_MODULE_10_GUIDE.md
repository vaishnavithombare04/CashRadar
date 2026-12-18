# CashRadar – Module 10 Implementation & Testing Guide

**Module:** 10 – Dashboards & User Management  
**Project:** Smart ATM Cash Availability & Locator System (CashRadar)  
**Technology:** Java 21, Spring Boot 3.3.5, Spring MVC, Spring Security, Spring Data JPA, Hibernate, MySQL 8, JSP, JSTL  
**Application port:** `8081`  
**Prepared for:** Deepak Battula

---

## 1. Module 10 overview

Module 10 provides role-specific dashboards and system-administrator user management. It brings together data produced by the earlier modules rather than maintaining separate dashboard data.

The module contains three user-facing areas:

1. **Customer home page** – the existing ATM search and locator experience remains in place. It includes recently updated active ATMs, ATM detail links and a personal-complaints link for customers.
2. **Operations Admin Dashboard** – shows ATM operational counts, stale cash-update information, open complaints and recent cash updates.
3. **System Admin Dashboard and User Management** – adds system-wide user and audit summaries, a user directory, role assignment and account activation/deactivation safeguards.

The implementation reuses existing ATM, cash, issue and audit functionality from Modules 1–9. It should not be treated as a separate application.

## 2. Requirements and expected behaviour

### 2.1 Customer home page

The existing `/` route continues to provide:

- ATM search and locator functionality.
- Recently updated active ATMs.
- Links to ATM details.
- A personal complaints link for `ROLE_CUSTOMER`.
- Admin dashboard navigation for `ROLE_OPS_ADMIN` and `ROLE_SYS_ADMIN`.

The customer home page was preserved; it was not replaced with a second dashboard controller.

### 2.2 Operations Admin Dashboard

**URL:** `GET /admin/dashboard`

The dashboard displays live values for:

| Metric | Meaning |
|---|---|
| Total ATMs | Total ATM records in the system, including inactive records where the service query counts them |
| Active ATMs | ATMs that are active and operational |
| Out-of-service ATMs | ATMs whose operational status is out of service |
| Temporarily closed ATMs | ATMs whose operational status is temporarily closed |
| Stale cash updates | Cash updates older than the configured freshness threshold, with missing updates also identified in the explanatory text |
| Open complaints | Complaints in open/in-progress states, based on the existing `IssueStatus` values |
| Recent cash updates | Latest cash snapshots with ATM, branch, amount, timestamp, freshness and updater information |

The freshness threshold is configured by:

```properties
smartatm.cash.freshness-hours=24
```

Recent cash update rows display the ATM ID/code, branch, estimated cash, last update time, freshness status and updated-by name. The dashboard uses the existing cash freshness service and Module 7 issue data.

### 2.3 System Admin Dashboard

The same dashboard route detects whether the authenticated user has `ROLE_SYS_ADMIN`. For a System Administrator it additionally displays:

- Total users.
- Customer accounts count.
- Admin accounts count (Operations Admin plus System Admin).
- Recent audit activities.

The values are calculated from existing user and audit data.

### 2.4 User and role management

**User directory:** `GET /sysadmin/users`  
**Update role:** `POST /sysadmin/users/{id}/role`  
**Toggle account status:** `POST /sysadmin/users/{id}/toggle`

The user directory displays:

- User ID.
- Full name.
- Email.
- Current role.
- Account status.
- Account creation date.
- Role assignment control.

Supported roles:

- `ROLE_CUSTOMER`
- `ROLE_OPS_ADMIN`
- `ROLE_SYS_ADMIN`

Security safeguards:

- Only `ROLE_SYS_ADMIN` may access `/sysadmin/**`.
- An administrator cannot demote their own account.
- An administrator cannot deactivate their own account.
- The last active System Administrator cannot be demoted.
- The last active System Administrator cannot be deactivated.
- Role changes are recorded using the existing audit service with action `ACTION_UPDATE_USER_ROLE` and entity type `ENTITY_USER`.
- Account activation/deactivation is also audited by the service.
- CSRF protection remains enabled; POST forms include CSRF tokens.

## 3. Files created and why

### 3.1 DTOs

| File | Why it was created |
|---|---|
| `src/main/java/com/smartatm/dto/DashboardSummaryDto.java` | Carries the dashboard metrics, recent cash-update rows and System Admin summary data from the service to the JSP view. |
| `src/main/java/com/smartatm/dto/UserSummaryDto.java` | Provides a view-friendly representation of a user without exposing the user's password hash or other authentication internals. |
| `src/main/java/com/smartatm/dto/UserRoleUpdateDto.java` | Receives and validates the selected role from the role-update form. |

### 3.2 Services

| File | Why it was created |
|---|---|
| `src/main/java/com/smartatm/service/DashboardService.java` | Aggregates ATM counts, cash freshness, complaint counts, user counts and recent audit activity for the dashboards. |
| `src/main/java/com/smartatm/service/UserManagementService.java` | Contains user-list mapping, role changes, account-status changes, self-protection rules, last-admin safeguards and audit logging. Keeps business rules out of the controller. |

### 3.3 Controllers

| File | Why it was created or modified |
|---|---|
| `src/main/java/com/smartatm/controller/DashboardController.java` | New MVC controller for `GET /admin/dashboard`. Determines whether the current user is a System Admin and supplies the summary DTO to the dashboard JSP. |
| `src/main/java/com/smartatm/controller/SystemAdminController.java` | Existing controller was extended; it was not duplicated. It retains `/sysadmin/audit-logs` and adds user listing, role update and account-status toggle endpoints. |

### 3.4 Repositories

| File | Why it was modified |
|---|---|
| `src/main/java/com/smartatm/repository/UserRepository.java` | Adds user counts by role, counts for active users by role, and newest-first user listing for the System Admin dashboard and directory. |
| `src/main/java/com/smartatm/repository/CashUpdateRepository.java` | Adds a recent-cash-updates query that fetches the related ATM and updater for the dashboard. Existing cash history, denomination and freshness-related repository methods must remain intact. |

### 3.5 JSP pages and shared fragments

| File | Why it was created |
|---|---|
| `src/main/webapp/WEB-INF/views/admin/admin-dashboard.jsp` | Renders the Operations Admin dashboard and additional System Admin metrics when applicable. |
| `src/main/webapp/WEB-INF/views/admin/user-management.jsp` | Renders the user directory, role assignment forms, account status and safeguards/messages. |
| `src/main/webapp/WEB-INF/views/common/header.jsp` | Shared page header and common document setup. |
| `src/main/webapp/WEB-INF/views/common/navbar.jsp` | Shared top navigation. |
| `src/main/webapp/WEB-INF/views/common/sidebar.jsp` | Shared role-aware side navigation. |
| `src/main/webapp/WEB-INF/views/common/footer.jsp` | Shared page footer and closing layout elements. |
| `src/main/webapp/WEB-INF/views/common/alerts.jsp` | Shared success and error message rendering. |
| `src/main/resources/static/css/style.css` | Styling for the dashboard, tables, navigation, cards and responsive layout. |

### 3.6 Tests

| File | Why it was created or modified |
|---|---|
| `src/test/java/com/smartatm/service/DashboardServiceTest.java` | Tests dashboard metric aggregation for Operations Admin and System Admin cases. |
| `src/test/java/com/smartatm/service/UserManagementServiceTest.java` | Tests user mapping, role changes, audit calls, invalid roles, self-demotion and last-active-admin safeguards. |
| `src/test/java/com/smartatm/controller/DashboardControllerTest.java` | Tests dashboard route access and the role-specific model behaviour. |
| `src/test/java/com/smartatm/controller/SystemAdminControllerTest.java` | Existing audit controller tests were extended for user management, role validation, CSRF and access control. |

## 4. Existing files and modules reused

Module 10 relies on existing classes. These were not newly created for Module 10:

- `AtmRepository` and existing ATM entity/status definitions for ATM metrics.
- `CashUpdateRepository`, cash entities and `CashFreshnessService` for cash freshness and recent cash data.
- `IssueReportRepository` and `IssueStatus` from Module 7 for complaint counts.
- `AuditService`, `AuditLogRepository` and audit entities from Module 8 for recent activity and audit records.
- `User`, `Role`, `UserRepository` and Spring Security configuration for user and role management.
- Existing customer search controller and customer ATM search JSP for the customer home page.

The existing `SecurityConfig` is expected to protect `/admin/**` for Operations Admin and System Admin roles, and `/sysadmin/**` for System Admin only. Verify the current project configuration if routes or role names have subsequently changed.

## 5. How to run the application

### 5.1 Prerequisites

- Java 21 installed and selected by Eclipse.
- MySQL 8 running.
- The `smart_atm_db` database available.
- Local database credentials configured in the ignored `application-local.properties` file or in environment variables.
- Project imported/refreshed in Eclipse.

Do not commit `application-local.properties` or share its database password.

### 5.2 Check configuration

The committed `src/main/resources/application.properties` should include the application port, database URL, JPA settings and freshness threshold. The project uses port `8081` and a 24-hour cash freshness threshold.

The project imports an optional local configuration file. Confirm the local file has the correct database username/password without printing or sharing the password.

### 5.3 Start in Eclipse

1. Stop any older CashRadar process running on port `8081`.
2. In Eclipse, right-click the project and select **Refresh**.
3. Select **Project → Clean**, choose CashRadar and rebuild.
4. Open `SmartAtmApplication.java`.
5. Select **Run As → Java Application** (or the available Spring Boot run option).
6. Check the Console for a successful startup and Tomcat listening on port `8081`.
7. If startup fails, inspect the first relevant exception in the Console; do not assume a later Whitelabel page explains the root cause.

### 5.4 Start using Maven Wrapper (if present)

From PowerShell in the project root, check whether `mvnw.cmd` exists:

```powershell
Test-Path .\mvnw.cmd
```

If it returns `True`, run:

```powershell
.\mvnw.cmd test
```

If the wrapper is absent, use Eclipse's Maven test/build actions or install/configure Maven before using `mvn test`.

## 6. Complete manual test plan

Use test accounts with the correct roles. Do not test the last-admin protections by disabling or demoting your only System Admin account. The application should reject those actions; verify the rejection message and confirm the account remains active with `ROLE_SYS_ADMIN`.

### Test 1 – Customer home page

**URL:** `http://localhost:8081/`

1. Log in as a Customer, or use the public home page if search is public.
2. Confirm the ATM search interface loads.
3. Search using a known ATM code, branch or area supported by the search form.
4. Confirm matching ATM results and ATM detail links appear.
5. Confirm recently updated active ATMs are displayed.
6. Confirm the customer sees the personal complaints link where the customer is authenticated.
7. Confirm customer navigation does not expose System Admin user management.

**Expected:** Customer search and locator behaviour from the earlier module remains available.

### Test 2 – Operations Admin dashboard

**URL:** `http://localhost:8081/admin/dashboard`

1. Log in as a user with `ROLE_OPS_ADMIN`.
2. Open the URL.
3. Confirm the page loads without 404, 403 or 500 errors.
4. Compare Total ATMs with the database's ATM records and the project's count semantics.
5. Compare Active, Out-of-Service and Temporarily Closed counts with the actual ATM records/statuses.
6. Confirm stale/missing cash information is consistent with the 24-hour threshold and existing cash updates.
7. Confirm Open Complaints agrees with the project's open/in-progress `IssueStatus` values.
8. Confirm recent cash updates show ATM code, branch, amount, timestamp, freshness and updater.
9. Confirm the dashboard navigation links lead to the expected ATM, issue and report pages.

**Expected:** Values come from the database/services, not hardcoded sample numbers. If the database has no matching records, a zero count can be correct.

### Test 3 – System Admin dashboard

**URL:** `http://localhost:8081/admin/dashboard`

1. Log in as `ROLE_SYS_ADMIN`.
2. Open the dashboard.
3. Confirm Operations metrics still appear.
4. Confirm Total Users, Customer Accounts and Admin Accounts are displayed.
5. Confirm recent audit activity is displayed.
6. Compare counts with the user records and roles in the database.

**Expected:** System Admin sees the additional governance/user/audit summary information.

### Test 4 – User directory

**URL:** `http://localhost:8081/sysadmin/users`

1. Log in as `ROLE_SYS_ADMIN`.
2. Open User Management.
3. Confirm the user table displays ID, name, email, role, status and created date.
4. Confirm role choices are `ROLE_CUSTOMER`, `ROLE_OPS_ADMIN` and `ROLE_SYS_ADMIN`.
5. Confirm the current administrator is identified appropriately in the UI.

**Expected:** User list is populated from the user repository. Password hashes must not be displayed.

### Test 5 – Self-demotion protection

1. While logged in as the only System Admin, locate your own row.
2. Select `ROLE_CUSTOMER` or `ROLE_OPS_ADMIN` for your own account.
3. Submit **Update Role**.

**Expected:** The operation is rejected with a clear error message. Your account remains `ROLE_SYS_ADMIN`. No successful role-change audit entry should be created for the rejected operation.

This test was manually attempted during the project walkthrough and the application rejected the self-demotion attempt.

### Test 6 – Last active System Admin protection

Only perform this test when the test database has exactly one active System Admin and you can verify the operation safely.

1. Keep the sole System Admin account active and signed in.
2. Attempt to demote that account through the role form, if not already tested.
3. If an account-toggle control is shown for the same account, attempt self-deactivation only if safe to verify; the service is also expected to reject self-deactivation.
4. Do not create a lockout situation as a test.

**Expected:** The service rejects demotion/deactivation of the last active System Admin. The database account remains active with `ROLE_SYS_ADMIN`.

For a stronger separate test, use a disposable test database with two active System Admin users: demoting/deactivating one should be allowed while the other remains active; attempting the same operation against the final active System Admin should be rejected.

### Test 7 – Role assignment to another user

Use a second, disposable test user. Do not change the only administrator account.

1. As System Admin, choose a different user's row.
2. Change that user's role to another valid role.
3. Submit the form.
4. Confirm the success message.
5. Refresh the user list and confirm the role persisted.
6. Check the audit log for the role-change entry.

**Expected:** The new role is saved and an audit record is created with action `ACTION_UPDATE_USER_ROLE`, entity type `ENTITY_USER`, and old/new role details.

### Test 8 – Account activation/deactivation

Use a disposable non-admin test account.

1. Toggle the account status.
2. Confirm the status changes in the user list.
3. Toggle it again to restore its original status.
4. Check audit logs for the activation/deactivation event.

**Expected:** The status persists and the audit trail records the change. Do not deactivate the only active System Admin.

### Test 9 – Audit Logs

**URL:** `http://localhost:8081/sysadmin/audit-logs`

1. Open the page as System Admin.
2. Confirm existing ATM audit records appear.
3. After a successful role change on a second test user, confirm the role-change event appears.
4. Check the actor, timestamp, action, entity and details.
5. Try the entity type, action, actor and date filters.
6. Use Reset and confirm the unfiltered results return.

**Expected:** Existing Module 8 audit functionality remains intact and new user-management events are recorded.

### Test 10 – Access control and CSRF

Test with separate accounts or the project's security test suite:

| User | URL | Expected |
|---|---|---|
| Not logged in | `/admin/dashboard` | Redirect to login or configured authentication entry point |
| Customer | `/admin/dashboard` | Forbidden / access denied |
| Operations Admin | `/admin/dashboard` | Allowed |
| Operations Admin | `/sysadmin/users` | Forbidden / access denied |
| System Admin | `/admin/dashboard` | Allowed |
| System Admin | `/sysadmin/users` | Allowed |

For POST role/status forms:

1. Submit through the rendered form and confirm it includes a CSRF token.
2. In a controlled test, submit without a CSRF token.

**Expected:** A POST without a valid CSRF token is rejected (typically HTTP 403). Do not disable CSRF to make the test pass.

### Test 11 – Regression checks for Modules 1–9

After Module 10 tests, revisit the earlier module features to ensure the integration did not break them:

- Customer ATM search and ATM details.
- ATM creation, edit, activation/deactivation and operational status changes.
- ATM service management.
- Cash availability updates and cash-update history.
- Cash freshness states: Recently Updated, Outdated and Not Available.
- Customer issue reporting and personal issue history.
- Operations issue queue and status updates.
- ATM, cash and issue reports.
- Audit log filtering and existing ATM audit records.

Use existing project test data and avoid deleting records that teammates rely on.

## 7. Automated test results reported during implementation

Antigravity's implementation report stated the following results for its isolated Java 21/JUnit test run:

- 69 of 69 main Java files compiled.
- 19 of 19 test Java files compiled.
- 111 tests found, 111 succeeded, 0 failed, 0 skipped.
- `DashboardServiceTest`: 2 passed.
- `UserManagementServiceTest`: 8 passed.
- `DashboardControllerTest`: 4 passed.
- `SystemAdminControllerTest`: 11 passed, including existing audit-log tests and new access-control/CSRF/role-management tests.
- Existing Module 1–9 test suites were also reported as passing.

These are the results reported by Antigravity's test runner. They are not a substitute for running the project's Maven test suite locally. The implementation report explicitly noted that live MySQL persistence and JSP rendering in the embedded Tomcat application still required manual verification.

Manual checks subsequently confirmed that:

- `/sysadmin/users` rendered in the browser and displayed the registered account and role controls.
- `/admin/dashboard` rendered and displayed ATM, cash freshness and complaint summary cards plus recent cash updates.
- `/sysadmin/audit-logs` rendered and displayed existing ATM audit records and filters.
- A self-demotion attempt was rejected with an error.

The last-active-admin and account-toggle safeguards were reviewed in the service code; do not claim they were manually exercised against the live database unless you perform those tests separately.

## 8. Important URLs

Base URL: `http://localhost:8081`

| Feature | URL |
|---|---|
| Customer home / ATM locator | `/` |
| Operations / System Admin dashboard | `/admin/dashboard` |
| User and role management | `/sysadmin/users` |
| Audit logs | `/sysadmin/audit-logs` |
| ATM directory | `/admin/atms` |
| Reports – ATM | `/admin/reports/atms` |

Other Module 4–9 URLs should be checked against their controller mappings in the current project because they may vary with the integrated implementation.

## 9. Troubleshooting

### 404 Not Found

- Confirm the application running on port `8081` is the latest CashRadar project.
- Stop older instances, refresh and clean/rebuild in Eclipse, then restart.
- Confirm the controller has the expected class-level and method-level mappings.
- Check startup logs and ensure the controller was discovered.

### 403 Forbidden

- Confirm you are logged in with the correct role.
- Customer users should not access admin dashboards.
- Operations Admin users should not access `/sysadmin/**`.
- For POST requests, confirm the JSP form includes a CSRF token.

### Database connection failure

- Confirm MySQL is running and `smart_atm_db` exists.
- Confirm the local database username/password in the ignored local configuration file.
- Do not put real credentials in this guide or commit them.

### Dashboard values are zero

- Zero may be correct if the database has no matching records.
- Compare each card with the actual database rows and the relevant status enum values.
- Check that sample data has been loaded only if the project requires it.

### JSP page error

- Check the exact template path returned by the controller.
- Confirm the JSP exists under `src/main/webapp/WEB-INF/views/`.
- Inspect the first JSP parsing exception in the Console; a Whitelabel page is only the fallback error display.

## 10. Git handling for the Module 10 guide

The implementation was committed separately as:

```text
e31ff67 Complete Module 10 dashboards and user management
```

The integration merge was committed as:

```text
7acb155 Integrate dev branch modules 4, 5, 7 and 9
```

The guide is a separate documentation file. Review it and add it to Git only if you want it included in the team's repository. Do not stage unrelated folders or local files such as `CashRadar_LATEST/` by using `git add .` without reviewing the result.

---

**End of Module 10 Guide**
