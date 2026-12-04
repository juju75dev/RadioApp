@file:OptIn(ExperimentalRoborazziApi::class)

import com.github.takahirom.roborazzi.ExperimentalRoborazziApi

/**
 * Module `presentation` : Compose Multiplatform, Koin et screenshot tests (Roborazzi).
 *
 * Les screenshot tests tournent sur la JVM dans `androidHostTest` (Robolectric), sans appareil.
 * Ils sont générés automatiquement à partir des `@Preview` du module : un `@Preview` = un screenshot test.
 * L'outil officiel de Google (AGP test suites) n'est pas supporté par `com.android.kotlin.multiplatform.library`.
 */
plugins {
    id("radioapp.kmp.compose")
    id("radioapp.koin")
    // Routes de navigation `@Serializable` (Navigation 3).
    id("org.jetbrains.kotlin.plugin.serialization")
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
        commonMain.dependencies {
            implementation(libs.findLibrary("kotlinx-serialization-json").get())
            implementation(libs.findLibrary("navigation3-ui").get())
            implementation(libs.findLibrary("androidx-lifecycle-viewmodelNavigation3").get())
            implementation(libs.findLibrary("koin-compose").get())
            implementation(libs.findLibrary("koin-compose-viewmodel").get())
        }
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
