pluginManagement {
    repositories {
        google()
        mavenCentral()
        // The portal serves the Kotlin plugin's marker POM without the .asc signature Central has (and a
        // different file), so verification fails when a cache makes Gradle take it from there (#642).
        // Kotlin's plugins come from Central only.
        gradlePluginPortal {
            content { excludeGroupByRegex("org\\.jetbrains\\.kotlin(\\..*)?") }
        }
    }
}
plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
        // Tesseract4Android is published nowhere else. JitPack may serve that one group and nothing
        // more, and nothing in that group may come from anywhere but JitPack.
        exclusiveContent {
            forRepository { maven("https://jitpack.io") }
            filter { includeGroup("cz.adaptech.tesseract4android") }
        }
    }
}

rootProject.name = "glovebox"

include(":app", ":data", ":domain", ":baselineprofile")
