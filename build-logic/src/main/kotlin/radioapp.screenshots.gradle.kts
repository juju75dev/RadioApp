@file:OptIn(ExperimentalRoborazziApi::class)

import com.github.takahirom.roborazzi.ExperimentalRoborazziApi

plugins {
    id("org.jetbrains.kotlin.multiplatform")
    id("io.github.takahirom.roborazzi")
}

val libs = extensions.getByType<VersionCatalogsExtension>().named("libs")

roborazzi {
    outputDir.set(layout.projectDirectory.dir("src/androidScreenshots"))

    generateComposePreviewRobolectricTests {
        enable = true
        packages = listOf(radioAppNamespace())
        robolectricConfig = mapOf(
            "sdk" to "[34]",
            "qualifiers" to "\"w393dp-h851dp-440dpi\"",
        )
        testerQualifiedClassName = "com.example.radioapp.core.screenshottesting.FunctionNameComposePreviewTester"
    }
}

kotlin {
    sourceSets {
        getByName("androidHostTest").dependencies {
            implementation(libs.findLibrary("junit").get())
            implementation(libs.findLibrary("robolectric").get())
            implementation(libs.findLibrary("compose-uiTestJunit4").get())
            implementation(libs.findLibrary("compose-uiTestManifest").get())
            implementation(libs.findLibrary("roborazzi").get())
            implementation(libs.findLibrary("roborazzi-compose").get())
            implementation(libs.findLibrary("roborazzi-junitRule").get())
            implementation(libs.findLibrary("roborazzi-composePreviewScannerSupport").get())
            implementation(libs.findLibrary("composablePreviewScanner-android").get())
            implementation(project(":core:screenshot_testing"))
        }
    }
}
