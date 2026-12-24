package org.iroka.android

internal enum class CapabilityState(val label: String) {
    VERIFIED_AVAILABLE("VERIFIED AVAILABLE"),
    PARTIAL("PARTIAL"),
    UNAVAILABLE("UNAVAILABLE"),
    DENIED("DENIED"),
    OFFLINE_ONLY("OFFLINE ONLY"),
    STALE("STALE"),
    UNVERIFIED("UNVERIFIED")
}

internal data class Capability(
    val name: String,
    val detail: String,
    val state: CapabilityState
)

internal val initialCapabilities = listOf(
    Capability(
        name = "Android console",
        detail = "Local interface and navigation are present.",
        state = CapabilityState.VERIFIED_AVAILABLE
    ),
    Capability(
        name = "Rust engine bridge",
        detail = "No Android native binding is connected in this shell.",
        state = CapabilityState.UNAVAILABLE
    ),
    Capability(
        name = "Local language inference",
        detail = "No approved on-device model/runtime is packaged.",
        state = CapabilityState.UNAVAILABLE
    ),
    Capability(
        name = "INGA circuit execution",
        detail = "Requires a verified engine adapter and execution evidence.",
        state = CapabilityState.UNVERIFIED
    ),
    Capability(
        name = "Owner and governance session",
        detail = "No Android authentication or authority session is established.",
        state = CapabilityState.UNAVAILABLE
    )
)
