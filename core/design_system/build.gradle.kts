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
            api(libs.compose.material3)
            implementation(project(":core:ui:utils"))
        }
    }
}
