plugins {
    id("radioapp.kmp.library")
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(project(":app:domain"))
        }
    }
}
