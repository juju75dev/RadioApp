/**
 * Injection de dépendances avec le Koin Compiler Plugin (annotations, sans KSP).
 *
 * Appliqué à chaque module qui déclare des définitions : `domain`, `data`, `presentation`.
 * Le plugin doit être présent dans chaque module concerné pour que le graphe soit validé à la compilation.
 */
plugins {
    id("org.jetbrains.kotlin.multiplatform")
    id("io.insert-koin.compiler.plugin")
}

val libs = extensions.getByType<VersionCatalogsExtension>().named("libs")

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(libs.findLibrary("koin-core").get())
            implementation(libs.findLibrary("koin-annotations").get())
        }
    }
}
