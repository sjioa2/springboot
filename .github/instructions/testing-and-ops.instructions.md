---
applyTo: "**/src/test/**,**/db/**,**/.github/workflows/**"
---

- Use JUnit 6 with Spring Boot 4 test starter modules.
- Use `@MockitoBean` and `@MockitoSpyBean`, never removed `@MockBean` or `@SpyBean`.
- Use Testcontainers for SQL Server integration tests.
- Keep unit tests inside the module that owns the behavior.
- Add ArchUnit tests for module dependency boundaries and no-Spring rules in core.
- Liquibase YAML changesets are under `task-flow-app/src/main/resources/db/changelog`.
- Run `./gradlew check` before completion and `./gradlew test` for module-focused feedback.
- CI must compile with Java 25 and run `./gradlew check`.
