plugins {
    id("radioapp.kmp.data")
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(project(":feature:radiolive:domain"))
        }
    }
}
