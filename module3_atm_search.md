# CashRadar — Module 3 (ATM Search & Locator)

**Module Scope:** Strictly Module 3 (ATM Search & Locator) along with the supporting domain entities/repositories from Modules 2, 4, 5, and 6 required for compilation and runtime queries. **Module 1 files were not modified.**

---

## 1. Module 3 Folder Structure

```text
CashRadar/
├── sql/
│   └── 02_module3_sample_data.sql
├── src/main/java/com/smartatm/
│   ├── enums/
│   │   ├── OperationalStatus.java        (supporting enum for ATM status)
│   │   └── FreshnessStatus.java          (supporting enum for cash freshness)
│   ├── entity/
│   │   ├── Atm.java                      (supporting entity: atms + atm_service_mapping)
│   │   ├── AtmServiceType.java           (supporting entity: atm_services)
│   │   ├── CashDenomination.java         (supporting entity: cash_denominations)
│   │   ├── CashUpdate.java               (supporting entity: cash_updates)
│   │   └── CashUpdateDetail.java         (supporting entity: cash_update_details)
│   ├── repository/
│   │   ├── AtmRepository.java            (dynamic active-only search query + Pageable)
│   │   ├── AtmServiceTypeRepository.java
│   │   └── CashUpdateRepository.java
│   ├── exception/
│   │   └── AtmNotFoundException.java
│   ├── dto/
│   │   ├── AtmSearchCriteriaDto.java
│   │   ├── AtmSearchResultDto.java
│   │   └── AtmDetailsDto.java
│   ├── service/
│   │   ├── CashFreshnessService.java
│   │   └── AtmSearchService.java
│   └── controller/
│       ├── AtmSearchController.java      (/, /atms/search, /atms/{id})
│       └── HomeController.java           (Phase 2 placeholder moved from / to /welcome)
├── src/main/resources/static/css/
│   └── atm-search.css
├── src/main/webapp/WEB-INF/views/customer/
│   ├── atm-search.jsp
│   ├── atm-search-results.jsp
│   └── atm-details.jsp
└── src/test/java/com/smartatm/
    ├── service/
    │   ├── CashFreshnessServiceTest.java
    │   └── AtmSearchServiceTest.java
    └── controller/
        └── AtmSearchControllerTest.java
```

---

## 2. File Creation Order & Use of Each File

Files were created in **bottom-up order** (Enums → Entities → Repositories → Exception/DTOs → Services → Controller → CSS/JSP → SQL Sample Data → Tests) so each layer compiles cleanly without missing dependencies.

| Order | Status | File & Package Location | Purpose & Why It Comes Here |
|:---:|:---:|---|---|
| **1** | [x] | `src/main/java/com/smartatm/enums/OperationalStatus.java` | Defines ATM operational states (`ACTIVE`, `OUT_OF_SERVICE`, `TEMPORARILY_CLOSED`) with display labels for dropdowns and badges. |
| **2** | [x] | `src/main/java/com/smartatm/enums/FreshnessStatus.java` | Defines cash freshness indicators (`RECENTLY_UPDATED`, `OUTDATED`, `NOT_AVAILABLE`). |
| **3** | [x] | `src/main/java/com/smartatm/entity/AtmServiceType.java` | Maps to `atm_services` master table (`service_id`, unique `service_name`). |
| **4** | [x] | `src/main/java/com/smartatm/entity/Atm.java` | Maps to `atms` table with search indexes (`city`, `area`, `pin_code`, `operational_status`), `active` flag, and `@ManyToMany` `atm_service_mapping`. |
| **5** | [x] | `src/main/java/com/smartatm/entity/CashDenomination.java` | Maps to `cash_denominations` table (`denomination_id`, `denomination_value`, `is_active`). |
| **6** | [x] | `src/main/java/com/smartatm/entity/CashUpdate.java` | Maps to `cash_updates` table storing immutable ATM cash estimate snapshots and timestamps. |
| **7** | [x] | `src/main/java/com/smartatm/entity/CashUpdateDetail.java` | Maps to `cash_update_details` table storing per-denomination note count and estimated subtotal. |
| **8** | [x] | `src/main/java/com/smartatm/repository/AtmRepository.java` | Dynamic JPQL `searchActiveAtms(...)` query enforcing `active = true`, filtering by city, area, PIN code, status, and supported services with `Pageable`, plus `findByAtmIdAndActiveTrue`. |
| **9** | [x] | `src/main/java/com/smartatm/repository/AtmServiceTypeRepository.java` | Fetches ordered `AtmServiceType` list for search filter checkboxes. |
| **10** | [x] | `src/main/java/com/smartatm/repository/CashUpdateRepository.java` | Fetches latest `CashUpdate` entries in batch for search result pages, home page recent ATMs, and single ATM detail breakdown. |
| **11** | [x] | `src/main/java/com/smartatm/exception/AtmNotFoundException.java` | Runtime exception thrown when an ATM ID does not exist or is inactive (`active = false`). |
| **12** | [x] | `src/main/java/com/smartatm/dto/AtmSearchCriteriaDto.java` | Form/query DTO with Bean Validation (`@Size`, `@Pattern` on PIN code, `@Min`/`@Max` on pagination) and default `ACTIVE` operational status. |
| **13** | [x] | `src/main/java/com/smartatm/dto/AtmSearchResultDto.java` | Search result card DTO holding ATM details, supported services, nullable `estimatedCash` (never `0` when missing), formatted timestamp, and `FreshnessStatus`. |
| **14** | [x] | `src/main/java/com/smartatm/dto/AtmDetailsDto.java` | Full ATM detail DTO including remarks and sorted `DenominationBreakdownDto` rows. |
| **15** | [x] | `src/main/java/com/smartatm/service/CashFreshnessService.java` | Evaluates `FreshnessStatus` against `smartatm.cash.freshness-hours` (default `24`). |
| **16** | [x] | `src/main/java/com/smartatm/service/AtmSearchService.java` | `@Transactional(readOnly = true)` service combining active ATM records with latest cash estimates, freshness status, and denomination breakdowns. |
| **17** | [x] | `src/main/java/com/smartatm/controller/AtmSearchController.java` | Public Spring MVC controller handling `GET /`, `GET /atms/search` (with `@Valid` error handling), and `GET /atms/{id}` (with 404 handling). |
| **18** | [x] | `src/main/resources/static/css/atm-search.css` | Responsive banking UI stylesheet using the CashRadar navy/blue/light-grey palette and status/freshness badges. |
| **19** | [x] | `src/main/webapp/WEB-INF/views/customer/atm-search.jsp` | Public ATM search landing page with filters, validation error messages, and recently updated active ATMs. |
| **20** | [x] | `src/main/webapp/WEB-INF/views/customer/atm-search-results.jsp` | Paginated search results grid with inline refine filters, clear empty-state message, and filter-preserving pagination bar. |
| **21** | [x] | `src/main/webapp/WEB-INF/views/customer/atm-details.jsp` | ATM detail page showing full address, supported services, estimated cash, freshness indicator, denomination breakdown table, and 404 error state. |
| **22** | [x] | `sql/02_module3_sample_data.sql` | Idempotent MySQL schema + sample data script (5 services, 3 denominations, 9 active + 1 inactive ATMs, and recent/outdated/missing cash updates). |
| **23** | [x] | `src/test/java/com/smartatm/service/CashFreshnessServiceTest.java` | JUnit 5 tests verifying `NOT_AVAILABLE`, `RECENTLY_UPDATED`, and `OUTDATED` freshness evaluation (**3/3 passed**). |
| **24** | [x] | `src/test/java/com/smartatm/service/AtmSearchServiceTest.java` | JUnit 5 + Mockito tests covering PIN search, unknown area empty results, service filtering, missing cash (`null`), pagination, and inactive ATM exclusion (**6/6 passed**). |
| **25** | [x] | `src/test/java/com/smartatm/controller/AtmSearchControllerTest.java` | `@WebMvcTest` + MockMvc + Spring Security tests covering public access to `/`, `/atms/search`, `/atms/{id}`, invalid PIN validation, and 404 handling (**6/6 passed**). |

---

## 3. Shared / Supporting Files Modified

- `src/main/java/com/smartatm/controller/HomeController.java` — Moved the temporary Phase 2 `/welcome` check off `/` (as documented in its Javadoc) so `AtmSearchController` cleanly owns `/` without ambiguous mapping conflicts.
- **Module 1 files untouched:** All 16 files listed in `vaish_module.md` remain completely unmodified.

---

## 4. Progress Tracker (Done vs. Remaining)

### Completed
- [x] All Module 3 classes, JSP views, CSS, SQL sample script, and test suites created in layered structure.
- [x] Full Maven test suite executed (`mvn test`): **25/25 tests passed** (0 failures, 0 errors, 0 skipped):
  - `CashFreshnessServiceTest`: **3/3 passed**
  - `AtmSearchServiceTest`: **6/6 passed**
  - `AtmSearchControllerTest`: **6/6 passed**
  - `AuthServiceTest` (Module 1): **2/2 passed**
  - `AuthSecurityTest` (Module 1): **8/8 passed**

### Remaining (Manual MySQL + Browser Verification)
- [ ] Run `sql/02_module3_sample_data.sql` against `smart_atm_db` in MySQL Workbench / CLI.
- [ ] Start `SmartAtmApplication` on port `8081` and verify in browser:
  - [ ] `/` loads the search form and recently updated active ATMs without login.
  - [ ] Search by valid PIN code (`411038`), city (`Pune`), area (`Kothrud`), and supported service (`Cash Deposit`).
  - [ ] Search with an invalid PIN (`ABC`) displays field validation error on the form.
  - [ ] Search for an unknown area displays the clear empty-results message.
  - [ ] Inactive ATM (`ATM-PUN-999`) never appears in search results or `/atms/{id}`.
  - [ ] Pagination navigates cleanly between Page 1 and Page 2 while preserving filters.
  - [ ] ATM with no cash updates displays **"Not Available / No Update Recorded"** (never `₹0`).

---

## 5. How to Run Module 3

### A. Run Automated Tests (No MySQL Required)
1. In STS **Package Explorer**, right-click `CashFreshnessServiceTest.java`, `AtmSearchServiceTest.java`, or `AtmSearchControllerTest.java` → **Run As** → **JUnit Test**.
2. Or from terminal with Maven and JDK 21: `mvn test`.

### B. Run the Web Application with Sample Data (Requires MySQL)
1. Ensure MySQL 8.0 is running and `sql/01_create_database.sql` has been executed.
2. Execute `sql/02_module3_sample_data.sql` in MySQL Workbench / CLI to create tables and seed sample ATMs, services, and cash updates.
3. Run `SmartAtmApplication.java` (`Run As` → `Spring Boot App`, port `8081`).
4. Open in browser (no login required):
   - Home / ATM Search: `http://localhost:8081/`
   - Search Results: `http://localhost:8081/atms/search`
   - Sample ATM Details: `http://localhost:8081/atms/1`
