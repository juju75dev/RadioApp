plugins {
    id("radioapp.kmp.compose")
    id("radioapp.screenshots")
}

compose.resources {
    packageOfResClass = "com.example.radioapp.core.designsystem.generated.resources"
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(libs.compose.components.resources)
            // `api` : les features utilisent MaterialTheme / composants via le design system.
            api(libs.compose.material3)
            implementation(libs.compose.material3.windowSizeClass)
        }
        commonTest.dependencies {
            implementation(libs.compose.material3.windowSizeClass)
        }
    }
}
