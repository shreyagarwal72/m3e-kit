pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "m3e-kit"

include(":m3e-core")
include(":m3e-icons")
include(":m3e-navigation")
include(":m3e-components")
include(":m3e-catalog")
