import com.codingfeline.buildkonfig.compiler.FieldSpec.Type.STRING
import java.io.StringReader
import java.util.Properties

plugins {
    id("radioapp.kmp.data")
    alias(libs.plugins.buildkonfig)
}

// Token de l'API Radio France : `radiofrance.apiToken` dans `local.properties` (non versionné),
// sinon variable d'environnement `RADIOFRANCE_API_TOKEN` (CI). Jamais dans le code ni dans Git.
val radioFranceToken: String = providers
    .fileContents(rootProject.layout.projectDirectory.file("local.properties")).asText
    .map { Properties().apply { load(StringReader(it)) }.getProperty("radiofrance.apiToken").orEmpty() }
    .orElse("")
    .get()
    .ifBlank { providers.environmentVariable("RADIOFRANCE_API_TOKEN").getOrElse("") }

if (radioFranceToken.isBlank()) {
    logger.warn("${project.path}: aucun token Radio France (radiofrance.apiToken dans local.properties) : les appels API seront refusés.")
}

buildkonfig {
    packageName = "com.example.radioapp.feature.radiolive.data"
    defaultConfigs {
        buildConfigField(STRING, "RADIO_FRANCE_TOKEN", radioFranceToken)
    }
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(project(":feature:radiolive:domain"))
            implementation(project(":core:player"))
        }
    }
}
