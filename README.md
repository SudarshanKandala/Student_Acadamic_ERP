# Academic ERP - Use Case 3.3: Faculty Grade Students

This submission implements **only use case 3.3** from the faculty's Academic ERP use-case document: faculty authentication, selection of a course taught by the logged-in faculty member, display of enrolled students, and individual/group marks entry.

It is also aligned to the **CSE513B Enterprise Software Development Mini Project Deliverables**. It includes Google OAuth 2.0, Admin/Normal User RBAC, exception handling, database design and scripts, manual demo steps, and a viva-oriented code map.

## 1. Scope

### Included - use case 3.3 and its mandatory deliverables

- Google OAuth 2.0 login with email allow-list based roles: `ADMIN` and `NORMAL_USER` (the Normal User is a faculty member in use case 3.3).
- Separate Google identities for Admin and Normal User.
- Normal User / Faculty sees only courses assigned to that faculty account.
- Selecting a course displays only students enrolled in that course.
- Individual create/update of a student's marks.
- Group grading with a common mark or a different mark for each selected student.
- Server-side validation, structured API errors, authorization checks and all-or-nothing batch updates.
- Admin-only, read-only grading-module summary to demonstrate role separation. Admin cannot change grades.
- Relevant conceptual class diagram, relational OR mapping and SQL implementation scripts.

### Explicitly excluded

Faculty timetable (3.4), registration/modify use cases (3.1/3.2), admissions, fees, HR, hostel, alumni, placements, and every other unrelated ERP feature are excluded. The Timetable entry is not implemented because it belongs to 3.4, not 3.3.

## 2. Technology and requirements

- Java 17 or later
- Maven 3.6.3 or later
- Node.js 20.19+ or 22.12+ and npm
- IntelliJ IDEA for `backend/`
- VS Code for `frontend/`
- Spring Boot 4.2, Spring Security, Spring OAuth2 Client, Spring Data JPA, H2 (local run)
- React 19, Vite 8

Check versions:

```bash
java -version
mvn -version
node -v
npm -v
```

On Ubuntu, a typical Java/Maven install is:

```bash
sudo apt update
sudo apt install openjdk-17-jdk maven
```
Install a current Node.js LTS version meeting the versions above.

## 3. Google OAuth setup - do this explicitly before the OAuth demo

The assignment requires two different Google accounts. The email supplied for this project is configured as the **Normal User / Faculty** identity:

- Normal User / Faculty: `myselfsudarshan123@gmail.com`
- Admin: set a **different** Google account using `ERP_ADMIN_EMAIL`. No second email was supplied, so the project deliberately does not invent one. Use a separate Gmail/Google account that you control or that your faculty has assigned.

The Normal User email is linked to the seeded faculty employee `FAC1001`. The Admin email is an allow-listed Google identity and does not require a faculty row.

### Step 1 - Create/select a Google Cloud project

1. Open <https://console.cloud.google.com/> and sign in with a Google account that can manage the project.
2. Create a project, for example `Academic ERP 3.3 OAuth`, or select an existing project.
3. Make sure the correct project is selected in the top project selector.

### Step 2 - Configure the OAuth consent screen

1. Open **Google Auth Platform** (or **APIs & Services -> OAuth consent screen**, depending on the console UI).
2. Choose the External audience for ordinary Gmail accounts unless your university uses a Google Workspace Internal audience.
3. Enter an application name such as `Academic ERP Faculty Grading` and a support/developer email you control.
4. Add the following two users to the Test users list while the application is in Testing:
   - `myselfsudarshan123@gmail.com`
   - your separate Admin Google email (the value you will put into `ERP_ADMIN_EMAIL`).
5. Save the consent-screen configuration. If Google requires additional app details, complete the required fields. Do not request Drive, Calendar, or other unrelated scopes.

### Step 3 - Create OAuth client credentials

1. In Google Auth Platform, open **Clients** (or **Credentials -> Create credentials -> OAuth client ID**).
2. Select **Web application**.
3. Give it a name such as `Academic ERP Localhost`.
4. Add this **Authorized JavaScript origin**:

   ```text
   http://localhost:5173
   ```

5. Add this exact **Authorized redirect URI**:

   ```text
   http://localhost:8080/login/oauth2/code/google
   ```

6. Create the client and copy the Client ID and Client Secret. Treat the secret like a password. Never commit it to Git or place it in the report.

### Step 4 - Configure backend environment variables

From the extracted project root:

```bash
cd academic-erp-3-3/backend
cp .env.example .env
```

Edit `backend/.env` and replace the placeholders:

```dotenv
GOOGLE_CLIENT_ID=YOUR_GOOGLE_WEB_CLIENT_ID.apps.googleusercontent.com
GOOGLE_CLIENT_SECRET=YOUR_GOOGLE_CLIENT_SECRET
GOOGLE_REDIRECT_URI=http://localhost:8080/login/oauth2/code/google
ERP_FACULTY_EMAIL=myselfsudarshan123@gmail.com
ERP_ADMIN_EMAIL=YOUR_DIFFERENT_ADMIN_GOOGLE_EMAIL@gmail.com
APP_ALLOWED_ORIGIN=http://localhost:5173
APP_OAUTH2_FRONTEND_CALLBACK_URL=http://localhost:5173/
```

Spring Boot does not automatically read a plain `.env` file. Load it into the terminal before starting Spring Boot:

```bash
set -a
source .env
set +a
mvn spring-boot:run
```

In IntelliJ IDEA, open **Run -> Edit Configurations -> AcademicErpApplication -> Environment variables** and enter the same variables. Do not enter literal quotation marks around the values.

### Step 5 - Configure IntelliJ run environment

1. Open `academic-erp-3-3/backend` in IntelliJ IDEA.
2. Allow Maven import and select JDK 17 or later.
3. Open `src/main/java/com/academic/erp/AcademicErpApplication.java`.
4. In Run Configuration, set all seven environment variables shown above.
5. Run the application. It starts at `http://localhost:8080`.

### Step 6 - Complete OAuth login checks

1. Start the React app at `http://localhost:5173`.
2. Click **Continue with Google** and select `myselfsudarshan123@gmail.com`.
3. The backend verifies Google's `email` and `email_verified` attributes, matches the exact allow-listed email, checks that the faculty row is active, and assigns `NORMAL_USER`.
4. Sign out. Click **Continue with Google** again and select your separate Admin Google account.
5. The backend assigns `ADMIN`; the Admin workspace shows module-level counts only. It cannot use faculty grade-write endpoints.
6. Sign in using any other Google account. The backend rejects it and redirects with an authorization error.

### How the OAuth flow works

1. React navigates the browser to `/oauth2/authorization/google`.
2. Spring Security redirects to Google with `prompt=select_account`, so the account chooser appears for switching between the two demo users. Google authenticates the selected account and redirects to `/login/oauth2/code/google`.
3. `GoogleOAuthLoginSuccessHandler` validates the verified email against the two configured identities. No user-supplied role is trusted.
4. The backend creates a random, single-use code valid for 120 seconds and redirects to the frontend.
5. React posts that code to `/api/auth/oauth/exchange`. The backend consumes the code once and issues a short-lived bearer token.
6. The React app sends the bearer token in the `Authorization` header for subsequent API requests.

The access token and the single-use code are generated by the backend. The browser never sends a role value to choose its own permissions. OAuth callback codes are one-time and short-lived; API tokens expire after eight hours and can be revoked on sign out.

## 4. Run the application

### Backend in IntelliJ IDEA

Open the **backend** folder as a Maven project and run `AcademicErpApplication.java`.

Or run in a terminal:

```bash
cd academic-erp-3-3/backend
# after setting environment variables as described above:
set -a && source .env && set +a
mvn spring-boot:run
```

Backend base URL:

```text
http://localhost:8080
```

### Frontend in VS Code

Open a separate VS Code window for the `frontend` folder. Use a second terminal:

```bash
cd academic-erp-3-3/frontend
npm install
npm run dev
```

Open:

```text
http://localhost:5173
```

Vite proxies `/api` and `/oauth2` requests to Spring Boot on port 8080.

### Local fallback for development without Google credentials

The password login is retained only as a local development fallback so the grading flow and API tests can be run before OAuth credentials are configured. It is not a replacement for the required Google OAuth demo.

| Employee ID | Password | Demo faculty | Courses |
|---|---|---|---|
| `FAC1001` | `Faculty@123` | Dr. Ananya Rao | CSE301, CSE302, CSE303 |
| `FAC1002` | `Faculty@123` | Prof. Rahul Mehta | CSE302, CSE401, CSE402 |

Both demo faculty accounts use the `NORMAL_USER` role. Only FAC1001's email is allow-listed by default for Google OAuth. CSE302 is co-taught and therefore visible to both faculty accounts.

## 5. Use case 3.3 - normal workflow

1. Authenticate as the Normal User / Faculty account.
2. The backend returns the faculty profile and only the courses linked to that employee in `faculty_courses`.
3. Select a course. The backend verifies course ownership before returning its roster.
4. The student list is obtained through `student_courses`; un-enrolled students are never returned.
5. Enter an individual mark and select Save/Update, or select a group of students and use either a common mark or individual row marks.
6. The backend validates every selected entry before saving a batch. All entries are saved inside one transaction.
7. Refresh the roster to verify persistence. Existing grades are updated rather than duplicated.

Marks are numeric, inclusive from 0 to 100, and limited to two decimal places.

## 6. Exception / edge-case matrix (Deliverable 1e and 1f)

Expected user/input errors are mapped to 4xx responses with a consistent JSON error body. These are handled conditions, not server failures.

| Condition | Backend response / behavior |
|---|---|
| Empty login body, blank employee ID or password | 400 Bad Request; Bean Validation rejects the request |
| Invalid employee ID/password | 401 Unauthorized; no token issued |
| OAuth callback has no verified email | OAuth login rejected; safe frontend error redirect |
| Google account is not on the allow-list | OAuth login rejected; no application token issued |
| Normal User email has no active faculty record | OAuth login rejected; no application token issued |
| Admin and faculty are configured with the same email | OAuth role mapping is rejected |
| Empty / blank OAuth exchange code | 400 Bad Request |
| Invalid, expired or reused OAuth exchange code | 401 Unauthorized |
| No bearer token, expired token or revoked token | 401 Unauthorized |
| Faculty attempts to call Admin-only route | 403 Forbidden |
| Admin attempts to call Faculty grading route | 403 Forbidden |
| Faculty requests a course not assigned to them | 404 Not Found (does not reveal unrelated course existence) |
| Unknown student ID | 404 Not Found |
| Student exists but is not enrolled in selected course | 409 Conflict |
| Empty grading body or missing marks | 400 Bad Request |
| Marks below 0 or above 100 | 400 Bad Request |
| More than two decimal places | 400 Bad Request |
| Negative, non-numeric, malformed JSON or wrong value type | 400 Bad Request |
| Empty group, null entry, missing student ID or missing mark | 400 Bad Request |
| Duplicate student ID in group request | 400 Bad Request; no grades change |
| Group size exceeds 200 | 400 Bad Request; no grades change |
| One invalid or non-enrolled student in a group | Whole request rejected; transaction performs no partial update |
| Marks exactly 0 or 100 | Accepted |
| Existing mark submitted again | Existing grade updated; unique enrolment-grade relationship avoids duplicates |
| Course has no enrolled students | Frontend displays an empty state |
| Search/filter has no match | Frontend displays a no-results state and clear-filter action |
| Backend unavailable | Frontend displays a connection error; no false success message |

### Justification for Deliverable 1f - validation and exception handling

- **Validate at the boundary:** DTOs use `@NotBlank`, `@Size`, `@NotNull`, and numeric constraints. This prevents malformed or incomplete request data from entering business logic.
- **Validate business semantics in the service:** a syntactically valid `courseId` is not enough. The service verifies faculty-course ownership and student-course enrolment before a write.
- **Use explicit HTTP statuses:** 400 for invalid input, 401 for unauthenticated/invalid identity, 403 for insufficient role, 404 for unavailable resources, and 409 for an existing student who is not enrolled. These expected failures do not become HTTP 500.
- **Centralize API errors:** `GlobalExceptionHandler` converts validation, malformed JSON, access and known business exceptions to a stable JSON response (`status`, `error`, `message`, `timestamp`, `path`).
- **Keep group grading atomic:** validate the full request before writes and save within `@Transactional`. If any row is invalid, the service throws before commit; a database failure also causes the transaction to roll back.
- **Enforce rules on the server:** UI disabled states improve usability, but the backend independently validates every mark and permission. Direct `curl` requests cannot bypass the rules.
- **Avoid information leaks:** a faculty member requesting another faculty's course receives 404 rather than confirmation that the course exists.

## 7. Database design deliverable (single PDF in report)

The source ER diagram contains many ERP modules. This submission deliberately selects only the entities required for 3.3:

- `Employees` (faculty login/profile rows)
- `Courses`
- `Faculty_Courses` (faculty-course teaching assignment)
- `Students`
- `Student_Courses` (course enrolment)
- `Grades`

The local JPA physical mapping uses `employees`, `courses`, `faculty_courses`, `students`, `student_courses`, and `grades`. `employees.id` is a technical surrogate primary key while `employee_id` remains the unique business identifier. The supplied ERD's `Student_Courses` to `Grades` 1-to-0/1 relationship is represented by a unique `grades.enrollment_id` foreign key. This direction avoids a circular foreign-key dependency while preserving the same cardinality.

### Deliverable 2a - conceptual design

`design/3_3_class_diagram.png` and the UML source `design/3_3_class_diagram.puml` show the relevant domain classes and associations only. No fee, timetable, HR, hostel, alumni, or placement classes are included.

### Deliverable 2b - logical OR mapping

`design/3_3_relational_schema.png` and its source file show the relational tables, primary keys, foreign keys, unique constraints, and cardinalities.

### Deliverable 2c - implementation SQL

The following MySQL 8.0+ scripts are included under `database/`:

1. `create_3_3_tables.sql` - table creation.
2. `alter_3_3_constraints.sql` - foreign keys, checks, and indexes.
3. `insert_3_3_demo_data.sql` - focused demo records (includes the supplied Normal User email).

Run once in a fresh MySQL database:

```bash
mysql -u root -p -e "CREATE DATABASE academic_erp_33 CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;"
mysql -u root -p academic_erp_33 < database/create_3_3_tables.sql
mysql -u root -p academic_erp_33 < database/alter_3_3_constraints.sql
mysql -u root -p academic_erp_33 < database/insert_3_3_demo_data.sql
```

The default local app uses H2 so no external database is required for the IntelliJ/VS Code demo. The MySQL scripts are the database implementation deliverable and document the corresponding relational schema.

## 8. API summary

All endpoints except local login and OAuth code exchange require a bearer token.

| Method | Endpoint | Access | Purpose |
|---|---|---|---|
| GET | `/oauth2/authorization/google` | Public | Start Google OAuth login |
| POST | `/api/auth/login` | Public, development fallback | Local demo faculty login |
| POST | `/api/auth/oauth/exchange` | Public, one-time code | Exchange OAuth code for bearer token |
| GET | `/api/auth/me` | Authenticated | Current user and role |
| POST | `/api/auth/logout` | Authenticated | Revoke bearer token |
| GET | `/api/faculty/courses` | NORMAL_USER | List taught courses |
| GET | `/api/faculty/courses/{courseId}/students` | NORMAL_USER | List enrolled students and grades |
| PUT | `/api/faculty/courses/{courseId}/students/{studentId}/grade` | NORMAL_USER | Save one grade |
| PUT | `/api/faculty/courses/{courseId}/grades/bulk` | NORMAL_USER | Save a group of grades atomically |
| GET | `/api/admin/summary` | ADMIN | Read-only module overview |

## 9. Automated and manual testing

Start the backend, then use another terminal from the project root:

```bash
python3 scripts/smoke_test.py
```

The script uses Python's standard library. It checks empty/invalid login, missing token, faculty course filtering, roster filtering, invalid marks, boundary marks, individual update, empty/duplicate/invalid group submissions, rollback behavior, and faculty course-ownership checks. It also verifies that a Faculty token cannot access `/api/admin/summary` (expected 403).

### OAuth/RBAC manual test for the viva

- Use the faculty email and show that `/api/auth/me` returns `role: NORMAL_USER` and the gradebook opens.
- Use the different Admin email and show that `/api/auth/me` returns `role: ADMIN` and the Admin summary opens.
- While logged in as Admin, call `/api/faculty/courses` using that token; expect 403.
- While logged in as Faculty, call `/api/admin/summary`; expect 403.
- Use an unconfigured third Google account; expect the application to deny login.

## 10. Deliverable 3 - individual demo/viva checklist

1. **Normal flow:** Google login as Faculty -> assigned course list -> select CSE301 -> roster -> save one mark -> select multiple students -> bulk grade -> refresh -> verify saved marks.
2. **Exception flow:** submit blank/invalid marks, attempt 101 or -1, use 3 decimal places, submit a group with a duplicate student, and attempt grading on a course not assigned to the faculty. Explain the returned HTTP status and message.
3. **OAuth/RBAC:** demonstrate the separate Faculty and Admin Google accounts and show the 403 role restrictions.
4. **Where to change the software:**
   - Change endpoints/request-response JSON: `backend/.../controller/` and `backend/.../dto/`.
   - Change business rules (marks range, batch limit, course ownership): `backend/.../service/FacultyGradingService.java`.
   - Change Google email-to-role mapping: `backend/.../oauth/GoogleOAuthLoginSuccessHandler.java` and the `ERP_*_EMAIL` environment variables.
   - Change role/endpoint authorization: `backend/.../config/SecurityConfig.java`.
   - Change database entities/relationships: `backend/.../entity/` and `backend/.../repository/`.
   - Change database scripts: `database/`.
   - Change grading UI and state: `frontend/src/App.jsx`.
   - Change API transport/proxy: `frontend/src/services/api.js` and `frontend/vite.config.js`.
   - Change layout/theme: `frontend/src/styles.css`.
   - Change demo data: `backend/.../config/DemoDataInitializer.java` and `database/insert_3_3_demo_data.sql`.

## 11. Important implementation notes

- The bearer-token registry is in memory for a single-instance college mini-project demo. Restarting Spring Boot invalidates existing sessions; users sign in again. Persistent application data is stored in H2.
- OAuth role mapping is based on backend configuration, never on a browser-supplied role claim.
- The Admin role is read-only for this grading module. Grade entry remains a faculty-only operation so the grade record is attributable to the assigned faculty.
- Use HTTPS, persistent distributed sessions/token storage, secret management, and an identity lifecycle process before production deployment.
- If you are upgrading an earlier 3.3 ZIP, back up and remove `backend/data/academic_erp.mv.db` once because the physical table names were aligned to the supplied ERD (`employees`, `faculty_courses`, `student_courses`). On the next start, demo data is re-created idempotently. Do not delete this file while the backend is running.

## 12. Project structure

```text
academic-erp-3-3/
├── backend/
│   ├── .env.example
│   ├── pom.xml
│   └── src/main/
│       ├── java/com/academic/erp/
│       │   ├── config/       # Security, CORS, idempotent demo data
│       │   ├── controller/   # Auth, faculty grading, Admin summary
│       │   ├── dto/          # Validated input/output contracts
│       │   ├── entity/       # Employee/faculty, course, student, enrolment, grade
│       │   ├── exception/    # Central API exception mapping
│       │   ├── oauth/        # Google success handler and one-time code exchange
│       │   ├── repository/   # Spring Data JPA repositories
│       │   ├── security/     # RBAC principal and API bearer-token filter
│       │   └── service/      # Authentication and grading rules
│       └── resources/application.yml
├── frontend/
│   ├── package.json
│   ├── vite.config.js
│   └── src/                  # React gradebook, Google login, Admin view, CSS
├── database/                 # create / alter / insert SQL scripts
├── design/                   # Class diagram and relational schema sources/images
├── scripts/smoke_test.py
└── README.md
```
