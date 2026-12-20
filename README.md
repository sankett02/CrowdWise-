# Tourist Place Crowd Prediction App (Pune & Sahyadri)

A full-stack server-side rendered **Spring Boot + Thymeleaf + MySQL** web application with custom editorial CSS and vanilla JavaScript that helps travelers plan visits, forecast future crowd intensity, view live crowd & parking conditions with optional photo uploads and GPS verification, and discover less-crowded heritage alternatives nearby.

## Tech Stack
- **Java 17+**, **Spring Boot 3.3.5** (Web MVC, Spring Data JPA, Spring Security, Bean Validation)
- **Thymeleaf** + **Custom CSS & Vanilla JavaScript** (no UI framework)
- **MySQL 8** (runtime) & **H2** (automated integration tests)
- **Apache Commons CSV** (Admin bulk CSV import compatible with `Maharashtra_Tourist_Places.csv`)

## Database & Configuration
By default, `src/main/resources/application.properties` connects to:
```properties
spring.datasource.url=${DB_URL:jdbc:mysql://localhost:3306/crowd_prediction_db?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Kolkata}
spring.datasource.username=${DB_USERNAME:root}
spring.datasource.password=${DB_PASSWORD:root}
```
Override `DB_URL`, `DB_USERNAME`, and `DB_PASSWORD` environment variables if your local MySQL instance uses different credentials.

## Seeded Data & Demo Accounts
On startup, `DataSeeder` automatically populates:
- **12 Pune & Sahyadri Heritage Destinations:** Shaniwar Wada, Aga Khan Palace, Sinhagad Fort, Lal Mahal, Vishrambaug Wada, Shinde Chhatri, Torna Fort (Prachandagad), Rajgad Fort, Purandar Fort, Shivneri Fort, Tikona Fort (Vitandgad), Tung Fort (Kathingad).
- **Sample Holiday Calendar Dates** and **Sample Planned Visits / Live Reports**.
- **Demo Accounts:**
  - **Tourist (`ROLE_TOURIST`):** `tourist@pune.travel` / `Tourist@123`
  - **Admin (`ROLE_ADMIN`):** `admin@pune.travel` / `Admin@123`

## Key Features & Endpoints
1. **Authentication (`/login`, `/register`):** Form login via Spring Security; tourists are routed to the mandatory trip planner gate.
2. **Mandatory Trip Selection Gate (`/plan-visit`):** Tourists must select a destination, visit date, time slot (`MORNING`, `AFTERNOON`, `EVENING`), and group size before accessing prediction dashboards. Re-submitting for the same user + place + date updates the existing `planned_visits` record rather than duplicating counts.
3. **Future Crowd Prediction Dashboard (`/predictions/{placeId}?date=...` & `/places/{placeId}`):**
   - Computes $S_{\text{future}} = (0.60 \times D_{\text{ratio}} + 0.40 \times F_{\text{calendar}}) \times 100$
   - Maps to `LOW` (0–35), `MODERATE` (36–65), `HIGH` (66–85), `OVERCROWDED` (86–100)
   - Displays **Less Crowded Alternatives Nearby** whenever predicted or live crowd is `HIGH` or `OVERCROWDED`
   - Displays rich dataset travel guide fields (`transportDistance`, `openingTimings`, `entryFeeCost`, `bestSeason`, `idealDuration`, `suitableFor`, `highlights`)
4. **Live Crowd Reporting (`POST /places/{placeId}/reports`):**
   - Optional photo upload (max 5 MB, JPG/PNG/WebP) stored in `uploads/crowd-reports/` and served at `/uploads/crowd-reports/**`
   - Optional browser GPS capture verified via Haversine distance (`<= 2.0 km` grants the **Verified On-Site** badge)
5. **Admin Console (`/admin`):**
   - Manage tourist places (Add/Edit/Delete + CSV dataset import)
   - Manage `holiday_calendar` surge dates
   - Moderate live crowd reports and remove inappropriate photos

## Running & Testing
```powershell
# Run automated unit & integration tests
mvn test

# Run the application
mvn spring-boot:run
```
