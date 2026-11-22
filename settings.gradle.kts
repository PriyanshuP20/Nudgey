pluginManagement {
    includeBuild("build-logic")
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

rootProject.name = "Nudgey"

// Application shell
include(":app")

// Core layers
include(":core:common")
include(":core:domain")
include(":core:network")
include(":core:database")
include(":core:data")
include(":core:designsystem")
include(":core:navigation")
include(":core:notification")
include(":core:auth")
include(":core:analytics")
include(":core:analytics-firebase")
include(":core:featureflags")
include(":core:localization")

// Feature modules (plug-and-play: remove the include + app dependency + DI module to drop a feature)
include(":feature:auth")
include(":feature:home")
include(":feature:settings")
include(":feature:focus")
include(":feature:missions")
include(":feature:progress")
include(":feature:activities")
include(":feature:notifications")
include(":feature:appgate")
include(":feature:forest")
