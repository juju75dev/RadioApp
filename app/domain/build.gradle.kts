plugins {
    id("radioapp.kmp.domain")
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(project(":feature:radiolive:domain"))
        }
    }
}
