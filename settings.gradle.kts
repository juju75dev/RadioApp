@file:Suppress("UnstableApiUsage")

rootProject.name = "RadioApp"

pluginManagement {
    includeBuild("build-logic")
    repositories {
        google {
            mavenContent {
                includeGroupAndSubgroups("androidx")
                includeGroupAndSubgroups("com.android")
                includeGroupAndSubgroups("com.google")
            }
        }
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositories {
        google {
            mavenContent {
                includeGroupAndSubgroups("androidx")
                includeGroupAndSubgroups("com.android")
                includeGroupAndSubgroups("com.google")
            }
        }
        mavenCentral()
    }
}

include(":androidApp")
include(":iosApp")

// Application
include(":app:presentation")
include(":app:domain")
include(":app:data")

// Features
include(":feature:radiolive:presentation")
include(":feature:radiolive:domain")
include(":feature:radiolive:data")

// Core
include(":core:design_system")
include(":core:player")
include(":core:screenshot_testing")
include(":core:ui:utils")
