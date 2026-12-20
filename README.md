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
