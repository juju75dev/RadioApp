plugins {
    id("radioapp.kmp.compose")
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(project(":core:design_system"))
            implementation(project(":feature:radiolive:domain"))
        }
    }
}
