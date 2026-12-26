package org.iroka.android

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CapabilityRegistryTest {
    @Test
    fun registryContainsOnlyExplicitCapabilityStates() {
        val allowedStates = CapabilityState.entries.toSet()

        assertTrue(initialCapabilities.isNotEmpty())
        assertTrue(initialCapabilities.all { it.state in allowedStates })
    }

    @Test
    fun nativeEngineRemainsUnavailableUntilBridgeIsVerified() {
        val engine = initialCapabilities.single { it.name == "Rust engine bridge" }

        assertEquals(CapabilityState.UNAVAILABLE, engine.state)
    }

    @Test
    fun circuitExecutionIsNotClaimedAsVerified() {
        val circuits = initialCapabilities.single { it.name == "INGA circuit execution" }

        assertEquals(CapabilityState.UNVERIFIED, circuits.state)
    }

    @Test
    fun adminChannelFailsClosedWithoutBothEndpointAndAuthentication() {
        assertFalse(AdminAccessPolicy.canOpenAuthenticatedChannel(false, false))
        assertFalse(AdminAccessPolicy.canOpenAuthenticatedChannel(true, false))
        assertFalse(AdminAccessPolicy.canOpenAuthenticatedChannel(false, true))
        assertTrue(AdminAccessPolicy.canOpenAuthenticatedChannel(true, true))
    }

    @Test
    fun deviceInputCapabilitiesAreNotMisreportedAsNeuralInference() {
        assertEquals(CapabilityState.PARTIAL, initialCapabilities.single { it.name == "Microphone input" }.state)
        assertEquals(CapabilityState.PARTIAL, initialCapabilities.single { it.name == "Camera vision" }.state)
        assertEquals(CapabilityState.UNAVAILABLE, initialCapabilities.single { it.name == "Local language inference" }.state)
    }
}
