plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.android) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.kotlin.serialization) apply false
    alias(libs.plugins.ksp) apply false
    alias(libs.plugins.hilt) apply false
}

val isWindowsWithNonAsciiPath =
    System.getProperty("os.name").startsWith("Windows", ignoreCase = true) &&
        rootDir.absolutePath.any { it.code > 127 }

if (isWindowsWithNonAsciiPath) {
    val publicRoot = System.getenv("PUBLIC")?.takeIf { it.isNotBlank() }?.let { "$it/Documents" }
        ?: System.getProperty("java.io.tmpdir")
    allprojects {
        layout.buildDirectory.set(
            file("$publicRoot/archivestream-build/${project.name}")
        )
    }
}

