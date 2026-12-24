# IROKA Android Test Baseline

## Toolchain compatibility baseline

| Component | Pinned version | Compatibility note |
|---|---:|---|
| Android Gradle Plugin | 8.7.2 | Requires Gradle 8.9 or newer in the 8.x line; supports compileSdk 35 |
| Gradle | 8.9 | Meets AGP 8.7 minimum and Kotlin 2.1.20 supported range |
| Kotlin Gradle Plugin | 2.1.20 | Fully supported with AGP through 8.7.2 |
| Compose compiler plugin | 2.1.20 | Must match the Kotlin plugin version |
| JDK | 17 | Required baseline for this AGP line |
| compileSdk / targetSdk | 35 / 35 | API 35 support baseline |
| minSdk | 26 | Application minimum Android API |

The earlier AGP 8.9.2 + Kotlin 2.1.20 pairing was outside Kotlin's fully supported AGP range. It has been corrected to AGP 8.7.2. Gradle 8.9 is the intended wrapper distribution. The repository currently does not contain a Gradle wrapper JAR or launcher scripts, so wrapper execution and dependency resolution are not yet verified.

## Test layers

- JVM unit tests: `./gradlew :app:testDebugUnitTest`
- Compose instrumentation tests: `./gradlew :app:connectedDebugAndroidTest`
- Android lint: `./gradlew :app:lintDebug`
- Debug APK: `./gradlew :app:assembleDebug`

Instrumentation tests require an Android emulator or connected device with API 26 or newer. Unit tests do not require a device.

## Current coverage

- Capability registry state invariants and explicit native-engine/circuit non-availability.
- Compose dashboard capability visibility and explicit unavailable-state count.
- Language and circuit navigation smoke tests.

These tests are a starting foundation, not proof of a successful build or device run. Record the exact commit SHA, Gradle/JDK/SDK versions, test task outcomes, and reports for every verification run.

## Native bridge gate

Do not add JNI/UniFFI dependencies or native binaries until the canonical Rust crate graph, Rust 1.75 compatibility, NDK/ABI matrix, licensing, panic/error boundary, and `unsafe_code = "forbid"` implications have been reviewed.
