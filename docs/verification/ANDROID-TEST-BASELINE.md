# IROKA Android Verification Baseline

## Scope and boundaries

This baseline applies only to `akeayu/iroka-android`, branch `feat/android-console-shell`.
The Android console remains separate from the canonical Rust repository
(`akefadaka-git/iroka`). No merge, release, deployment, native bridge, or external
provider activation is included.

The Rust engine remains authoritative for identity, governance, authorization,
execution, memory policy, and audit. No protected operation is enabled by this client.

## Pinned toolchain

| Component | Version |
|---|---:|
| Android Gradle Plugin | 8.7.2 |
| Gradle Wrapper | 8.9 |
| Kotlin Gradle Plugin | 2.1.20 |
| Kotlin Compose compiler plugin | 2.1.20 |
| JDK | 17 |
| compileSdk / targetSdk | 35 / 35 |
| minSdk | 26 |
| Compose BOM | 2025.02.00 |
| AndroidX Test Runner | 1.6.2 |

The Compose compiler plugin version intentionally matches Kotlin. Keep these versions
pinned until a separate compatibility review approves an upgrade.

## Wrapper status

The repository includes the official Gradle 8.9 Wrapper JAR, POSIX launcher,
Windows launcher, and wrapper properties. The Wrapper JAR's SHA-256 matches the
official Gradle 8.9 checksum register. The distribution URL is pinned to the
official Gradle 8.9 binary distribution and its published SHA-256 is configured
using `distributionSha256Sum`.

See [GRADLE-WRAPPER-PROVENANCE.md](GRADLE-WRAPPER-PROVENANCE.md) for source tags,
exact checksums, and provenance details.

## Fresh lint review and disposition

The last completed lint report contained 21 warnings and zero errors:

| Finding | Count | Disposition |
|---|---:|---|
| `GradleDependency` | 15 | Informational upgrade recommendations. Keep current dependency versions pinned; review each candidate in a dedicated compatibility change rather than changing dependencies to silence lint. |
| `AndroidGradlePluginVersion` | 3 | Preserve AGP 8.7.2 pending a coordinated Gradle/Kotlin/AGP compatibility review. |
| `OldTargetApi` | 1 | Keep targetSdk 35 for this baseline; review targetSdk 36 behavior and policy separately before changing it. |
| `DataExtractionRules` | 1 | Addressed by explicit backup and data-extraction exclusion policies, in addition to `allowBackup=false`. |
| `MissingApplicationIcon` | 1 | Addressed by adding an application launcher vector asset and manifest icon references. |

The 19 dependency/toolchain/target recommendations are not build errors and are
intentionally not resolved by unreviewed version changes. The two resource/manifest
findings have source fixes in this increment and must be confirmed by the new lint run.

## Verification sequence

Run from the repository root with JDK 17 and Android SDK API 35/build tools:

1. `./gradlew --version`
2. `./gradlew :app:testDebugUnitTest`
3. `./gradlew :app:lintDebug`
4. `./gradlew :app:assembleDebug`
5. `./gradlew :app:connectedDebugAndroidTest` on an API 35 emulator.

The branch workflow runs the first four tasks in its verification job and then,
only if that job passes, provisions an API 35 Google APIs x86_64 emulator for
Compose instrumentation. On Windows, use `gradlew.bat` with the same task names.

Do not describe source inspection, an empty CI status response, or a task command
as a passing build/test. Only report a task as passed when its process exit status
and corresponding report/artifact have been inspected.

## Recorded prior verification

The pre-instrumentation baseline passed on commit
`74604c94b34e53b90bc37dc6ec59eb28724f8f49`, run
[51704187705](https://github.com/akeayu/iroka-android/actions/runs/51704187705).
It used Gradle 8.9, Temurin JDK 17.0.21.1, Android SDK 35 and build-tools 35.0.0.
Three JVM tests passed, lint completed with 21 warnings and zero errors, and debug
APK assembly passed. That run did not execute emulator instrumentation.

Its debug APK was 9,486,219 bytes with SHA-256
`927285f6ee662aec133baac1f3c19a9e74ddccd49f88c7a4d6aec3e2a62a297e`.
This is historical evidence only; the current source revision requires a fresh run.

## Instrumentation coverage

The Compose suite now covers:

- Dashboard capability registry and honest engine-state presentation.
- Language and circuit destination selection.
- Navigation selected-state semantics and click actions.
- Selected destination restoration after Activity recreation.
- Back navigation from a secondary destination to the dashboard.

The emulator job retains connected-test XML and HTML reports. A successful emulator
run is required before treating lifecycle/navigation behavior as verified.

## Accessibility, lifecycle, and configuration review

- Material 3 `NavigationBarItem` exposes selected state and click semantics; tests
  assert both on the destination label.
- The navigation icon is a visual initial; the full destination label remains the
  accessible navigation label.
- Activity recreation is explicitly tested to verify `rememberSaveable` state.
- Back handling returns from secondary destinations to the dashboard.
- Material 3 `Scaffold`, `TopAppBar`, and `NavigationBar` provide the system-bar
  inset integration; API 35 emulator execution remains necessary to validate
  edge-to-edge behavior in practice.
- Text contrast, TalkBack announcements, font scaling, and physical-device behavior
  remain manual acceptance items; no claim of full accessibility certification is made.

## Evidence to retain

For each verification run, retain:

- Repository, branch, exact full commit SHA, and worktree state.
- Gradle, JDK, Android Gradle Plugin, Kotlin, Android SDK platform/build-tools versions.
- Exact task command, start/end time, exit code, and concise log.
- JUnit XML/HTML reports for JVM tests.
- Android lint XML/HTML report.
- APK path, byte size, and SHA-256 digest.
- Instrumentation JUnit XML/HTML reports, emulator API level, ABI, and profile.
- Dependency resolution result and dependency/license inventory before native integration.

## Native bridge gate

Do not add JNI/UniFFI dependencies or native binaries until the canonical Rust crate
graph, Rust 1.75 compatibility, NDK/ABI matrix, licensing, panic/error boundary, and
`unsafe_code = "forbid"` implications have been reviewed. The canonical Rust
repository remains read-only under this workstream.
