// =========================================
// УПРАВЛЕНИЕ ПЛАГИНАМИ
// =========================================

pluginManagement {

    repositories {

        google {

            content {

                includeGroupByRegex(
                    "com\\.android.*"
                )

                includeGroupByRegex(
                    "com\\.google.*"
                )

                includeGroupByRegex(
                    "androidx.*"
                )
            }
        }

        mavenCentral()

        gradlePluginPortal()
    }
}

// =========================================
// УПРАВЛЕНИЕ ЗАВИСИМОСТЯМИ
// =========================================

dependencyResolutionManagement {

    repositoriesMode.set(
        RepositoriesMode.FAIL_ON_PROJECT_REPOS
    )

    repositories {

        google()

        mavenCentral()
    }
}

// =========================================
// ПРОЕКТ
// =========================================

rootProject.name = "My Application"

include(":app")