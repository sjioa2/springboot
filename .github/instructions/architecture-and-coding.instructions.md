---
applyTo: "**/*.java"
---

- Base package: `com.sjioa2.taskflow`.
- Keep `task-flow-app-core` independent of Spring and JPA APIs.
- Use ports and pure domain types in core; do not leak persistence entities into core contracts.
- Put DTO records, event records, and error contracts in `task-flow-app-api`.
- Put JPA entities, Liquibase configuration, repositories, mappers, and external clients in infrastructure.
- Put `@RestController` classes, Spring configuration, security, and application bootstrap in app.
- Use constructor injection and immutable records for transport data.
- Mark packages and public APIs with JSpecify `@NullMarked`; annotate genuinely nullable values with `@Nullable`.
- Prefer `OffsetDateTime` for timestamps and no-Jackson or JPA annotations in core/domain types.
