plugins {
    id("radioapp.kmp.presentation")
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(project(":core:design_system"))
            implementation(project(":feature:radiolive:domain"))
        }
        commonTest.dependencies {
            implementation(project(":feature:radiolive:domain"))
            implementation(libs.kotlinx.collections.immutable)
        }
    }
}
