plugins {
    id("radioapp.kmp.compose")
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            // `api` : les features utilisent MaterialTheme / composants via le design system.
            api(libs.compose.material3)
        }
    }
}
