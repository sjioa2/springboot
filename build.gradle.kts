plugins {
    base
    alias(libs.plugins.spring.boot) apply false
    alias(libs.plugins.spring.dependency.management) apply false
}

allprojects {
    group = "com.sjioa2.taskflow"
    version = "1.0.3"
}

subprojects {
    pluginManager.apply(JavaPlugin::class.java)

    val mockitoAgent = configurations.create("mockitoAgent")
    dependencies {
        add(mockitoAgent.name, "org.mockito:mockito-core") {
            isTransitive = false
        }
    }

    repositories {
        mavenCentral()
    }

    extensions.configure<JavaPluginExtension> {
        toolchain {
            languageVersion = JavaLanguageVersion.of(25)
        }
    }

    tasks.withType<Test>().configureEach {
        useJUnitPlatform()
        jvmArgs("-Xshare:off", "-javaagent:${mockitoAgent.asPath}")
    }
}
