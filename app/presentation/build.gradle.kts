plugins {
    id("radioapp.kmp.presentation")
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(project(":core:design_system"))

            implementation(project(":feature:radiolive:presentation"))
        }
        getByName("androidHostTest").dependencies {
            implementation(libs.archunit)
        }
    }
}
