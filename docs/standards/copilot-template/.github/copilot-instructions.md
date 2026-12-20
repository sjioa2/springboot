# {{SERVICE_NAME}} Copilot Instructions

- Java {{JAVA_VERSION}}, Spring Boot {{SPRING_BOOT_VERSION}}, Gradle {{GRADLE_VERSION}} Kotlin DSL.
- Database: {{DATABASE}}; migrations: {{MIGRATION_TOOL}}.
- Base package: `{{BASE_PACKAGE}}`.
- Architecture: multi-module Clean/Hexagonal with `{{SERVICE_NAME}}-api`, `{{SERVICE_NAME}}-core`, `{{SERVICE_NAME}}-infrastructure`, and executable `{{SERVICE_NAME}}`.
- Centralize dependency and plugin versions in `gradle/libs.versions.toml`.
- Keep domain logic independent of Spring, persistence, and web frameworks.
- Do not commit credentials or populated environment files.

Follow the scoped instructions:
- [Build and dependencies](instructions/build-and-dependencies.instructions.md)
- [Architecture and coding](instructions/architecture-and-coding.instructions.md)
- [Testing and operations](instructions/testing-and-ops.instructions.md)
