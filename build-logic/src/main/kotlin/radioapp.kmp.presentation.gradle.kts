/**
 * Module `presentation` : Compose Multiplatform, Koin, navigation (Navigation 3) et screenshot tests
 * (`radioapp.screenshots`, générés depuis les `@Preview`).
 */
plugins {
    id("radioapp.kmp.compose")
    id("radioapp.screenshots")
    id("radioapp.koin")
    // Routes de navigation `@Serializable` (Navigation 3).
    id("org.jetbrains.kotlin.plugin.serialization")
}

val libs = extensions.getByType<VersionCatalogsExtension>().named("libs")

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(libs.findLibrary("kotlinx-collections-immutable").get())
            implementation(libs.findLibrary("kotlinx-serialization-json").get())
            implementation(libs.findLibrary("navigation3-ui").get())
            implementation(libs.findLibrary("androidx-lifecycle-viewmodelNavigation3").get())
            implementation(libs.findLibrary("koin-compose").get())
            implementation(libs.findLibrary("koin-compose-viewmodel").get())
        }
    }
}
