package com.adt.adtclient.core.ui

import com.adt.adtclient.core.network.ApiException

sealed class UiState<out T> {
    object Idle : UiState<Nothing>()
    object Loading : UiState<Nothing>()
    data class Success<T>(val data: T) : UiState<T>()
    data class Error(
        val code: String,
        val message: String,
        val isRetryable: Boolean = true
    ) : UiState<Nothing>()
}

/**
 * Maps a Result<T> to UiState<T>.
 */
fun <T> Result<T>.toUiState(): UiState<T> = fold(
    onSuccess = { UiState.Success(it) },
    onFailure = { error ->
        UiState.Error(
            code = (error as? ApiException)?.code ?: "UNKNOWN",
            message = error.message ?: "Error inesperado"
        )
    }
)

