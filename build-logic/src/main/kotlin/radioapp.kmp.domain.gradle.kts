import org.jetbrains.kotlin.gradle.dsl.JvmTarget

/**
 * Module `domain` : Kotlin pur (aucune dépendance Android / Compose / plateforme).
 *
 * Le code vit dans `commonMain`. La cible `jvm()` sert aux tests unitaires rapides et aux
 * consommateurs Android ; les cibles iOS sont indispensables pour que les modules `data` et
 * `presentation` (KMP) puissent dépendre du domaine côté iOS.
 */
plugins {
    id("org.jetbrains.kotlin.multiplatform")
}

val libs = extensions.getByType<VersionCatalogsExtension>().named("libs")

kotlin {
    jvm {
        compilerOptions {
            jvmTarget = JvmTarget.JVM_11
        }
    }
    iosArm64()
    iosSimulatorArm64()

    sourceSets {
        commonMain.dependencies {
            // `api` : les types Flow font partie des contrats exposés par le domaine.
            api(libs.findLibrary("kotlinx-coroutines-core").get())
        }
        commonTest.dependencies {
            implementation(kotlin("test"))
            implementation(libs.findLibrary("kotlinx-coroutines-test").get())
        }
    }
}
