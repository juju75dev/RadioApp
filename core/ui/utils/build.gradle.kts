plugins {
    id("radioapp.kmp.compose")
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(libs.compose.material3.windowSizeClass)
        }
        commonTest.dependencies {
            implementation(libs.compose.material3.windowSizeClass)
        }
    }
}
