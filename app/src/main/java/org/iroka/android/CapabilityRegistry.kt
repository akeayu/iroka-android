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

internal object AdminAccessPolicy {
    fun canOpenAuthenticatedChannel(
        authenticated: Boolean,
        endpointConfigured: Boolean
    ): Boolean = authenticated && endpointConfigured
}

internal val initialCapabilities = listOf(
    Capability(
        name = "Android console",
        detail = "Local interface and navigation are present.",
        state = CapabilityState.VERIFIED_AVAILABLE
    ),
    Capability(
        name = "Microphone input",
        detail = "On-device speech recognition is attempted only after explicit microphone permission and only when Android exposes an on-device recognizer.",
        state = CapabilityState.PARTIAL
    ),
    Capability(
        name = "Camera vision",
        detail = "Live camera preview is permission-gated and remains active only while the Neural I/O screen is visible.",
        state = CapabilityState.PARTIAL
    ),
    Capability(
        name = "Phone sensors",
        detail = "Available motion and environmental sensors can be read locally while the Neural I/O screen is visible.",
        state = CapabilityState.PARTIAL
    ),
    Capability(
        name = "Device compute telemetry",
        detail = "CPU core count and Android memory telemetry are read locally; no neural model is implied.",
        state = CapabilityState.VERIFIED_AVAILABLE
    ),
    Capability(
        name = "Admin authentication",
        detail = "Locked until a real admin authentication endpoint and session contract are configured.",
        state = CapabilityState.UNAVAILABLE
    ),
    Capability(
        name = "Admin communication",
        detail = "No messages are sent until an authenticated admin session and approved endpoint exist.",
        state = CapabilityState.UNAVAILABLE
    ),
    Capability(
        name = "Rust engine bridge",
        detail = "No Android native binding is connected in this shell.",
        state = CapabilityState.UNAVAILABLE
    ),
    Capability(
        name = "Local language inference",
        detail = "No approved on-device neural model/runtime is packaged.",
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
