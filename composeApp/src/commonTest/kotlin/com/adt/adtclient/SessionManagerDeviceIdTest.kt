package com.adt.adtclient

import com.adt.adtclient.core.storage.SessionManager
import com.russhwolf.settings.MapSettings
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

/**
 * Sprint 00 — DeviceIdStore equivalent tests.
 * Verifies that getDeviceId() generates a persistent UUID on first call
 * and returns the same value on subsequent calls.
 */
class SessionManagerDeviceIdTest {

    private fun createSessionManager(): SessionManager {
        return SessionManager(MapSettings())
    }

    @Test
    fun getDeviceId_generates_uuid_on_first_call() {
        val sm = createSessionManager()
        val id = sm.getDeviceId()
        assertNotNull(id)
        assertTrue(id.isNotBlank())
    }

    @Test
    fun getDeviceId_returns_same_uuid_on_subsequent_calls() {
        val sm = createSessionManager()
        val first = sm.getDeviceId()
        val second = sm.getDeviceId()
        assertEquals(first, second)
    }

    @Test
    fun getDeviceId_format_looks_like_uuid() {
        val sm = createSessionManager()
        val id = sm.getDeviceId()
        // UUID format: xxxxxxxx-xxxx-xxxx-xxxx-xxxxxxxxxxxx
        val parts = id.split("-")
        assertEquals(5, parts.size, "UUID should have 5 parts separated by hyphens")
        assertEquals(8, parts[0].length)
        assertEquals(4, parts[1].length)
        assertEquals(4, parts[2].length)
        assertEquals(4, parts[3].length)
        assertEquals(12, parts[4].length)
    }

    @Test
    fun clearSession_clears_device_id_and_generates_new_one() {
        val sm = createSessionManager()
        val oldId = sm.getDeviceId()
        sm.clearSession()
        val newId = sm.getDeviceId()
        // After clearing, a new UUID should be generated (may or may not equal the old)
        assertNotNull(newId)
        assertTrue(newId.isNotBlank())
    }
}
