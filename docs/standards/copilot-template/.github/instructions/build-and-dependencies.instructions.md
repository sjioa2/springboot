---
applyTo: "**/*.gradle.kts,**/libs.versions.toml,**/gradle-wrapper.properties"
---

- Use Gradle Kotlin DSL and commit the Gradle Wrapper.
- Keep plugin, library, and BOM versions in `gradle/libs.versions.toml`; do not hardcode versions in module build files.
- Use Spring Boot `{{SPRING_BOOT_VERSION}}` dependency management consistently.
- Use Gradle `{{GRADLE_VERSION}}` only after verifying it supports Java `{{JAVA_VERSION}}` as a runtime and toolchain.
- Do not add artifacts or override managed versions without verifying their coordinates and compatibility.
- Resolve app dependencies with `./gradlew :{{SERVICE_NAME}}:dependencies --configuration runtimeClasspath`.
- Run `./gradlew check` before completing build changes.
