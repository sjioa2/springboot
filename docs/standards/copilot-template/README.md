# Spring Boot Copilot Template

Copy this template into a new Spring Boot repository to start with the same multi-module layout and scoped Copilot guidance as this project. The files are examples under `docs/standards`; they are not active Copilot instructions until copied into the new repository's `.github/` directory.

## Replace these placeholders

| Placeholder | Example | Meaning |
|---|---|---|
| `{{SERVICE_NAME}}` | `task-flow-app` | Service and executable application-module name, in kebab-case |
| `{{BASE_PACKAGE}}` | `com.example.taskflow` | Root Java package |
| `{{JAVA_VERSION}}` | `25` | Selected Java LTS version |
| `{{SPRING_BOOT_VERSION}}` | `4.2.1` | Spring Boot version |
| `{{GRADLE_VERSION}}` | `9.9.4` | Wrapper version, compatible with the selected Java runtime |
| `{{DATABASE}}` | `SQL Server` | Selected database or `none` |
| `{{MIGRATION_TOOL}}` | `Liquibase` | Selected migration tool or `none` |

Replace every placeholder in the copied files, then remove instructions for choices the new service does not use. Verify Java/Gradle and library compatibility instead of blindly retaining example versions.

## Suggested project layout

```text
<repository>/
├── .github/
│   ├── copilot-instructions.md
│   ├── instructions/
│   │   ├── architecture-and-coding.instructions.md
│   │   ├── build-and-dependencies.instructions.md
│   │   └── testing-and-ops.instructions.md
│   └── workflows/
├── docs/
│   ├── architecture/
│   └── standards/
├── gradle/
│   └── libs.versions.toml
├── {{SERVICE_NAME}}-api/
├── {{SERVICE_NAME}}-core/
├── {{SERVICE_NAME}}-infrastructure/
├── {{SERVICE_NAME}}/                 # Executable application module
├── build.gradle.kts
├── settings.gradle.kts
└── README.md
```

The application module uses the service name directly. For a service called `task-flow-app`, name the executable module `task-flow-app`, not `task-flow-app-app`.

## Install

1. Copy `.github/copilot-instructions.md` and `.github/instructions/` into the new repository's `.github/` directory.
2. Replace placeholders and select the applicable architecture, database, and migration rules.
3. Keep the new repository's root `.github/copilot-instructions.md` concise and specific to that project.
4. Add the wrapper, Gradle version catalog, CI, application configuration, and module build files for the selected stack.

For intake, compatibility, architecture, and implementation standards, see [SPRINGBOOT-BOOTSTRAP.md](../SPRINGBOOT-BOOTSTRAP.md).
