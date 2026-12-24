# IROKA Android Test Baseline

## Test layers

- JVM unit tests: `./gradlew :app:testDebugUnitTest`
- Compose instrumentation tests: `./gradlew :app:connectedDebugAndroidTest`
- Android lint: `./gradlew :app:lintDebug`
- Debug APK: `./gradlew :app:assembleDebug`

Instrumentation tests require an Android emulator or connected device with API 26 or newer. Unit tests do not require a device.

## Current coverage

- Capability registry state invariants and explicit native-engine/circuit non-availability.
- Compose dashboard capability visibility.
- Language and circuit navigation smoke tests.

These tests are a starting foundation, not proof of a successful build or device run. Record the exact commit SHA, Gradle/JDK/SDK versions, test task outcomes, and reports for every verification run.

## Native bridge gate

Do not add JNI/UniFFI dependencies or native binaries until the canonical Rust crate graph, Rust 1.75 compatibility, NDK/ABI matrix, licensing, panic/error boundary, and `unsafe_code = "forbid"` implications have been reviewed.
