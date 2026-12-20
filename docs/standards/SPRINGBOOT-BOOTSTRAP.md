# Spring Boot Enterprise Bootstrap & Engineering Standard

Use this standard when initializing or changing a Spring Boot service. Keep project-specific choices in the repository's root Copilot instructions and scoped `.github/instructions/` files.

For a copy-ready, placeholder-based multi-module Copilot instruction set and directory layout, see [the Spring Boot Copilot template](copilot-template/README.md).

## 0. Pre-scaffold intake

When asked to initialize, split, or scaffold a service, do not create project files until the user has chosen:

1. Service name and Java base package.
2. Build tool: Gradle Kotlin DSL or Maven.
3. Architecture: multi-module Clean/Hexagonal or package-by-feature modular monolith.
4. Database and migration tool: PostgreSQL, SQL Server, MySQL, or none; Liquibase, Flyway, or none.
5. Java LTS version: Java 25 (default), 21, or 17.

Ask questions one at a time and wait for answers. Confirm any unclear choices before scaffolding.

## 1. Scoped instruction files

After intake and before application code, split the selected rules into:

1. `.github/copilot-instructions.md`: a short project summary, non-negotiable rules, and links to scoped instructions.
2. `.github/instructions/build-and-dependencies.instructions.md`, scoped to `**/pom.xml,**/*.gradle.kts,**/libs.versions.toml,**/gradle-wrapper.properties`.
3. `.github/instructions/architecture-and-coding.instructions.md`, scoped to `**/*.java`.
4. `.github/instructions/testing-and-ops.instructions.md`, scoped to `**/src/test/**,**/db/**,**/.github/workflows/**`.

Include only the selected build tool and architecture in their corresponding files. Keep this standard archived at `docs/standards/SPRINGBOOT-BOOTSTRAP.md` unless the user asks otherwise.

## 2. Runtime and dependency governance

### Baseline

- Use Spring Boot `4.2.1` and its managed Spring Framework, Jakarta EE, servlet container, and library versions. Do not mix Boot major versions or override managed versions without a verified compatibility reason.
- Use Tomcat 11 or Jetty 12.1. Do not add Undertow.
- If Spring Cloud is required, use the compatible `2026.0.x` release train and verify compatibility before adding it.
- For Boot 4 tests, use `@MockitoBean` and `@MockitoSpyBean`, not removed `@MockBean` or `@SpyBean`.
- Use Boot 4 modular starters such as `spring-boot-starter-webmvc`, `spring-boot-starter-data-jpa`, and `spring-boot-starter-liquibase` or `spring-boot-starter-flyway`.
- Let the Boot BOM manage Jackson. Do not manually combine incompatible Jackson 2 and Jackson 3 dependencies.
- Use JSpecify nullness annotations (`@NullMarked`, `@Nullable`) consistently.

### Gradle Kotlin DSL

- Always include the Gradle Wrapper. Pin all plugin and library versions in `gradle/libs.versions.toml`; do not hardcode versions in module build files.
- Select a wrapper version compatible with the chosen Java runtime. **Java 25 requires Gradle 9.1.0 or later to run Gradle and to use Java 25 toolchains.** Prefer a current supported Gradle 9.x release and verify against the official compatibility matrix: <https://docs.gradle.org/current/userguide/compatibility.html>.
- Import the Spring Boot dependency BOM or use Boot's dependency management plugin consistently across modules.
- Use `./gradlew check` for project verification. In a multi-module project, resolve a module's runtime dependencies with `./gradlew :<application-module>:dependencies --configuration runtimeClasspath`; the root `base` project does not have a `runtimeClasspath`.
- Avoid adding dependencies before verifying coordinates and compatibility with the chosen Boot release.

### Maven

- Always include Maven Wrapper (Maven 3.9+).
- Inherit from `spring-boot-starter-parent` or import `spring-boot-dependencies` in root dependency management. Keep non-Boot versions in root properties or dependency management; child POMs must not specify dependency versions.
- Configure root `maven-enforcer-plugin` rules for dependency convergence, Java/Maven versions, and duplicate dependency versions.
- Verify with `./mvnw enforcer:enforce dependency:tree` and `./mvnw verify`.

## 3. Architecture and naming

### Multi-module Clean/Hexagonal

Use dependency direction deliberately:

- `api`: public request/response DTOs, event contracts, and error codes; no implementation details.
- `core`: domain models, ports, and use cases; no Spring, persistence, or web dependencies.
- `infrastructure`: persistence, migrations, messaging, external clients, and adapters; depends inward on core.
- Application module: composition root, controllers, security, configuration, and application-level tests; wires the other modules together.

Name the executable application module after the service itself. Do **not** append another `-app` when the service name already ends in `-app`. For example, `task-flow-app` is the executable module, with sibling modules `task-flow-app-api`, `task-flow-app-core`, and `task-flow-app-infrastructure`—never `task-flow-app-app`.

Example:

```text
<repository>/
├── .github/
│   ├── copilot-instructions.md
│   ├── instructions/
│   └── workflows/ci.yml
├── docs/standards/
├── <service-name>-api/
├── <service-name>-core/
├── <service-name>-infrastructure/
├── <service-name>/                  # executable application module
├── gradle/libs.versions.toml        # Gradle projects
├── settings.gradle.kts
└── README.md
```

For names where a service name is not suitable as a module name, choose a concise application-module name such as `app`; do not duplicate a suffix.

### Modular monolith

Use one application module and package by feature. Keep feature APIs explicit, minimize cross-feature access, and enforce boundaries with Spring Modulith verification tests. Do not create empty module layers without a real boundary or responsibility.

## 4. Coding, API, and data standards

- Use constructor injection, small cohesive types, and immutable request/response records where appropriate.
- Keep transport and persistence models out of the domain. Map at module boundaries.
- Validate external input with Jakarta Bean Validation and return consistent, documented error responses.
- Use explicit database constraints and versioned Liquibase YAML or Flyway migrations. Do not rely on Hibernate schema generation to modify deployed databases; use `ddl-auto: validate` or an equivalent safe mode.
- Store timestamps with an explicit time-zone/offset strategy; use UTC for persisted instants.
- Keep configuration externalized. Never commit credentials, private keys, or populated `.env` files.
- For local SQL Server development, a profile may use `trustServerCertificate=true` with a local-only connection. Production must validate the server certificate; never carry the local trust bypass into production configuration.
- `.env` files are not automatically loaded by Spring Boot. Configure an IDE EnvFile integration or export variables in the launching shell. Document the required profile and variable names.
- For REST APIs, add OpenAPI documentation when requested or required. Verify the library supports the selected Spring Boot version. For Spring Boot 4, Springdoc 3.x supports Scalar; pin its version in the version catalog. Scalar is served at `/scalar` and the OpenAPI JSON at `/v3/api-docs` by default.

## 5. Testing, security, and operations

- Put unit tests with the module owning the behavior. Use focused tests for introduced behavior and edge cases.
- Use Testcontainers for database integration tests; do not make ordinary unit tests require a developer's local database.
- Add ArchUnit tests for Clean/Hexagonal dependency rules. For modular monoliths, add Modulith boundary verification tests.
- Keep secrets out of source, logs, test reports, and CI output. Use environment or secret-manager injection.
- Apply least privilege to database identities. Keep local-only TLS settings out of production profiles.
- Add health/readiness endpoints and structured, appropriately redacted logging. Expose only necessary actuator endpoints.
- CI should set up the selected Java LTS and run the wrapper's `check` (Gradle) or `verify` (Maven) task on pushes and pull requests.
- Run the smallest relevant test during iteration, then the project verification task before completion.
