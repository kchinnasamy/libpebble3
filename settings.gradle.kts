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
// include(":toolschemagen")  // trimmed: Agate only builds libpebble3
// include(":toolschemaannotations")  // trimmed: Agate only builds libpebble3
// include(":composeApp")  // trimmed: Agate only builds libpebble3
// include(":androidApp")  // trimmed: Agate only builds libpebble3
// include(":pebble")  // trimmed: Agate only builds libpebble3
// include(":util")  // trimmed: Agate only builds libpebble3
// include(":mcp")  // trimmed: Agate only builds libpebble3
// include(":index-ai")  // trimmed: Agate only builds libpebble3
// include(":resampler")  // trimmed: Agate only builds libpebble3
// include(":cactus")  // trimmed: Agate only builds libpebble3
// include(":cactus-native")  // trimmed: Agate only builds libpebble3
// include(":libindex")  // trimmed: Agate only builds libpebble3
// include(":experimental")  // trimmed: Agate only builds libpebble3
// include(":krisp-stubs")  // trimmed: Agate only builds libpebble3
