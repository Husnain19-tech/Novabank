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

dependencyResolutionManagement {
    // CHANGE: FAIL_ON_PROJECT_REPOS ki jagah PREFER_SETTINGS use karein
    // Yeh Gradle ko ijazat deta hai ke agar conflicts hon toh woh unhein handle kar sake
    repositoriesMode.set(RepositoriesMode.PREFER_SETTINGS)

    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "nova"
include(":app")
