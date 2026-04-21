package com.adt.adtclient

import com.adt.adtclient.core.network.ApiException
import com.adt.adtclient.core.ui.UiState
import com.adt.adtclient.core.ui.toUiState
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue

/**
 * Sprint 00 — UiState + toUiState() extension tests.
 */
class UiStateTest {

    @Test
    fun toUiState_maps_success_result() {
        val result = Result.success("hello")
        val state = result.toUiState()
        assertIs<UiState.Success<String>>(state)
        assertEquals("hello", state.data)
    }

    @Test
    fun toUiState_maps_ApiException_to_error_with_code() {
        val exception = ApiException(code = "TOKEN_EXPIRED", message = "Token expirado")
        val result = Result.failure<String>(exception)
        val state = result.toUiState()
        assertIs<UiState.Error>(state)
        assertEquals("TOKEN_EXPIRED", state.code)
        assertEquals("Token expirado", state.message)
    }

    @Test
    fun toUiState_maps_generic_exception_to_UNKNOWN_code() {
        val exception = RuntimeException("boom")
        val result = Result.failure<String>(exception)
        val state = result.toUiState()
        assertIs<UiState.Error>(state)
        assertEquals("UNKNOWN", state.code)
        assertEquals("boom", state.message)
    }

    @Test
    fun error_state_is_retryable_by_default() {
        val state = UiState.Error(code = "INTERNAL_ERROR", message = "Error")
        assertTrue(state.isRetryable)
    }

    @Test
    fun error_state_can_be_non_retryable() {
        val state = UiState.Error(code = "FORBIDDEN", message = "Acceso denegado", isRetryable = false)
        assertEquals(false, state.isRetryable)
    }
}
