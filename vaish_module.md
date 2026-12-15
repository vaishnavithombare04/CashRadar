# CashRadar — Vaish Module (Module 1: Authentication & Authorization)

**Owner:** Vaish  
**Module Scope:** Strictly Module 1 (Authentication & Authorization). No other modules were touched.

---

## 1. Module 1 Folder Structure

```text
WJP/
├── src/main/java/com/smartatm/
│   ├── enums/
│   │   └── Role.java
│   ├── entity/
│   │   └── User.java
│   ├── repository/
│   │   └── UserRepository.java
│   ├── dto/
│   │   └── RegisterDto.java
│   ├── exception/
│   │   └── DuplicateEmailException.java
│   ├── security/
│   │   ├── CustomUserDetails.java
│   │   ├── CustomUserDetailsService.java
│   │   └── SecurityConfig.java
│   ├── service/
│   │   └── AuthService.java
│   └── controller/
│       └── AuthController.java
├── src/main/resources/static/css/
│   └── auth.css
├── src/main/webapp/WEB-INF/views/auth/
│   ├── login.jsp
│   ├── register.jsp
│   └── access-denied.jsp
└── src/test/java/com/smartatm/
    ├── service/
    │   └── AuthServiceTest.java
    └── security/
        └── AuthSecurityTest.java
```

---

## 2. File Creation Order & Use of Each File

Create files in **bottom-up order** (Enums → Entity → Repository → DTO/Exception → Security → Service → Controller → CSS/JSP → Tests) so each layer compiles cleanly without missing dependencies.

| Order | Status | File & Package Location | Purpose & Why It Comes Here |
|:---:|:---:|---|---|
| **1** | [x] | `src/main/java/com/smartatm/enums/Role.java` | Defines the 3 user roles (`ROLE_CUSTOMER`, `ROLE_OPS_ADMIN`, `ROLE_SYS_ADMIN`). Created first because `User` entity depends on it. |
| **2** | [x] | `src/main/java/com/smartatm/entity/User.java` | Maps to MySQL `users` table (`user_id`, `full_name`, unique `email`, `password_hash`, `role`, `active`, `created_at`). Created before repository and security classes. |
| **3** | [x] | `src/main/java/com/smartatm/repository/UserRepository.java` | Spring Data JPA interface for `User` (`findByEmailIgnoreCase`, `existsByEmailIgnoreCase`). Needed by both `CustomUserDetailsService` and `AuthService`. |
| **4** | [x] | `src/main/java/com/smartatm/dto/RegisterDto.java` | Form-backing object for `/register` with Bean Validation (`@NotBlank`, `@Email`, `@Size`). Omits `role` so customers cannot assign admin roles. |
| **5** | [x] | `src/main/java/com/smartatm/exception/DuplicateEmailException.java` | Custom runtime exception thrown when registering with an already-used email. |
| **6** | [x] | `src/main/java/com/smartatm/security/CustomUserDetails.java` | Adapts `User` entity into Spring Security's `UserDetails` (`getUsername`, `getPassword`, `getAuthorities`, `isEnabled`). |
| **7** | [x] | `src/main/java/com/smartatm/security/CustomUserDetailsService.java` | Implements `UserDetailsService` to load a user from `UserRepository` by email during login. |
| **8** | [x] | `src/main/java/com/smartatm/security/SecurityConfig.java` | Configures `BCryptPasswordEncoder` bean, CSRF protection, `/login`, `/logout`, `/access-denied`, and role-based URL rules (`/issues/**`, `/admin/**`, `/sysadmin/**`). |
| **9** | [x] | `src/main/java/com/smartatm/service/AuthService.java` | Business logic for `registerCustomer(RegisterDto)`: normalizes email, checks uniqueness, hashes password with BCrypt, sets `ROLE_CUSTOMER`, and saves `User`. |
| **10** | [x] | `src/main/java/com/smartatm/controller/AuthController.java` | Spring MVC controller handling `GET /login`, `GET /register`, `POST /register` (validation + password match + duplicate email errors), and `GET /access-denied`. |
| **11** | [x] | `src/main/resources/static/css/auth.css` | Responsive navy/white/grey banking styles and alert banners shared by all auth JSP pages. |
| **12** | [x] | `src/main/webapp/WEB-INF/views/auth/login.jsp` | Sign-in page with `<sec:csrfInput/>`, error/logout/registered alerts, and links to `/register` and `/`. |
| **13** | [x] | `src/main/webapp/WEB-INF/views/auth/register.jsp` | Customer registration page using `<form:form>` with field-level validation error display and CSRF token. |
| **14** | [x] | `src/main/webapp/WEB-INF/views/auth/access-denied.jsp` | Custom 403 Forbidden page with role-aware Home, Sign In, and Sign Out actions. |
| **15** | [x] | `src/test/java/com/smartatm/service/AuthServiceTest.java` | JUnit 5 + Mockito unit tests verifying BCrypt password encoding, `ROLE_CUSTOMER` assignment, and duplicate email rejection. |
| **16** | [x] | `src/test/java/com/smartatm/security/AuthSecurityTest.java` | `@WebMvcTest` + MockMvc + Spring Security tests verifying public routes, CSRF enforcement, duplicate email error handling, unauthenticated redirect, and 403 role blocking. |

---

## 3. Shared Environment Files Modified

- `src/main/resources/application.properties` — Configured `server.port=8081` (to avoid conflict with standalone Tomcat on `8080`), JSP prefix/suffix, MySQL datasource placeholders (`${DB_USERNAME:}` / `${DB_PASSWORD:}`), and `spring.config.import` for `application-local.properties`.
- `src/main/resources/application-local.properties` *(local only, gitignored)* — Holds local `DB_USERNAME` and `DB_PASSWORD`.

---

## 4. Progress Tracker (Done vs. Remaining)

### Completed
- [x] All 16 Module 1 files created in proper layered structure.
- [x] `AuthSecurityTest.java` executed in STS (**8/8 passed**, 0 errors, 0 failures).
- [x] `SmartAtmApplication.java` started on port `8081`, connected to MySQL `smart_atm_db`, and Hibernate created/verified the `users` table.

### Remaining
- [ ] Run `AuthServiceTest.java` in STS (`Run As` → `JUnit Test`) and confirm **2/2** pass.
- [ ] Manual browser check on `http://localhost:8081`:
  - [ ] Register a new customer at `/register`.
  - [ ] Verify duplicate email shows validation error on `/register`.
  - [ ] Test valid & invalid login at `/login`.
  - [ ] Verify `/admin/dashboard` returns **403 Access Denied** when logged in as `ROLE_CUSTOMER`.
  - [ ] Test logout (`Sign Out` button) and confirm redirect to `/login?logout=true`.
  - [ ] Manually promote an admin user in MySQL (`UPDATE users SET role = 'ROLE_OPS_ADMIN' ...`) and verify admin login passes security.

---

## 5. How to Run Module 1

### A. Run Automated Tests (No MySQL Required)
1. In STS **Package Explorer**, right-click `src/test/java/com/smartatm/service/AuthServiceTest.java` → **Run As** → **JUnit Test**.
2. Right-click `src/test/java/com/smartatm/security/AuthSecurityTest.java` → **Run As** → **JUnit Test**.

### B. Run the Web Application (Requires MySQL)
1. Ensure MySQL 8.0 is running and `smart_atm_db` exists (`sql/01_create_database.sql`).
2. Ensure `src/main/resources/application-local.properties` contains plain `DB_USERNAME=...` and `DB_PASSWORD=...` (without `${}`).
3. Right-click `src/main/java/com/smartatm/SmartAtmApplication.java` → **Run As** → **Spring Boot App**.
4. Wait for `Started SmartAtmApplication` on port `8081`.
5. Open in browser:
   - Register: `http://localhost:8081/register`
   - Login: `http://localhost:8081/login`
   - Role check (as customer): `http://localhost:8081/admin/dashboard`


---

# CashRadar — Vaish Module Extension (Modules 4 & 5)

**Added On:** 2026-12-16  
**Scope:** Completed **Module 4 (ATM Service Management)** and **Module 5 (Cash Availability Management)** while preserving all existing Module 1, 2, 3, 6, and 8 files and tests.

---

## 6. Modules 4 & 5 Folder Structure

```text
CashRadar/
├── src/main/java/com/smartatm/
│   ├── repository/
│   │   ├── AtmServiceTypeRepository.java        (Updated — M4)
│   │   ├── CashDenominationRepository.java      (New — M5)
│   │   └── CashUpdateRepository.java            (Updated — M5)
│   ├── dto/
│   │   ├── AtmFormDto.java                      (Updated — M4)
│   │   └── CashUpdateFormDto.java               (New — M5)
│   ├── service/
│   │   ├── AtmServiceTypeService.java           (New — M4)
│   │   └── CashAvailabilityService.java         (New — M5)
│   └── controller/
│       ├── AdminAtmController.java              (Updated — M4)
│       └── CashController.java                  (New — M5)
├── src/main/webapp/WEB-INF/views/
│   ├── atm/
│   │   ├── admin-atm-list.jsp                   (Updated — M5 links)
│   │   └── atm-add-edit.jsp                     (Updated — M4 services)
│   └── cash/
│       ├── cash-update-form.jsp                 (New — M5)
│       └── cash-update-history.jsp              (New — M5)
└── src/test/java/com/smartatm/
    ├── service/
    │   ├── AtmServiceTypeServiceTest.java       (New — M4)
    │   └── CashAvailabilityServiceTest.java     (New — M5)
    └── controller/
        └── CashControllerTest.java              (New — M5)
```

---

## 7. Module 4 & Module 5 Files Added / Updated

| Module | Order | Status | File & Package Location | Purpose & Integration |
|:---:|:---:|:---:|---|---|
| **M4** | **1** | [x] | `src/main/java/com/smartatm/repository/AtmServiceTypeRepository.java` *(Updated)* | Added `existsByServiceNameIgnoreCase(String)` for duplicate service checks. |
| **M4** | **2** | [x] | `src/main/java/com/smartatm/dto/AtmFormDto.java` *(Updated)* | Added `serviceIds` (`List<Long>`) so ATM create/edit forms bind selected services. |
| **M4** | **3** | [x] | `src/main/java/com/smartatm/service/AtmServiceTypeService.java` *(New)* | Manages master services (`getAllServices`, `createService`) and `@Transactional` many-to-many ATM service mapping (`assignServicesToAtm`, `getAssignedServiceIds`) with `AuditService` logging. |
| **M4** | **4** | [x] | `src/main/java/com/smartatm/controller/AdminAtmController.java` *(Updated)* | Optionally wires `AtmServiceTypeService` (`@Autowired(required = false)`) to populate `allServices` and save mapped services on create/edit without breaking existing `AdminAtmControllerTest`. |
| **M4** | **5** | [x] | `src/main/webapp/WEB-INF/views/atm/atm-add-edit.jsp` *(Updated)* | Added **Supported ATM Services** checkbox group inside the ATM add/edit form. |
| **M4** | **6** | [x] | `src/test/java/com/smartatm/service/AtmServiceTypeServiceTest.java` *(New)* | JUnit 5 + Mockito tests for service creation, duplicate rejection, and ATM mapping. |
| **M5** | **7** | [x] | `src/main/java/com/smartatm/repository/CashDenominationRepository.java` *(New)* | Fetches active configurable denominations (`findByActiveTrueOrderByDenominationValueAsc`). |
| **M5** | **8** | [x] | `src/main/java/com/smartatm/repository/CashUpdateRepository.java` *(Updated)* | Added `findByAtmAtmIdOrderByUpdateTimeDescCashUpdateIdDesc` with `@EntityGraph` for immutable cash history display. |
| **M5** | **9** | [x] | `src/main/java/com/smartatm/dto/CashUpdateFormDto.java` *(New)* | Form DTO with `DenominationEntryDto` (`@NotNull`, `@Min(0)`) and optional `remarks`. |
| **M5** | **10** | [x] | `src/main/java/com/smartatm/service/CashAvailabilityService.java` *(New)* | Validates non-negative whole-number note counts, calculates denomination subtotals & total estimated cash server-side, saves new immutable `CashUpdate` + `CashUpdateDetail` records, and logs `UPDATE_CASH` via `AuditService`. |
| **M5** | **11** | [x] | `src/main/java/com/smartatm/controller/CashController.java` *(New)* | Protected `/admin/cash/**` controller (`GET/POST /admin/cash/update/{atmId}`, `GET /admin/cash/history/{atmId}`). |
| **M5** | **12** | [x] | `src/main/webapp/WEB-INF/views/cash/cash-update-form.jsp` *(New)* | Denomination-wise cash estimate entry form with live subtotal/total preview and server-side validation errors. |
| **M5** | **13** | [x] | `src/main/webapp/WEB-INF/views/cash/cash-update-history.jsp` *(New)* | Shows latest estimated cash, freshness badge, timestamp (or *Not Available / No Update Recorded*), and full chronological update history. |
| **M5** | **14** | [x] | `src/main/webapp/WEB-INF/views/atm/admin-atm-list.jsp` *(Updated)* | Added **Update Cash** and **Cash History** action buttons per ATM row. |
| **M5** | **15** | [x] | `src/test/java/com/smartatm/service/CashAvailabilityServiceTest.java` *(New)* | Unit tests for ₹100/₹200/₹500 total calculation, zero counts, negative count rejection, and empty history freshness. |
| **M5** | **16** | [x] | `src/test/java/com/smartatm/controller/CashControllerTest.java` *(New)* | `@WebMvcTest` + Spring Security tests for `/admin/cash/**` auth, RBAC (`CUSTOMER` blocked, `OPS_ADMIN` allowed), validation, and CSRF. |

---

## 8. Modules 4 & 5 Progress & How to Run

### Remaining Verification in STS
- [ ] Run `AtmServiceTypeServiceTest`, `CashAvailabilityServiceTest`, and `CashControllerTest` (and re-run `AdminAtmControllerTest` and `AtmServiceTest` to confirm zero regressions).
- [ ] Start `SmartAtmApplication` (`port 8081`), sign in as `ROLE_OPS_ADMIN`:
  - [ ] Open `http://localhost:8081/admin/atms` → **Edit** an ATM → toggle **Supported ATM Services** → save and verify services update on `http://localhost:8081/atms/{id}`.
  - [ ] Click **Update Cash** → enter note counts (e.g., ₹100×100, ₹200×50, ₹500×40) → submit → verify **₹40,000** is saved and shown on **Cash History** and public ATM details.
  - [ ] Submit a second cash update and confirm the previous record remains intact in **Cash History**.
