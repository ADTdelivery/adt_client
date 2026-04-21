package com.adt.adtclient

import com.adt.adtclient.core.storage.SessionManager
import com.russhwolf.settings.MapSettings
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * Sprint 00 — TokenDataStore equivalent tests.
 * Tests token persistence using SessionManager + MapSettings (in-memory).
 */
class SessionManagerTokenTest {

    private fun createSessionManager(): SessionManager {
        return SessionManager(MapSettings())
    }

    @Test
    fun getToken_returns_null_when_nothing_saved() {
        val sm = createSessionManager()
        assertNull(sm.getToken())
    }

    @Test
    fun saveToken_persists_and_getToken_returns_it() {
        val sm = createSessionManager()
        sm.saveToken("my-jwt-token")
        assertEquals("my-jwt-token", sm.getToken())
    }

    @Test
    fun clearToken_removes_stored_token() {
        val sm = createSessionManager()
        sm.saveToken("my-jwt-token")
        assertNotNull(sm.getToken())
        sm.clearToken()
        assertNull(sm.getToken())
    }

    @Test
    fun clearToken_does_not_throw_when_already_empty() {
        val sm = createSessionManager()
        assertNull(sm.getToken())
        // Should not throw
        sm.clearToken()
        assertNull(sm.getToken())
    }

    @Test
    fun hasToken_returns_false_when_no_token() {
        val sm = createSessionManager()
        assertEquals(false, sm.hasToken())
    }

    @Test
    fun hasToken_returns_true_when_token_saved() {
        val sm = createSessionManager()
        sm.saveToken("token123")
        assertTrue(sm.hasToken())
    }
}
