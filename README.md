# CrowdWise — Tourist Place Crowd Prediction App (Pune & Sahyadri)

A full-stack **Spring Boot + Thymeleaf + MySQL + JWT REST API** web application that helps travelers plan visits, forecast future crowd intensity, submit GPS-verified live crowd & parking updates with optional photo uploads, and discover less-crowded heritage alternatives nearby.

## Tech Stack
- **Java 17**, **Spring Boot 3.3.5** (Web MVC, Spring Data JPA, Spring Security 6, Bean Validation, Lombok)
- **Thymeleaf** + **Custom CSS & Vanilla JavaScript** (no UI framework)
- **JJWT (`0.12.6`)** for stateless JWT REST API authentication (`/api/**`)
- **MySQL 8** (runtime) & **H2** (automated unit & integration tests)

## Database & Configuration
`src/main/resources/application.properties` connects to MySQL on port `8083`:
```properties
spring.datasource.url=${DB_URL:jdbc:mysql://localhost:3306/crowd_prediction_db?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Kolkata}
spring.datasource.username=${DB_USERNAME:root}
spring.datasource.password=${DB_PASSWORD:Sanket@2005}
```
Override `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, `JWT_SECRET`, and `PORT` via environment variables as needed.

## Seeded Data & Demo Accounts
On startup, `DataSeeder` automatically populates:
- **12 Pune & Sahyadri Heritage Destinations:** Shaniwar Wada, Aga Khan Palace, Sinhagad Fort, Lal Mahal, Vishrambaug Wada, Shinde Chhatri, Torna Fort (Prachandagad), Rajgad Fort, Purandar Fort, Shivneri Fort, Tikona Fort (Vitandgad), Tung Fort (Kathingad).
- **Sample Holiday Calendar Dates**, **Planned Visits**, and **Live Reports**.
- **Demo Accounts:**
  - **Tourist (`ROLE_TOURIST`):** `tourist@pune.travel` / `Tourist@123`
  - **Admin (`ROLE_ADMIN`):** `admin@pune.travel` / `Admin@123`

## Key Features & Endpoints
1. **Authentication (`/login`, `/register`, `/forgot-password`):** Session-based form login via Spring Security; tourists are routed to the mandatory trip planner gate.
2. **Mandatory Trip Selection Gate (`/plan-visit`):** Tourists select destination, date, time slot (`MORNING`, `AFTERNOON`, `EVENING`), and group size before accessing prediction dashboards. Re-submitting for the same user + place + date updates the existing `planned_visits` record rather than duplicating counts.
3. **Future Crowd Prediction Dashboard (`/predictions/{placeId}?date=...`):**
   - Computes $S_{\text{future}} = (0.60 \times D_{\text{ratio}} + 0.40 \times F_{\text{calendar}}) \times 100$
   - Maps to `LOW` (0–35), `MODERATE` (36–65), `HIGH` (66–85), `OVERCROWDED` (86–100)
   - Displays **Less Crowded Alternatives Nearby** whenever predicted or live crowd is `HIGH` or `OVERCROWDED`
4. **Live Crowd Reporting (`POST /places/{placeId}/reports`):**
   - Strict GPS verification via Haversine distance (`<= 2.0 km` required; **Verified On-Site** badge)
   - Optional photo upload (max 5 MB, JPG/PNG/WebP) stored in `uploads/crowd-reports/`
5. **Admin Console (`/admin`):**
   - Manage tourist places (Add / Edit / Delete)
   - Manage `holiday_calendar` surge dates
   - Moderate live crowd reports and remove inappropriate photos
6. **Stateless JWT REST API (`/api/**`):**
   - `POST /api/auth/login`, `POST /api/auth/register`
   - `GET /api/places`, `POST /api/plans`, `GET /api/plans/my`
   - `GET /api/predictions/{placeId}`, `POST /api/places/{placeId}/reports`, `GET /api/admin/reports` (`ROLE_ADMIN`)

## Running & Testing
```powershell
# Run automated unit & integration tests
.\mvnw.cmd test

# Run the application
.\mvnw.cmd spring-boot:run
```
