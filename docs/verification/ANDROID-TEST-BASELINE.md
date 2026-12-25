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

No Android build, unit-test, lint, or APK execution has yet been recorded for this
source baseline.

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
