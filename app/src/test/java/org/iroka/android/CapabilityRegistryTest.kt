package org.iroka.android

import org.junit.Assert.assertEquals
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
}
