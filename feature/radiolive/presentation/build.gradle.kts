plugins {
    id("radioapp.kmp.presentation")
}

compose.resources {
    packageOfResClass = "com.example.radioapp.feature.radiolive.presentation.generated.resources"
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(project(":core:design_system"))
            implementation(project(":core:ui:utils"))
            implementation(project(":feature:radiolive:domain"))
            implementation(project(":core:player"))
            implementation(libs.compose.components.resources)
        }
        commonTest.dependencies {
            implementation(project(":feature:radiolive:domain"))
            implementation(project(":core:player"))
            implementation(libs.kotlinx.collections.immutable)
        }
    }
}
