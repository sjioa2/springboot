---
applyTo: "**/*.gradle.kts,**/libs.versions.toml,**/gradle-wrapper.properties"
---

- Use Gradle 9.x Kotlin DSL and the Gradle wrapper.
- Put dependency, plugin, and BOM versions in `gradle/libs.versions.toml`.
- Import the Spring Boot 4.2.1 dependency BOM; do not hardcode managed dependency versions.
- Child POM-style module build files must declare only module dependencies and module plugins.
- Use `resolutionStrategy.failOnVersionConflict()` or strict BOM alignment.
- Do not invent artifact coordinates or versions; verify compatibility before adding dependencies.
- Verify dependencies with `./gradlew dependencies --configuration runtimeClasspath`.
