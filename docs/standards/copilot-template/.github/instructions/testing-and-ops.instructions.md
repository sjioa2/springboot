---
applyTo: "**/src/test/**,**/db/**,**/.github/workflows/**"
---

- Keep unit tests in the module that owns the behavior; ordinary unit tests must not require a developer database.
- Use Testcontainers for database integration tests when `{{DATABASE}}` is enabled.
- Test module boundaries, including the rule that core must not depend on framework or persistence code.
- Use version-appropriate Spring test APIs; for Spring Boot 4 use `@MockitoBean` and `@MockitoSpyBean`.
- Keep migrations versioned and review them for safe forward application.
- Externalize credentials and production configuration; never commit secrets.
- Local development may use a dedicated profile and local `.env` integration. Spring Boot does not load `.env` files automatically.
- Keep local-only TLS bypass settings out of production profiles.
- Expose only necessary health and actuator endpoints; redact secrets and sensitive data from logs.
- Run `./gradlew check` in CI for pushes and pull requests using Java `{{JAVA_VERSION}}`.
