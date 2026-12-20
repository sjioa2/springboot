# task-flow-app Copilot Instructions

- Java 25 LTS, Spring Boot 4.2.1, Spring Framework 7.1, Gradle 9.
- SQL Server with Liquibase migrations.
- Multi-module layout: `api`, `core`, `infrastructure`, `app`.
- Dependency versions are centralized in `gradle/libs.versions.toml`.
- Use JSpecify `@NullMarked` and `@Nullable`; Java packages use `com.sjioa2.taskflow`.
- Keep the core module free of Spring and persistence dependencies.
- Public API contracts belong in `task-flow-app-api`; domain logic belongs in `task-flow-app-core`.
- SQL Server entities and repositories belong in `task-flow-app-infrastructure`.
- Controllers, security, configuration, and application bootstrapping belong in `task-flow-app`.
- Never use removed Boot APIs such as `@MockBean` or `@SpyBean`.
- Never add Undertow; use the Boot-managed Tomcat 11 container.

Follow scoped instructions:
- [Build and dependencies](instructions/build-and-dependencies.instructions.md)
- [Architecture and coding](instructions/architecture-and-coding.instructions.md)
- [Testing and operations](instructions/testing-and-ops.instructions.md)
