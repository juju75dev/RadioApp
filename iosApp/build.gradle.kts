plugins {
    alias(libs.plugins.kotlinMultiplatform)
    // Nécessaire pour copier les composeResources des modules dans le bundle de l'app iOS (sinon MissingResourceException).
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
    alias(libs.plugins.koinCompiler)
}

kotlin {
    // Équivalent iOS de `androidApp` : coquille Kotlin qui démarre Koin et produit le framework consommé par Xcode.
    listOf(iosArm64(), iosSimulatorArm64()).forEach { iosTarget ->
        iosTarget.binaries.framework {
            baseName = "Shared"
            isStatic = true
        }
    }

    sourceSets {
        commonMain.dependencies {
            implementation(project(":app:domain"))
            implementation(project(":app:data"))
            implementation(project(":app:presentation"))
            // `CorePlayerModule`, ajouté au point d'entrée Koin (les modules `App*` ne regroupent que ceux de leur couche).
            implementation(project(":core:player"))

            implementation(libs.compose.runtime)
            implementation(libs.compose.ui)

            implementation(libs.koin.core)
            implementation(libs.koin.annotations)
        }
    }
}
