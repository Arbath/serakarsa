pluginManagement {
    repositories {
        google {
            content {
                includeGroupByRegex("com\\.android.*")
                includeGroupByRegex("com\\.google.*")
                includeGroupByRegex("androidx.*")
            }
        }
        mavenCentral()
        gradlePluginPortal()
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
    }
}

rootProject.name = "Wong Tani"
include(":app")
include(":core:common")
include(":core:designsystem")
include(":core:domain")
include(":core:datastore")
include(":feature:auth")
include(":feature:iot")
include(":feature:notification")
include(":feature:account")
include(":feature:home")
include(":feature:aichat")
include(":core:network")
include(":core:data")
include(":core:navigation")
