# task-flow-app

Spring Boot 4.2.1 multi-module Gradle service for task-flow operations.

## Modules

- `task-flow-app-api`: public DTO, event, and error contracts
- `task-flow-app-core`: framework-independent domain and ports
- `task-flow-app-infrastructure`: SQL Server, JPA, Liquibase, and adapters
- `task-flow-app`: Spring application, REST API, configuration, and tests

## Requirements

- Java 25
- SQL Server 2022 or compatible
- Gradle wrapper (included)
- IntelliJ EnvFile plugin for automatic `.env` loading, or a shell that exports environment variables

## Local SQL Server configuration

Create a `.env` file in the repository root:

```dotenv
# local DB
DB_LOCAL_URL=jdbc:sqlserver://localhost:1433;databaseName=task_flow_db;encrypt=true;trustServerCertificate=true
DB_LOCAL_HOST=localhost
DB_LOCAL_NAME=task_flow_db
DB_LOCAL_USER=taskflowuser
DB_LOCAL_PASSWORD=<password>
DB_LOCAL_SCHEMA=task_flow
```

The `.env` file is ignored by Git. Replace the example password with a local SQL Server password.

## Run locally

The local profile reads the `DB_LOCAL_*` properties. In IntelliJ:

1. Open **Run > Edit Configurations**.
2. Select the `TaskFlowApplication` Spring Boot configuration.
3. Set **Active profiles** to `local`.
4. Enable the EnvFile plugin and add the repository `.env` file.
5. Run `TaskFlowApplication`.

Without IntelliJ, load the variables from PowerShell and run:

```powershell
Get-Content -LiteralPath ".env" | ForEach-Object {
    if ($_ -and -not $_.StartsWith("#")) {
        $name, $value = $_.Split("=", 2)
        Set-Item -Path "Env:$name" -Value $value
    }
}
.\gradlew.bat :task-flow-app:bootRun --args="--spring.profiles.active=local"
```

The application starts on port `8080`.

## API documentation

After the application starts:

- Scalar API reference: http://localhost:8080/scalar
- OpenAPI JSON: http://localhost:8080/v3/api-docs
- OpenAPI YAML: http://localhost:8080/v3/api-docs.yaml
- Health: http://localhost:8080/actuator/health

Scalar is enabled by the `springdoc-openapi-starter-webmvc-scalar` dependency. The OpenAPI endpoint documents the controllers registered in the application.

### Insomnia

The Insomnia 11+ collection, requests, and OpenAPI definition are in [`Task Flow API.yaml`](Task%20Flow%20API.yaml) at the repository root. Insomnia Git Sync recognizes this current YAML format directly. Select the `Base Environment`, set `token` to the value returned by the Login request, and set `user_id` to a UUID returned by the API. Login credentials can be changed in the Login request body. Do not commit real passwords or bearer tokens.

The workspace includes requests for authentication/profile operations and user management. User-management requests require an account with the appropriate administrative permissions.

### User API

The user resource is available at `/api/users`:

| Method | Path | Purpose |
|---|---|---|
| `GET` | `/api/users` | List users |
| `GET` | `/api/users/{id}` | Get a user by UUID |
| `POST` | `/api/users` | Create a user |
| `PUT` | `/api/users/{id}` | Update a user; an omitted `password` leaves the existing password unchanged |
| `DELETE` | `/api/users/{id}` | Delete a user |

Creation requires `email`, `password` (12–128 characters), `displayName`, `status`, and a non-empty `roles` array. Update requests also require a non-empty `roles` array. Supported role names are `SUPER_ADMIN`, `ADMIN`, `DEVELOPER`, and `END_USER`; each user may have one or more roles. Optional preferences default to UTC, `en-US`, `system`, and enabled notifications. Passwords are PBKDF2-hashed and never included in API responses. Duplicate emails return `409`; unknown user IDs return `404`.

```json
{
  "email": "developer@example.com",
  "password": "replace-with-a-12-char-password",
  "displayName": "Developer",
  "status": 1,
  "roles": ["DEVELOPER", "END_USER"]
}
```

Successful user API responses use the generic envelope `{ "success": true, "message": "...", "data": ... }`. Delete returns `200` with a success message and `data: null`; create returns `201` and a `Location` header.

Scalar provides a valid **Sample developer** request example for both create and update. Create the sample first with `POST /api/users`, then copy its returned `id` into the `PUT /api/users/{id}` path field. The update example omits `password`, so the current password is preserved.

### Authentication

All `/api/**` endpoints except `POST /api/auth/login` require a bearer token. Login accepts an email address in the `username` field:

```json
{
  "username": "developer@example.com",
  "password": "your-password"
}
```

`POST /api/auth/login` returns a token and `"expiresAfterInactivity": "5 minutes"`. Include the token in `Authorization: Bearer <token>` for API requests; each authenticated request refreshes the five-minute inactivity window. `POST /api/auth/logout` invalidates the current token. Invalid credentials, missing/invalid tokens, and expired sessions return `401`.

Sessions are held in process memory and are lost on restart. This store is suitable only for a single application instance; use shared storage such as Redis before deploying multiple instances. The service has no public registration endpoint. On startup, an empty user table is provisioned with the initial super administrator as described below. Client-side idle detection may improve the UI but does not replace server-side expiry.

`GET /api/auth/me` returns the authenticated user, including its `roles` array. `PUT /api/auth/me` updates only that user's profile preferences, and `POST /api/auth/me/onboarding` records profile setup completion. Existing integer role codes are migrated to named roles as `1=SUPER_ADMIN`, `2=ADMIN`, `3=DEVELOPER`, and `4=END_USER`; unknown legacy values become `END_USER`. The follow-up migration removes the obsolete integer column without changing the normalized `user_roles` assignments. Administrators and super administrators can list users; only super administrators can create, update, delete users, or assign roles. A user with multiple roles receives the combined authorities. Developer and end-user accounts cannot enumerate or inspect other users. Authorization is enforced by the API independently of UI route guards. The `/admin/users` UI lets super administrators create accounts with an explicitly entered status code and an initial password; deliver that password through a trusted secure channel. The first super-administrator account must be bootstrapped through a trusted administrative process because there is no public registration endpoint.

The current user model stores email but no separate username, so the `username` login field must contain an email address. User status is an untyped integer with no defined enabled/disabled semantics; login currently validates credentials but does not enforce account status. Define those semantics before adding distinct usernames or account lockout. Add rate limiting to the public login endpoint before exposing it to the internet.

### Initial super-administrator bootstrap

When `task_flow.users` is empty, the application creates `system@taskflow.com` (`Super Admin`, status `1`, `SUPER_ADMIN`) during startup and marks it as requiring a password change. Liquibase handles a fresh database; a startup initializer also checks on every application start, so an empty user table is repaired even when the bootstrap changeset has already been recorded. Hibernate and Liquibase use the `task_flow` schema; the current migrations target that schema explicitly, so create it in SQL Server before startup.

Before starting against an empty database, set `TASKFLOW_BOOTSTRAP_ADMIN_PASSWORD` to a unique, secret-managed password of 12–128 characters. For PowerShell, set `$env:TASKFLOW_BOOTSTRAP_ADMIN_PASSWORD` before running the app; in IntelliJ, use the run configuration's environment variables or EnvFile. Do not use a committed, shared, or predictable password. The requested literal `system@taskflow` is a known default and is intentionally not embedded in code or configuration. If the table is empty and no valid password is supplied, startup fails with a configuration message rather than silently leaving the application without an administrator. Bootstrap defaults enabled; set `TASKFLOW_BOOTSTRAP_ADMIN_ENABLED=false` after provisioning if the bootstrap should remain disabled. The `prod` profile additionally requires `TASKFLOW_BOOTSTRAP_ADMIN_PRODUCTION_AUTHORIZED=true` for a first-user creation.

Roles are represented by the `Role` enum and persisted in `user_roles`; there is no standalone roles catalog table. The existing role set (`SUPER_ADMIN`, `ADMIN`, `DEVELOPER`, `END_USER`) remains authoritative.

The bootstrapped account has `mustChangePassword=true`. Until it is changed, API access is limited to reading `/api/auth/me`, logging out, and `POST /api/auth/change-password` with `currentPassword` and a new 12–128 character `newPassword`. The response exposes only the boolean rotation requirement, never the password or hash.

## Authentication documentation

- [Numbered authentication sequence with Mermaid and SVG](docs/diagrams/authentication-sequence.md)

## Database migrations

Liquibase runs changesets automatically at startup:

- Master changelog: `task-flow-app/src/main/resources/db/changelog/db.changelog-master.yaml`
- Changesets: `task-flow-app/src/main/resources/db/changelog/changes/`

The local profile uses `task_flow` as the Liquibase and Hibernate schema. SQL Server must already contain the `task_flow_db` database and allow the `taskflowuser` login to access it.

## Build and verification

```powershell
.\gradlew.bat check
.\gradlew.bat :task-flow-app:dependencies --configuration runtimeClasspath
```

## Reuse as a Copilot template

The project-specific instructions are under `.github/`. For a generic, placeholder-based version of the multi-module layout and Copilot instructions, see [docs/standards/copilot-template](docs/standards/copilot-template/README.md).

## Local troubleshooting

- **Certificate error:** confirm `trustServerCertificate=true` for the local SQL Server URL.
- **Login failed:** verify `DB_LOCAL_USER`, `DB_LOCAL_PASSWORD`, and SQL Server authentication mode.
- **Unknown database:** verify `task_flow_db` exists.
- **Unknown schema:** verify the SQL Server login can access the `task_flow` schema.
- **Scalar does not load:** confirm the app is running and open `http://localhost:8080/scalar` after startup completes.