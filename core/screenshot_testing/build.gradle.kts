plugins {
    id("radioapp.kmp.library")
}

kotlin {
    sourceSets {
        androidMain.dependencies {
            api(libs.roborazzi)
            api(libs.roborazzi.composePreviewScannerSupport)
            api(libs.composablePreviewScanner.android)
            api(libs.compose.uiTestJunit4)
        }
    }
}
