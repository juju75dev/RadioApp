/**
 * Module `presentation` : Compose Multiplatform et Koin (injection dans les ViewModels et les écrans).
 */
plugins {
    id("radioapp.kmp.compose")
    id("radioapp.koin")
}

val libs = extensions.getByType<VersionCatalogsExtension>().named("libs")

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(libs.findLibrary("koin-compose").get())
            implementation(libs.findLibrary("koin-compose-viewmodel").get())
        }
    }
}
