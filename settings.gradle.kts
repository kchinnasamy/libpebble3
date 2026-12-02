import java.util.Properties

val properties = Properties()
if (file("local.properties").exists()) {
    file("local.properties").inputStream().use { properties.load(it) }
}

pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
        maven { url = uri("https://jitpack.io") }
    }
}

dependencyResolutionManagement {
    repositories {
        if (properties.getProperty("USE_MAVEN_LOCAL") == "true") {
            mavenLocal()
        }
        google()
        mavenCentral()
        maven(url = "https://jitpack.io")
        mavenLocal()
    }
}

rootProject.name = "libpebbleroot"

include(":libpebble3")
include(":blobdbgen")
include(":blobannotations")
// include(":toolschemagen")  // trimmed: Gravel only builds libpebble3
// include(":toolschemaannotations")  // trimmed: Gravel only builds libpebble3
// include(":composeApp")  // trimmed: Gravel only builds libpebble3
// include(":androidApp")  // trimmed: Gravel only builds libpebble3
// include(":pebble")  // trimmed: Gravel only builds libpebble3
// include(":util")  // trimmed: Gravel only builds libpebble3
// include(":mcp")  // trimmed: Gravel only builds libpebble3
// include(":index-ai")  // trimmed: Gravel only builds libpebble3
// include(":resampler")  // trimmed: Gravel only builds libpebble3
// include(":cactus")  // trimmed: Gravel only builds libpebble3
// include(":cactus-native")  // trimmed: Gravel only builds libpebble3
// include(":libindex")  // trimmed: Gravel only builds libpebble3
// include(":experimental")  // trimmed: Gravel only builds libpebble3
// include(":krisp-stubs")  // trimmed: Gravel only builds libpebble3
