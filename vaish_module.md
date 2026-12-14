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
