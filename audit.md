# Change Audit

All timestamps use local time with the UTC offset shown. Record implementation, configuration, and documentation changes here; do not include credentials or other secrets.

## 2026-12-21

- **01:23 +05:30** — Scaffolded the Java 25/Spring Boot 4.2.1 Gradle multi-module project with SQL Server, Liquibase, CI, and scoped Copilot instructions.
- **01:30 +05:30** — Updated the Gradle wrapper to 9.9.4 for Java 25 compatibility, fixed module naming to use `task-flow-app` (not `task-flow-app-app`), and verified `check`.
- **01:55 +05:30** — Configured the local Spring profile to use `DB_LOCAL_*` settings from `.env`; verified SQL Server connection and Liquibase startup.
- **02:01 +05:30** — Added Springdoc Scalar/OpenAPI support and verified `/scalar` and `/v3/api-docs`.
- **02:04 +05:30** — Expanded the README with local setup, profile, Scalar, migration, and troubleshooting instructions.
- **02:07 +05:30** — Completed the archived Spring Boot bootstrap standard, including Java/Gradle compatibility and generic module naming guidance.
- **02:10 +05:30** — Added a reusable placeholder-based Copilot template and linked it from the README and bootstrap standard.
- **02:11 +05:30** — Extended `.gitignore` for generated files and local environment files while allowing example env files.
- **02:29 +05:30** — Implemented user CRUD across API, core, infrastructure, and application modules, including validation, duplicate handling, PBKDF2 password hashing, and focused unit tests.
- **02:38 +05:30** — Added valid Scalar examples for creating and updating a sample developer; documented how to use the returned user UUID.
- **02:42 +05:30** — Labeled the generated Scalar/OpenAPI group `User`.
- **02:45 +05:30** — Added the generic `ApiResponse<T>` success envelope and updated user endpoints and README.
- **02:48 +05:30** — Refined nullable generic handling for empty success responses; verified `clean check` and live response envelopes. No Sonar/lint task is configured in the project.
- **02:53 +05:30** — Added this audit log and a repository instruction to keep it updated.

## Ongoing audit rule

For each future code, configuration, or documentation change, append an entry with the local ISO-8601 timestamp and UTC offset, a brief summary, and relevant verification results. Never record secrets.

## 2026-12-28

- **00:01 +05:30** — Implemented email-based login, bearer-token logout and API protection, five-minute sliding session expiration, consistent 401 errors, and no-store auth responses. Added focused core, session-store, and MVC security tests; documented API usage and the single-instance limitation.
- **Verification:** `.\gradlew.bat check` and `git diff --check` passed.
- **Audit note:** Sessions use process-local memory and will not work reliably across multiple instances or survive restarts; use shared storage such as Redis before scaling out.
- **Remaining controls:** The user model has no separate username or defined account-status values, so the `username` field currently accepts email only and login does not enforce disabled-account semantics. Add public-login rate limiting before internet-facing deployment.

## 2026-12-28

- **00:57 +05:30** — Added super-administrator account provisioning to the TaskFlow UI. The form validates email, display name, an API-compliant initial password, and an explicitly entered status code; supports a primary role plus additional roles; submits to the existing protected `POST /api/users`; and adds successful accounts to the user list. Updated UI and API setup guidance, including secure initial-password delivery and first-super-admin bootstrapping.
- **Verification:** `pnpm lint`, `pnpm exec tsc --noEmit`, `pnpm build`, and `git diff --check` passed. The local admin route returned HTTP 200. Authenticated browser submission and live API/database integration were not verified.

## 2026-12-28

- **01:42 +05:30** — Added a numbered authentication sequence guide with Mermaid source and an SVG image under `docs/diagrams/`, covering login, protected requests, authorization failures, inactivity expiry, and logout. Linked the guide from `README.md`.
- **Verification:** SVG parsed successfully as XML and `git diff --check` passed; no application code or dependencies changed.

## 2026-12-30

- **18:38 +05:30** — Removed the unused import in `AuthTokenFilter` (likely Sonar `java:S1128`) and changed an unused catch parameter to Java's unnamed variable form.
- **Verification:** IntelliJ file analysis reported no errors; Gradle project build passed. No SonarQube scanner or findings report is configured in the repository.

- **18:47 +05:30** — Removed the unnecessary `ServletException` declaration and marked the application root package with JSpecify `@NullMarked`.
- **Verification:** `.\gradlew.bat clean check --warning-mode all` passed.

- **19:24 +05:30** — Cleaned project-wide Java formatting and imports; resolved IDE warnings around nullable inputs, JPA hydration, repository test nullness, redundant code, and exception tests. Configured Mockito as a test JVM agent and disabled class-data sharing for test processes to eliminate JVM test warnings.
- **Verification:** IDE inspections reported no Java warnings; `.\gradlew.bat clean check --warning-mode all` and `git diff --check` passed.

- **19:29 +05:30** — Added periodic cleanup for expired in-memory authentication sessions to prevent abandoned sessions from accumulating, with a focused cleanup test; configured the user-list query to fetch roles together and avoid per-user collection loads.
- **Verification:** `.\gradlew.bat clean check --warning-mode all` and `git diff --check` passed.

- **2026-12-30T21:23:37+05:30** — Removed the single-role field from user requests, responses, domain, persistence, and examples; made non-empty supported role collections required, retained normalized role assignments, and added a Liquibase migration to drop the legacy column. Updated API documentation and multi-role authorization/validation tests.
- **Verification:** `.\gradlew.bat check`, `git diff --check`, and YAML parsing for the API and Liquibase files passed. The migration was not executed against a live SQL Server database.

- **22:57 +05:30** — Added an idempotent application-startup initializer that creates the `system@taskflow.com` super administrator only when the user table is empty, aligns default Hibernate/Liquibase schemas to `task_flow`, and enables bootstrap by default with production authorization retained. Documented that bootstrap requires an operator-provided secret; no predictable default password is stored.
- **Verification:** Bootstrap initializer tests, IDE inspections, `.\gradlew.bat clean check --warning-mode all`, and `git diff --check` passed.

- **23:20 +05:30** — Added the authenticated first-login password-change request and its OpenAPI operation/schema to the Insomnia collection.
- **Verification:** Insomnia YAML parsed successfully; request URL and OpenAPI operation were asserted; `git diff --check` passed.

- **23:22 +05:30** — Corrected an extra closing bracket in the Insomnia Update user JSON body.
- **Verification:** YAML parsed; every Insomnia request body passed JSON parsing; OpenAPI path check and `git diff --check` passed.

- **23:26 +05:30** — Inlined the password-change operation’s request/response schemas in the Insomnia file to avoid IDE false-positive `$ref` resolution warnings against the outer collection root.
- **Verification:** YAML, all request JSON bodies, and all remaining OpenAPI references validated; `git diff --check` passed.

## 2026-12-30

- **2026-12-30T23:56:54+05:30** — Corrected the authentication sequence guide and SVG to match Spring MVC validation, dummy PBKDF2 checks, missing/invalid-token 401 handling, deleted-user invalidation, forced-password-change restrictions, and all supported roles; numbered the visual guide consistently from 1–20.
- **Verification:** SVG parsed as XML, Markdown steps validated as sequential 1–20, and `git diff --check` passed. Mermaid CLI was not available for a render check.

## 2026-12-31

- **2026-12-31T00:09:04+05:30** — Mapped the super-admin bootstrap environment settings into Liquibase changelog parameters and aligned the base JPA/Liquibase schema fallback with the `task_flow` schema used by all migrations.
- **Verification:** Reviewed the Spring profile overrides and changelog preconditions against the mapped parameter names; `git diff --check` passed. No tests or build were run during this scan.
- **2026-12-31T00:16:18+05:30** — Reused the configured `Clock` for user services, centralized auth request-path extraction, and replaced repeated `Optional.get()` calls with one checked user value.
- **Verification:** `git diff --check` passed. No tests or build were run during this coding-standard review.
- **2026-12-31T00:18:51+05:30** — Removed the unused ArchUnit version-catalog entry; no module or test source referenced it.
- **Verification:** `git diff --check` passed. No tests or build were run during this coding-standard review.
- **2026-12-31T00:22:42+05:30** — Removed the unreferenced root `create_users.sql` schema snapshot because Liquibase is the application’s versioned schema source.
- **Verification:** Confirmed the file had no repository references and compared it with the Liquibase changesets; `git diff --check` passed. No tests or build were run.
