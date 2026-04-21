package com.adt.adtclient

import com.adt.adtclient.core.network.ApiErrorCodes
import com.adt.adtclient.core.storage.SessionManager
import com.adt.adtclient.core.ui.GlobalErrorHandler
import com.russhwolf.settings.MapSettings
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class GlobalErrorHandlerTest {

    private fun sessionWithToken(): SessionManager {
        val sm = SessionManager(MapSettings())
        sm.saveToken("valid-jwt")
        return sm
    }

    @Test
    fun TOKEN_EXPIRED_clears_token_and_triggers_navigation() = runTest {
        val sm = sessionWithToken()
        val handler = GlobalErrorHandler(sm)
        var navigated = false
        val handled = handler.handle(ApiErrorCodes.TOKEN_EXPIRED) { navigated = true }
        assertTrue(handled)
        assertTrue(navigated)
        assertNull(sm.getToken())
    }

    @Test
    fun TOKEN_INVALID_clears_token_and_triggers_navigation() = runTest {
        val sm = sessionWithToken()
        val handler = GlobalErrorHandler(sm)
        var navigated = false
        val handled = handler.handle(ApiErrorCodes.TOKEN_INVALID) { navigated = true }
        assertTrue(handled)
        assertTrue(navigated)
        assertNull(sm.getToken())
    }

    @Test
    fun TOKEN_MISSING_clears_token_and_triggers_navigation() = runTest {
        val sm = sessionWithToken()
        val handler = GlobalErrorHandler(sm)
        var navigated = false
        val handled = handler.handle(ApiErrorCodes.TOKEN_MISSING) { navigated = true }
        assertTrue(handled)
        assertTrue(navigated)
        assertNull(sm.getToken())
    }

    @Test
    fun other_error_codes_return_false() = runTest {
        val sm = sessionWithToken()
        val handler = GlobalErrorHandler(sm)
        var navigated = false
        val handled = handler.handle(ApiErrorCodes.PLATE_NOT_FOUND) { navigated = true }
        assertFalse(handled)
        assertFalse(navigated)
        assertEquals("valid-jwt", sm.getToken()) // Token NOT cleared
    }

    @Test
    fun INTERNAL_ERROR_returns_false() = runTest {
        val sm = sessionWithToken()
        val handler = GlobalErrorHandler(sm)
        val handled = handler.handle(ApiErrorCodes.INTERNAL_ERROR) { }
        assertFalse(handled)
        assertEquals("valid-jwt", sm.getToken())
    }
}
