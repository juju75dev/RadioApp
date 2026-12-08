import org.gradle.api.Project

private const val BASE_PACKAGE = "com.example.radioapp"

fun Project.radioAppNamespace(): String {
    val segments = path.split(":")
        .filter { it.isNotEmpty() }
        .map { it.lowercase().replace("_", "") }
        .dropWhile { it == "app" }
    return (listOf(BASE_PACKAGE) + segments).joinToString(".")
}
