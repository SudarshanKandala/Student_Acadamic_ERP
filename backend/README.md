# Academic ERP – Use Case 3.3 Backend

This backend implements Faculty Grade Students (use case 3.3) using Spring Boot, Spring Security Google OAuth2, server-issued bearer tokens, Spring Data JPA, and the MySQL schema in `../database/`.

## Requirements

- JDK 17 or newer
- Maven 3.9 or newer (or IntelliJ's bundled Maven)
- MySQL 8.0.16 or newer
- A Google OAuth 2.0 Web application client for live Google sign-in

## Configure

Copy `.env.example` to `.env` in this `backend/` directory and fill in the real values:

```bash
cp .env.example .env
```

`application.yml` imports `./.env` as a properties file. Run the application with the backend directory as its working directory. The `.env` file is ignored by Git and must never be committed.

Required values:

- `DB_PASSWORD`: password for `DB_USERNAME`
- `GOOGLE_CLIENT_ID` and `GOOGLE_CLIENT_SECRET`: Google OAuth Web client credentials
- `ERP_FACULTY_EMAIL`: must match the email on the active `employees` row for the faculty account
- `ERP_ADMIN_EMAIL`: a different Google account used for the Admin role

The Google redirect URI must be registered in Google Cloud Console exactly as:

`http://localhost:8080/login/oauth2/code/google`

## Database

Create the MySQL database and execute the three SQL scripts in `../database/` once, in this order:

1. `create_3_3_tables.sql`
2. `alter_3_3_constraints.sql`
3. `insert_3_3_demo_data.sql`

The application uses `ddl-auto: validate`; it will validate the existing schema and will not create or modify tables. The MySQL connection defaults to `127.0.0.1:3306/academic_erp` and user `sudarshank`, which can be overridden using `DB_URL` and `DB_USERNAME`.

## Run

From this directory:

```bash
mvn clean test
mvn spring-boot:run
```

Or open this `backend/` directory in IntelliJ, create an Application run configuration for `com.academic.erp.AcademicErpApplication`, and set the working directory to this directory. The `.env` file is then imported by Spring Boot automatically.

## Authentication design

Google OAuth uses a short-lived HTTP session only for the OAuth state/callback flow. On successful Google sign-in, the backend redirects the browser to the frontend with a short-lived, one-time exchange code. The frontend posts that code to `POST /api/auth/oauth/exchange` and receives an application bearer token.

Every `/api/**` request clears any session-derived OAuth2 principal and authenticates only from the application bearer token. The filter is registered only in the Spring Security chain, not as a duplicate servlet-container filter. This prevents an OAuth2User from being mistaken for `ApplicationUserPrincipal` on `/api/auth/me`.

Roles are assigned server-side from the allow-listed verified Google email:

- `ERP_FACULTY_EMAIL` → `NORMAL_USER` (must match an active employee)
- `ERP_ADMIN_EMAIL` → `ADMIN`

Faculty grading endpoints require `ROLE_NORMAL_USER`; the read-only Admin summary requires `ROLE_ADMIN`.

## API smoke tests

The unit tests include regression coverage for the OAuth-session/bearer-token principal collision:

```bash
mvn test
```

With the application running, use the project's root `scripts/smoke_test.py` after configuring the test credentials described in the root README.

## Notes

- In-memory bearer sessions and one-time OAuth exchange codes are intended for the single-instance local academic demonstration. Restarting the backend invalidates issued application tokens.
- Do not share or commit MySQL passwords, Google client secrets, or bearer tokens. Rotate any Google client secret that has been exposed.

## Authentication regression fix

The API bearer-token filter intentionally clears any session-derived OAuth2 authentication for `/api/**` requests and then authenticates only a valid application bearer token. This is required because a Google `OAuth2User` stored in the browser session is not the same type as `ApplicationUserPrincipal`. The filter's servlet-container registration is disabled so it runs exactly once inside the Spring Security filter chain.

After replacing the backend and restarting it, clear the old browser token once (the token store is in memory and was reset by the restart):

```javascript
sessionStorage.removeItem('academic-erp-faculty-token');
location.reload();
```

Then sign in again through Google. Expected behavior:

- Valid app bearer token: `/api/auth/me` returns HTTP 200 with the application account and role.
- Missing, expired, or invalid token: protected API routes return HTTP 401.
- Admin token on faculty grading routes: HTTP 403.
- Faculty token on Admin routes: HTTP 403.
- Google OAuth callback paths continue to use the short-lived HTTP session for OAuth state validation.
