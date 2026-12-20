---
applyTo: "**/*.java"
---

- Use `{{BASE_PACKAGE}}` as the root package.
- Keep `{{SERVICE_NAME}}-core` framework-independent: no Spring, JPA, web, or database dependencies.
- Put public DTO, event, and error contracts in `{{SERVICE_NAME}}-api`.
- Put domain types, use cases, and ports in core; do not expose persistence entities as API contracts.
- Put database entities, repositories, migrations, and external-system adapters in `{{SERVICE_NAME}}-infrastructure`.
- Put the application entry point, controllers, configuration, and dependency wiring in `{{SERVICE_NAME}}`.
- Keep dependencies directed inward; infrastructure implements core ports and the application module composes the system.
- Prefer constructor injection, immutable request/response records, and explicit validation at external boundaries.
- Use JSpecify nullness annotations consistently.
