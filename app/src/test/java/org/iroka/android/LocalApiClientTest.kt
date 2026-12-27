package org.iroka.android

import org.junit.Assert.assertEquals
import org.junit.Test

class LocalApiClientTest {
    @Test
    fun baseUrlUsesDeviceLoopbackAndRecommendedPort() {
        assertEquals("http://127.0.0.1:8765/api/v1/", LocalApiClient.BASE_URL)
    }

    @Test
    fun healthEndpointUsesVersionedApiPath() {
        assertEquals("http://127.0.0.1:8765/api/v1/health", LocalApiClient.HEALTH_URL)
    }

    @Test
    fun healthStatesAreExplicit() {
        assertEquals(
            setOf(ApiHealth.ONLINE, ApiHealth.UNHEALTHY, ApiHealth.UNREACHABLE),
            ApiHealth.entries.toSet()
        )
    }
}
