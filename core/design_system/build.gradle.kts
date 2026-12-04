plugins {
    id("radioapp.kmp.compose")
    id("radioapp.screenshots")
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            // `api` : les features utilisent MaterialTheme / composants via le design system.
            api(libs.compose.material3)
        }
    }
}
