/**
 * Module `data` : KMP Android + iOS (sans UI), Koin et Ktor (client HTTP + JSON).
 *
 * Le moteur HTTP est propre à chaque plateforme : OkHttp sur Android, Darwin (URLSession) sur iOS.
 */
plugins {
    id("radioapp.kmp.library")
    id("radioapp.koin")
    id("org.jetbrains.kotlin.plugin.serialization")
}

val libs = extensions.getByType<VersionCatalogsExtension>().named("libs")

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(libs.findLibrary("ktor-client-core").get())
            implementation(libs.findLibrary("ktor-client-contentNegotiation").get())
            implementation(libs.findLibrary("ktor-client-logging").get())
            implementation(libs.findLibrary("ktor-serialization-kotlinxJson").get())
            implementation(libs.findLibrary("kotlinx-serialization-json").get())
        }
        commonTest.dependencies {
            implementation(libs.findLibrary("ktor-client-mock").get())
        }
        androidMain.dependencies {
            implementation(libs.findLibrary("ktor-client-okhttp").get())
        }
        iosMain.dependencies {
            implementation(libs.findLibrary("ktor-client-darwin").get())
        }
    }
}
