plugins {
    id("radioapp.kmp.presentation")
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(project(":core:design_system"))
            implementation(project(":core:player"))

            implementation(project(":feature:radiolive:presentation"))
        }
        commonTest.dependencies {
            implementation(project(":core:player"))
        }
        getByName("androidHostTest").dependencies {
            implementation(libs.archunit)
        }
    }
}
