package org.iroka.android

import java.net.HttpURLConnection
import java.net.URL

/**
 * Development-only loopback API configuration.
 *
 * The API is expected to run on this same Android device. Cleartext is permitted
 * only for 127.0.0.1 by network_security_config.xml; remote hosts are not used.
 */
internal object LocalApiClient {
    const val BASE_URL = "http://127.0.0.1:8765/api/v1/"
    const val HEALTH_URL = "${BASE_URL}health"

    fun checkHealth(): ApiHealth {
        val connection = try {
            URL(HEALTH_URL).openConnection() as HttpURLConnection
        } catch (_: Exception) {
            return ApiHealth.UNREACHABLE
        }

        return try {
            connection.requestMethod = "GET"
            connection.connectTimeout = 1_500
            connection.readTimeout = 1_500
            connection.instanceFollowRedirects = false
            val code = connection.responseCode
            if (code in 200..299) ApiHealth.ONLINE else ApiHealth.UNHEALTHY
        } catch (_: Exception) {
            ApiHealth.UNREACHABLE
        } finally {
            connection.disconnect()
        }
    }
}

internal enum class ApiHealth {
    ONLINE,
    UNHEALTHY,
    UNREACHABLE
}
