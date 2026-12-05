plugins {
    id("radioapp.kmp.data")
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(project(":app:domain"))
            implementation(project(":feature:radiolive:data"))
            implementation(project(":core:player"))
        }
    }
}
