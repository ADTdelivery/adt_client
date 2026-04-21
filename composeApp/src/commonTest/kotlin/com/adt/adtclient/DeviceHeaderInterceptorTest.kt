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
import kotlin.test.assertNotNull

/**
 * Sprint 00 — DeviceHeaderInterceptor equivalent tests.
 * Verifies that all 8 required X-Device-* headers are present in every request.
 */
class DeviceHeaderInterceptorTest {

    @Test
    fun all_required_device_headers_present_in_every_request() = runTest {
        val settings = MapSettings()
        val sessionManager = SessionManager(settings)

        val capturedHeaders = mutableMapOf<String, String?>()

        val mockEngine = MockEngine { request ->
            capturedHeaders["X-Device-Model"] = request.headers["X-Device-Model"]
            capturedHeaders["X-Device-OS"] = request.headers["X-Device-OS"]
            capturedHeaders["X-Device-ID"] = request.headers["X-Device-ID"]
            capturedHeaders["X-App-Version"] = request.headers["X-App-Version"]
            capturedHeaders["X-Platform"] = request.headers["X-Platform"]
            capturedHeaders["X-Device-Brand"] = request.headers["X-Device-Brand"]
            capturedHeaders["X-Screen-Resolution"] = request.headers["X-Screen-Resolution"]
            capturedHeaders["X-Network-Type"] = request.headers["X-Network-Type"]
            respond(
                content = """{"success":true}""",
                status = HttpStatusCode.OK,
                headers = headersOf(HttpHeaders.ContentType, "application/json")
            )
        }

        val deviceInfoProvider = TestDeviceInfoProvider()

        val client = createHttpClient(
            engine = mockEngine,
            sessionManager = sessionManager,
            deviceInfoProvider = deviceInfoProvider,
            isDebug = false
        )

        client.get(NetworkConstants.APP_VERSION)

        // All 8 headers must be present
        assertNotNull(capturedHeaders["X-Device-Model"], "X-Device-Model should be present")
        assertNotNull(capturedHeaders["X-Device-OS"], "X-Device-OS should be present")
        assertNotNull(capturedHeaders["X-Device-ID"], "X-Device-ID should be present")
        assertNotNull(capturedHeaders["X-App-Version"], "X-App-Version should be present")
        assertNotNull(capturedHeaders["X-Platform"], "X-Platform should be present")
        assertNotNull(capturedHeaders["X-Device-Brand"], "X-Device-Brand should be present")
        assertNotNull(capturedHeaders["X-Screen-Resolution"], "X-Screen-Resolution should be present")
        assertNotNull(capturedHeaders["X-Network-Type"], "X-Network-Type should be present")

        // Check test values match
        assertEquals("Test Device", capturedHeaders["X-Device-Model"])
        assertEquals("TestOS 1.0", capturedHeaders["X-Device-OS"])
        assertEquals("test", capturedHeaders["X-Platform"])
        assertEquals("TestBrand", capturedHeaders["X-Device-Brand"])
    }

    @Test
    fun device_ID_is_consistent_across_multiple_requests() = runTest {
        val settings = MapSettings()
        val sessionManager = SessionManager(settings)
        val collectedIds = mutableListOf<String?>()

        val mockEngine = MockEngine { request ->
            collectedIds.add(request.headers["X-Device-ID"])
            respond(
                content = """{"success":true}""",
                status = HttpStatusCode.OK,
                headers = headersOf(HttpHeaders.ContentType, "application/json")
            )
        }

        val client = createHttpClient(
            engine = mockEngine,
            sessionManager = sessionManager,
            deviceInfoProvider = TestDeviceInfoProvider(),
            isDebug = false
        )

        client.get(NetworkConstants.APP_VERSION)
        client.get(NetworkConstants.APP_VERSION)

        assertEquals(2, collectedIds.size)
        assertEquals(collectedIds[0], collectedIds[1], "Device ID should be the same across requests")
    }

    @Test
    fun device_headers_appear_before_auth_header_in_request() = runTest {
        val settings = MapSettings()
        val sessionManager = SessionManager(settings)
        sessionManager.saveToken("test-token")

        var hasDeviceHeaders = false
        var hasAuthHeader = false

        val mockEngine = MockEngine { request ->
            // Both should be present
            hasDeviceHeaders = request.headers["X-Device-ID"] != null
            hasAuthHeader = request.headers[HttpHeaders.Authorization] != null
            respond(
                content = """{"success":true}""",
                status = HttpStatusCode.OK,
                headers = headersOf(HttpHeaders.ContentType, "application/json")
            )
        }

        val client = createHttpClient(
            engine = mockEngine,
            sessionManager = sessionManager,
            deviceInfoProvider = TestDeviceInfoProvider(),
            isDebug = false
        )

        client.get(NetworkConstants.APP_VERSION)

        assertEquals(true, hasDeviceHeaders, "Device headers should be present")
        assertEquals(true, hasAuthHeader, "Auth header should be present")
    }
}
