plugins {
    id("radioapp.kmp.presentation")
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(project(":core:design_system"))
            implementation(project(":core:player"))

            implementation(project(":feature:radiolive:presentation"))
            implementation(project(":app:domain"))
            implementation(libs.compose.components.resources)
        }
        commonTest.dependencies {
            implementation(project(":core:player"))
            implementation(project(":app:domain"))
        }
        getByName("androidHostTest").dependencies {
            implementation(libs.archunit)
        }
    }
}
