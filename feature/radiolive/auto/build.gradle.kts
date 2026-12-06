plugins {
    // Compose Multiplatform pour les seules ressources localisées (titre du dossier) ; aucune UI : l'écran est celui de la voiture.
    id("radioapp.kmp.compose")
    id("radioapp.koin")
}

compose.resources {
    packageOfResClass = "com.example.radioapp.feature.radiolive.auto.generated.resources"
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(project(":feature:radiolive:domain"))
            implementation(project(":core:player"))
            implementation(libs.compose.components.resources)
        }
        // Les tests construisent des Radio et un GetRadiosUseCase du domaine, et lisent des PlayableMedia du moteur.
        commonTest.dependencies {
            implementation(project(":feature:radiolive:domain"))
            implementation(project(":core:player"))
        }
    }
}
