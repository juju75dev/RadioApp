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
            implementation(project(":feature:radiolive:domain"))
            implementation(libs.compose.components.resources)
        }
        commonTest.dependencies {
            implementation(project(":feature:radiolive:domain"))
            implementation(libs.kotlinx.collections.immutable)
        }
    }
}
