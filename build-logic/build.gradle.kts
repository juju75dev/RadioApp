plugins {
    `kotlin-dsl`
}

dependencies {
    // compileOnly : les plugins sont déjà chargés par le build racine (`apply false`),
    // on évite ainsi de les charger deux fois dans des classloaders différents.
    compileOnly(libs.android.gradlePlugin)
    compileOnly(libs.kotlin.gradlePlugin)
    compileOnly(libs.compose.gradlePlugin)
    compileOnly(libs.compose.compiler.gradlePlugin)
    compileOnly(libs.kotlin.serialization.gradlePlugin)
    compileOnly(libs.koin.compiler.gradlePlugin)
    compileOnly(libs.roborazzi.gradlePlugin)
}
