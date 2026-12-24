# IROKA Android Shell — Architecture Baseline

**Baseline:** A0 / initial application shell  
**Status:** Source scaffold only; not build-verified  
**Repository:** `akeayu/iroka-android`

## 1. Responsibility boundary

This application is an Android presentation and interaction client. The canonical IROKA Rust engine remains authoritative for identity, trust, governance, authorization, execution, memory policy, and audit. The Android application must not independently recreate or override those authorities.

## 2. Runtime direction

- Offline-first Android shell.
- Local engine integration is the preferred foundation.
- Network services may extend functionality but must not become mandatory for core application startup or local diagnostics.
- No external AI provider is activated by this baseline.
- No general language inference is claimed until a local model/runtime is selected, packaged, and evaluated.

## 3. Capability contract

Every backend-dependent surface must use an explicit state:

- `VERIFIED_AVAILABLE`
- `PARTIAL`
- `UNAVAILABLE`
- `DENIED`
- `OFFLINE_ONLY`
- `STALE`
- `UNVERIFIED`

A state transition to `VERIFIED_AVAILABLE` requires current, inspectable evidence from the relevant runtime or service. UI presence is not evidence of backend capability.

## 4. Initial UI

The initial Compose shell contains:
- Neural Dashboard and capability registry
- Language Lab placeholder
- Neural Circuit Lab placeholder
- Test Center placeholder
- Security and Governance placeholder

Placeholders are explicitly marked unavailable or unverified. They do not simulate inference, neural execution, tests, identity, or authorization.

## 5. Security and operational constraints

- No secrets or credentials in source control.
- No unrestricted shell or arbitrary command execution.
- No client-side authority grants or protected-effect approval.
- No automatic learning or weight mutation.
- No provider activation, model promotion, or production connection in this baseline.
- Governance screens remain read-only until an independently reviewed contract exists.

## 6. Native bridge decision gate

Do not select or implement JNI/UniFFI until the canonical Rust crate graph, Rust toolchain constraints, Android NDK/ABI requirements, licensing, panic/error boundary, and `unsafe_code = "forbid"` compatibility have been reviewed. The existing Rust 1.75 baseline is a compatibility constraint to verify, not an assumed guarantee.

## 7. Verification still required

- Gradle configuration and Kotlin compilation
- Android lint
- Unit and Compose UI tests
- Dependency/license inventory and SBOM
- APK build and install verification
- Accessibility, localization, lifecycle, and process-death restoration
- Physical-device validation
- Security review of any future engine bridge and authentication contract

Until those checks are run and their exact-SHA artifacts inspected, this repository must be described as an unverified source scaffold, not a working APK.
