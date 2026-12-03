import org.gradle.api.Project

private const val BASE_PACKAGE = "com.example.radioapp"

/**
 * Namespace Android dérivé du chemin Gradle du module, pour qu'il soit toujours unique :
 *
 * - `:app:presentation`           -> `com.example.radioapp.presentation`
 * - `:feature:radiolive:data`          -> `com.example.radioapp.feature.radiolive.data`
 * - `:core:design_system`         -> `com.example.radioapp.core.designsystem`
 */
fun Project.radioAppNamespace(): String {
    val segments = path.split(":")
        .filter { it.isNotEmpty() }
        .map { it.lowercase().replace("_", "") }
        .dropWhile { it == "app" }
    return (listOf(BASE_PACKAGE) + segments).joinToString(".")
}
