WJP/
├── pom.xml
├── README.md
├── PROJECT_PLAN.md
├── DATABASE_DESIGN.md
├── API_AND_ROUTE_REFERENCE.md
├── IMPLEMENTATION_PROGRESS.md
├── TESTING_REPORT.md
├── TEAM_RESPONSIBILITIES.md
└── src/
    ├── main/
    │   ├── java/com/smartatm/
    │   │   ├── SmartAtmApplication.java
    │   │   ├── config/          (WebMvc, JPA auditing, DataSeeder)
    │   │   ├── controller/      (Auth, Customer/Search, AdminAtm, Cash, Issue, Report, SystemAdmin)
    │   │   ├── service/         (Auth, Atm, AtmSearch, AtmServiceType, CashAvailability, Issue, Report, Audit)
    │   │   ├── repository/      (Spring Data JPA repositories)
    │   │   ├── entity/          (10 JPA entities matching the 10 tables)
    │   │   ├── dto/             (Request/Response & Form DTOs)
    │   │   ├── enums/           (Role, OperationalStatus, IssueType, IssueStatus, FreshnessStatus)
    │   │   ├── exception/       (Custom exceptions + GlobalExceptionHandler)
    │   │   └── security/        (SecurityConfig, CustomUserDetails, CustomUserDetailsService)
    │   ├── resources/
    │   │   ├── application.properties
    │   │   ├── data.sql
    │   │   └── static/
    │   │       ├── css/
    │   │       ├── js/
    │       │       └── images/
    │   └── webapp/WEB-INF/views/
    │       ├── common/          (header.jsp, navbar.jsp, sidebar.jsp, footer.jsp, alerts.jsp)
    │       ├── auth/            (login.jsp, register.jsp, access-denied.jsp)
    │       ├── customer/        (atm-search.jsp, atm-search-results.jsp, atm-details.jsp)
    │       ├── atm/             (admin-atm-list.jsp, atm-add-edit.jsp)
    │       ├── admin/           (admin-dashboard.jsp, audit-log.jsp, user-management.jsp)
    │       ├── cash/            (cash-update-form.jsp, cash-update-history.jsp)
    │       ├── issues/          (report-issue.jsp, my-issues.jsp, issue-management.jsp)
    │       └── reports/         (atm-report.jsp, cash-report.jsp, issue-report.jsp)
    └── test/java/com/smartatm/
        ├── service/
        ├── controller/
        ├── security/
        └── repository/