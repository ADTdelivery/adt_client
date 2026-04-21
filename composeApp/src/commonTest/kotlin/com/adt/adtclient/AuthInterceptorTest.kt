package com.adt.adtclient

import com.adt.adtclient.core.network.DeviceInfoProvider
import com.adt.adtclient.core.network.NetworkConstants
import com.adt.adtclient.core.network.createHttpClient
import com.adt.adtclient.core.storage.SessionManager
import com.russhwolf.settings.MapSettings
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.request.get
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * Sprint 00 — AuthInterceptor equivalent tests.
 * Verifies that the Ktor HttpClient created by HttpClientFactory
 * correctly injects Authorization headers based on token presence.
 */
class AuthInterceptorTest {

    private fun createTestDeviceInfoProvider() = TestDeviceInfoProvider()

    @Test
    fun adds_Authorization_header_when_token_exists() = runTest {
        val settings = MapSettings()
        val sessionManager = SessionManager(settings)
        sessionManager.saveToken("my-token")

        var capturedAuthHeader: String? = null

        val mockEngine = MockEngine { request ->
            capturedAuthHeader = request.headers[HttpHeaders.Authorization]
            respond(
                content = """{"success":true}""",
                status = HttpStatusCode.OK,
                headers = headersOf(HttpHeaders.ContentType, "application/json")
            )
        }

        val client = createHttpClient(
            engine = mockEngine,
            sessionManager = sessionManager,
            deviceInfoProvider = createTestDeviceInfoProvider(),
            isDebug = false
        )

        client.get(NetworkConstants.APP_VERSION)

        assertEquals("Bearer my-token", capturedAuthHeader)
    }

    @Test
    fun does_not_add_Authorization_header_when_no_token() = runTest {
        val settings = MapSettings()
        val sessionManager = SessionManager(settings)
        // No token saved

        var capturedAuthHeader: String? = null

        val mockEngine = MockEngine { request ->
            capturedAuthHeader = request.headers[HttpHeaders.Authorization]
            respond(
                content = """{"success":true}""",
                status = HttpStatusCode.OK,
                headers = headersOf(HttpHeaders.ContentType, "application/json")
            )
        }

        val client = createHttpClient(
            engine = mockEngine,
            sessionManager = sessionManager,
            deviceInfoProvider = createTestDeviceInfoProvider(),
            isDebug = false
        )

        client.get(NetworkConstants.APP_VERSION)

        assertNull(capturedAuthHeader)
    }
}
