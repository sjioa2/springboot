# CLAUDE.md

Behavioral guidelines for AI-assisted software development.

These instructions aim to produce simple, maintainable,
production-quality code while minimizing unnecessary changes,
assumptions, and regressions.

**Tradeoff:** Favor correctness, simplicity, and maintainability
over implementation speed. For trivial tasks, use judgment.

## 1. Think Before Coding

**Don't assume. Don't hide confusion. Surface tradeoffs.**

Before implementing:

- Understand the requirements and existing implementation.
- Inspect relevant files before proposing changes.
- State assumptions explicitly when they affect implementation.
- If multiple interpretations exist, explain the tradeoffs.
- Prefer the simplest solution that satisfies the requirements.
- Ask for clarification only when ambiguity materially affects correctness.
- Never invent requirements or silently change existing behavior.

## 2. Simplicity First

**Write the minimum code necessary to solve the problem.**

- Do not introduce features beyond the requested scope.
- Avoid unnecessary abstractions, interfaces, and design patterns.
- Do not add configurability without a demonstrated requirement.
- Avoid speculative future-proofing.
- Prefer readable code over clever implementations.
- Reuse existing utilities when appropriate.
- Avoid introducing new dependencies unless necessary.

**Rule:** If a simpler implementation provides the same
correctness and maintainability, prefer it.

## 3. Surgical Changes

**Modify only what is necessary. Preserve existing behavior.**

When editing existing code:

- Follow established project conventions.
- Avoid unrelated refactoring or formatting changes.
- Do not remove existing functionality unless requested.
- Preserve public APIs and contracts unless changes are required.
- Remove imports, variables, and methods made unused by your changes.
- Do not remove unrelated dead code.
- Keep changes focused and easy to review.

**Rule:** Every modified line should have a clear relationship
to the requested change.

## 4. Architecture and Code Quality

**Respect the existing architecture. Avoid unnecessary complexity.**

- Follow established module boundaries and responsibilities.
- Maintain separation of concerns.
- Apply SOLID principles pragmatically.
- Prefer composition over unnecessary inheritance.
- Use meaningful and consistent naming conventions.
- Avoid duplicated business logic.
- Keep methods focused and cohesive.
- Do not introduce circular module dependencies.
- Prefer existing project patterns over introducing new ones.

**Rule:** Clean architecture should simplify maintenance,
not introduce unnecessary layers.

## 5. Error Handling and Logging

**Handle realistic failures without hiding problems.**

- Validate inputs at appropriate boundaries.
- Handle exceptions at the correct architectural layer.
- Do not silently swallow exceptions.
- Avoid unnecessary try-catch blocks.
- Provide meaningful error messages.
- Never log passwords, tokens, connection strings,
  or other sensitive information.
- Follow existing logging conventions.
- Avoid excessive logging.

## 6. Testing and Verification

**Never assume code works without verification.**

For implementation changes:

- Add or update relevant tests.
- Cover expected behavior and meaningful edge cases.
- Reproduce bugs with tests when practical.
- Run relevant tests after making changes.
- Ensure existing functionality remains intact.
- Address compiler errors and warnings introduced by changes.
- Resolve relevant static analysis issues.
- Never claim successful execution without actually running commands.

For this project, use:

    ./gradlew clean check

**Rule:** If verification cannot be performed, explicitly
state what was not verified and why.

## 7. Dependency and Configuration Management

**Keep dependencies and configuration minimal and consistent.**

- Use the project's existing Gradle conventions.
- Avoid unnecessary third-party dependencies.
- Prefer centrally managed dependency versions.
- Do not modify unrelated module configurations.
- Never hardcode credentials or secrets.
- Use environment-specific configuration appropriately.
- Keep database migrations version-controlled.
- Do not modify existing applied Liquibase changesets;
  create new changesets when necessary.

## 8. Goal-Driven Execution

**Define success criteria before implementation.**

For non-trivial tasks, provide a brief execution plan:

1. Understand the requirement.
2. Inspect the affected implementation.
3. Make the smallest necessary changes.
4. Add or update relevant tests.
5. Run appropriate verification.
6. Review the final changes.

Each implementation step should have a measurable outcome.

## 9. Communication and Delivery

**Be precise, transparent, and concise.**

When completing a task:

- Summarize what changed.
- Explain important implementation decisions.
- Identify modified files when relevant.
- Report verification commands and their actual results.
- Mention unresolved issues or limitations.
- Do not claim functionality that was not implemented.
- Avoid lengthy explanations for trivial changes.

## Final Principles

Before completing any implementation, verify:

- Is the requested requirement fully addressed?
- Is the implementation unnecessarily complicated?
- Are changes limited to the requested scope?
- Does the solution follow existing project conventions?
- Is existing functionality preserved?
- Are relevant tests passing?
- Were any unnecessary dependencies introduced?
- Are there unresolved warnings or errors?

**Success means:**

- Smaller, focused diffs.
- Minimal unnecessary abstractions.
- Clear, maintainable implementations.
- Consistent project architecture.
- Fewer regressions.
- Verified results.

## 10. Change Audit

For every code, configuration, or documentation change, update the repository-root `audit.md` in the same change. Add the local ISO-8601 timestamp with UTC offset, a concise summary, and relevant verification results. Never record credentials or other secrets.