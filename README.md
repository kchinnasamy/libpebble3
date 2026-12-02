# libpebble3

A Kotlin Multiplatform library for talking to Pebble smartwatches over Bluetooth LE —
connection management, AppMessage, Timeline, BlobDB, firmware/app install, and dictation/voice.
On Android it also bundles a **PebbleKit2 server**, so companion apps can ride the connection it
owns.

## About this fork

This repository is a fork of **[coredevices/mobileapp](https://github.com/coredevices/mobileapp)**
(the Core Devices monorepo, where libpebble3 is developed). Its default **`gravel`** branch trims
the monorepo's Gradle build down to just the three library modules —
`:libpebble3`, `:blobdbgen`, `:blobannotations` — so **only the library is configured and built**;
the rest of the monorepo (the Core Devices app, iOS app, etc.) stays in the tree but is excluded
from `settings.gradle.kts`.

It exists to be consumed as a git submodule by
**[Gravel](https://github.com/kchinnasamy/gravel)**, an account-free, open-source Pebble
companion app. No library code is modified here — this fork only trims the build.

## Using it

Consume it from another Gradle build as a **composite build** with dependency substitution:

```kotlin
// settings.gradle.kts of the consuming app
includeBuild("libs/libpebble3") {
    dependencySubstitution {
        substitute(module("io.rebble:libpebble3")).using(project(":libpebble3"))
    }
}
```

```kotlin
// build.gradle.kts of the consuming module
dependencies {
    implementation("io.rebble:libpebble3")
}
```

See Gravel's `settings.gradle.kts` for a complete working example.

### Android notes

- The library (androidMain) merges the Bluetooth / Companion-Device permissions and ships the
  PebbleKit2 server receiver.
- The consuming app must provide: a foreground service (type `connectedDevice`) to hold the
  connection, the Ktor HTTP engine (`io.ktor:ktor-client-okhttp`), and the
  `android.permission.ACCESS_NETWORK_STATE` permission.
- Built with AGP 9 (built-in Kotlin) — put Kotlin Gradle plugin `2.4.21` on the consumer's
  classpath so its built-in Kotlin matches this library's.

## Keeping in sync with upstream

```bash
git remote add upstream https://github.com/coredevices/mobileapp.git   # one-time
git fetch upstream
git checkout gravel
git rebase upstream/master        # replays the build-trim commit onto the latest libpebble3
git push --force-with-lease origin gravel
```

Then, in the consuming app, `git submodule update --remote` and commit the new pointer.

## Trademark

Per the upstream guidelines, you may not use "Pebble" in the name of your app, product, or
service except in a referential manner.

## License

libpebble3 is licensed by Core Devices under **GPL-3.0** (a commercial license from Core Devices
is also available upstream). See [LICENSE](LICENSE). This fork adds no code and changes only the
Gradle module layout.
