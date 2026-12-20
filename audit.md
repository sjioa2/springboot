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
