# IROKA Android

An offline-first Android console for IROKA's independently developed intelligence engine.

**Status:** Initial architecture and application shell in progress. This repository is a client project; the canonical Rust engine remains in [akefadaka-git/iroka](https://github.com/akefadaka-git/iroka).

## Product principles

- Local-first operation; online services are optional extensions, never mandatory for the core shell.
- The Rust engine remains authoritative for identity, governance, authority, execution, and audit.
- The Android client uses typed, bounded interfaces and does not create a second authority system.
- Capability states are explicit and evidence-based. The UI must not fabricate neural activity, test results, model availability, or runtime health.
- No automatic learning, model-weight mutation, external-provider activation, privileged shell, or protected effects.
- Public-repository hygiene: never commit credentials, tokens, personal data, or production secrets.

## Planned console areas

1. Neural dashboard and runtime monitor
2. Language Lab (Amharic and English)
3. Neural Circuit Lab
4. Test Center
5. Typed IROKA terminal
6. Security and governance monitor
7. Capability-gated Agent, Knowledge, and Training labs

Areas without a verified backend capability must remain visibly unavailable or partial.

## Build prerequisites

- JDK 17
- Android SDK with API 35 platform/build tools
- Included Gradle 8.9 Wrapper (official JAR and distribution checksums are pinned)

Build commands:

- JVM tests: `./gradlew :app:testDebugUnitTest`
- Android lint: `./gradlew :app:lintDebug`
- Debug APK: `./gradlew :app:assembleDebug`

The initial shell is not yet a verified APK and does not claim to execute the Rust engine.

## Repository boundaries

- Android application source and Android-specific integration belong here.
- Changes to the canonical Rust engine require separate review and authorization in the IROKA repository.
- No merge, release, or deployment is included in this work.
