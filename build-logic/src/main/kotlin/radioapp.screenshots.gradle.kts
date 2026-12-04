@file:OptIn(ExperimentalRoborazziApi::class)

import com.github.takahirom.roborazzi.ExperimentalRoborazziApi

/**
 * Screenshot tests (Roborazzi) générés automatiquement à partir des `@Preview` publics du module :
 * un `@Preview` = un screenshot test. À appliquer après un plugin KMP Android (`radioapp.kmp.compose`).
 * Utilisé par les modules `presentation` et `core:design_system`.
 *
 * Les tests tournent sur la JVM dans `androidHostTest` (Robolectric), sans appareil.
 * L'outil officiel de Google (AGP test suites) n'est pas supporté par `com.android.kotlin.multiplatform.library`.
 */
plugins {
    id("org.jetbrains.kotlin.multiplatform")
    id("io.github.takahirom.roborazzi")
}

val libs = extensions.getByType<VersionCatalogsExtension>().named("libs")

roborazzi {
    // Images de référence versionnées avec le code (par défaut : `build/`, supprimé par `clean`).
    outputDir.set(layout.projectDirectory.dir("src/androidScreenshots"))

    generateComposePreviewRobolectricTests {
        enable = true
        packages = listOf(radioAppNamespace())
        robolectricConfig = mapOf(
            "sdk" to "[34]",
            "qualifiers" to "\"w393dp-h851dp-440dpi\"",
        )
        // Nomme les images d'après la seule fonction preview (`RadioListScreenPreview.png`).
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
