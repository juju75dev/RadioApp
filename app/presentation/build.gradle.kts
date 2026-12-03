plugins {
    id("radioapp.kmp.compose")
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(project(":core:design_system"))

            implementation(project(":app:domain"))
            implementation(project(":app:data"))

            implementation(project(":feature:radiolive:presentation"))
            implementation(project(":feature:radiolive:domain"))
            implementation(project(":feature:radiolive:data"))
        }
    }
}
