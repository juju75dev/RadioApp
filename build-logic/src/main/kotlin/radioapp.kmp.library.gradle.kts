import org.jetbrains.kotlin.gradle.dsl.JvmTarget

/**
 * Module KMP Android + iOS (sans UI) : utilisé par les modules `data`.
 */
plugins {
    id("org.jetbrains.kotlin.multiplatform")
    id("com.android.kotlin.multiplatform.library")
}

val libs = extensions.getByType<VersionCatalogsExtension>().named("libs")

kotlin {
    iosArm64()
    iosSimulatorArm64()

    android {
        namespace = radioAppNamespace()
        compileSdk {
            version = release(libs.findVersion("android-compileSdk").get().requiredVersion.toInt()) {
                minorApiLevel = libs.findVersion("android-compileSdkMinor").get().requiredVersion.toInt()
            }
        }
        minSdk = libs.findVersion("android-minSdk").get().requiredVersion.toInt()
        compilerOptions {
            jvmTarget = JvmTarget.JVM_11
        }
        withHostTest {
            // Robolectric / Roborazzi (screenshot tests) doivent pouvoir charger les ressources Android.
            isIncludeAndroidResources = true
        }
    }

    sourceSets {
        commonMain.dependencies {
            implementation(libs.findLibrary("kotlinx-coroutines-core").get())
        }
        commonTest.dependencies {
            implementation(kotlin("test"))
            implementation(libs.findLibrary("kotlinx-coroutines-test").get())
        }
    }
}
