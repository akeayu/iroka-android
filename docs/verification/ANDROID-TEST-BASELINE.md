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

The Compose compiler plugin version intentionally matches Kotlin. Keep these versions
pinned until a separate compatibility review approves an upgrade.

## Wrapper status

The repository now includes the official Gradle 8.9 Wrapper JAR, POSIX launcher,
Windows launcher, and wrapper properties. The Wrapper JAR's SHA-256 matches the
official Gradle 8.9 checksum register. The distribution URL is pinned to the
official Gradle 8.9 binary distribution and its published SHA-256 is configured
using `distributionSha256Sum`.

See [GRADLE-WRAPPER-PROVENANCE.md](GRADLE-WRAPPER-PROVENANCE.md) for source tags,
exact checksums, and provenance details.

## Required verification sequence

Run from the repository root with JDK 17 and Android SDK API 35/build tools:

1. `./gradlew --version`
2. `./gradlew :app:testDebugUnitTest`
3. `./gradlew :app:lintDebug`
4. `./gradlew :app:assembleDebug`

On Windows, use `gradlew.bat` with the same task names.

Do not describe source inspection, an empty CI status response, or a task command
as a passing build/test. Only report a task as passed when its process exit status
and corresponding report/artifact have been inspected.

## Evidence to retain

For each verification run, retain:

- Repository, branch, exact full commit SHA, and worktree state.
- Gradle, JDK, Android Gradle Plugin, Kotlin, Android SDK platform/build-tools versions.
- Exact task command, start/end time, exit code, and concise log.
- JUnit XML/HTML reports for JVM tests.
- Android lint XML/HTML report.
- APK path, byte size, and SHA-256 digest.
- Dependency resolution result and dependency/license inventory before native integration.

## Recorded verification

### Successful CI run

- Workflow: [IROKA Android Verification](https://github.com/akeayu/iroka-android/actions/runs/51704187705)
- Run ID: `51704187705`
- Verified commit: `74604c94b34e53b90bc37dc6ec59eb28724f8f49`
- Branch: `feat/android-console-shell`
- Runner: GitHub-hosted Ubuntu 26.04
- JDK: Temurin 17.0.21.1
- Gradle: 8.9
- Android SDK: platform 35, build-tools 35.0.0
- Gradle Wrapper checksum validation: passed

### Task results

| Task | Result |
|---|---|
| `./gradlew --version` | Passed; Gradle 8.9 |
| `:app:testDebugUnitTest` | Passed; 3 tests, 0 failures, 0 errors, 0 skipped |
| `:app:lintDebug` | Passed; 21 warnings, 0 errors |
| `:app:assembleDebug` | Passed; debug APK produced |

Lint warning breakdown from the retained XML report:

- 15 `GradleDependency` findings (dependency update notices).
- 3 `AndroidGradlePluginVersion` findings (update notices).
- 1 `OldTargetApi` finding.
- 1 `DataExtractionRules` finding.
- 1 `MissingApplicationIcon` finding.

These are warnings, not lint errors. The pinned toolchain was intentionally not upgraded as part of verification.

### APK and artifact evidence

- APK: `app/build/outputs/apk/debug/app-debug.apk`
- APK size: `9,486,219` bytes
- APK SHA-256: `927285f6ee662aec133baac1f3c19a9e74ddccd49f88c7a4d6aec3e2a62a297e`
- CI artifact ID: `17815938251`
- Artifact archive SHA-256: `6db240f839acfac0ef0e4bdd9b457f4315628cb96faa01953872ca810509810a`
- Artifact includes the JUnit XML/HTML report, lint XML/HTML reports, and APK.
- Artifact retention expiry: 2027-01-08T01:49:06Z.

### Verification limits

This run establishes a successful JVM unit-test, lint, and debug-APK build on the exact commit above. It does not establish Compose instrumentation success, physical-device behavior, release signing, production readiness, native Rust bridge compatibility, or release/deployment readiness. Instrumentation tests remain unrun because this workflow does not provision an Android emulator.

## Current test coverage

### JVM
- Capability registry contains explicit enum-backed states.
- Rust engine bridge remains unavailable until verified.
- INGA circuit execution is not marked verified.

### Compose instrumentation
- Dashboard displays the capability registry and explicit unavailable-state count.
- Language navigation displays its unavailable state.
- Circuit navigation does not claim execution.

This is a starter suite, not comprehensive behavioral, security, accessibility,
configuration, or device coverage.

## Source-review checklist

- Manifest launcher activity is exported and has a resolvable application theme.
- Theme resource has a single definition per resource configuration.
- SDK and JVM targets remain aligned with the pinned toolchain.
- Capability labels do not imply live runtime activity without evidence.
- Navigation state is saveable; add restoration/back-stack tests before treating
  navigation as production-ready.
- No permissions, services, receivers, network clients, JNI, or native binaries
  are introduced without a reviewed requirement and threat-model update.

## Native bridge gate

Do not add JNI/UniFFI dependencies or native binaries until the canonical Rust crate
graph, Rust 1.75 compatibility, NDK/ABI matrix, licensing, panic/error boundary, and
`unsafe_code = "forbid"` implications have been reviewed. The canonical Rust
repository remains read-only under this workstream.
