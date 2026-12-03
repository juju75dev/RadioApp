plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.composeCompiler)
}

kotlin {
    // Équivalent iOS de `androidApp` : coquille Kotlin qui produit le framework consommé par Xcode.
    listOf(iosArm64(), iosSimulatorArm64()).forEach { iosTarget ->
        iosTarget.binaries.framework {
            baseName = "Shared"
            isStatic = true
        }
    }

    sourceSets {
        commonMain.dependencies {
            implementation(project(":app:presentation"))

            implementation(libs.compose.runtime)
            implementation(libs.compose.ui)
        }
    }
}
