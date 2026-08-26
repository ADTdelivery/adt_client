package com.adt.adtclient.feature.documents.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.adt.adtclient.core.network.ApiErrorCodes
import com.adt.adtclient.core.network.ApiException
import com.adt.adtclient.core.storage.SessionManager
import com.adt.adtclient.core.ui.UiState
import com.adt.adtclient.domain.model.Document
import com.adt.adtclient.domain.repository.DocumentRepository
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlin.time.Clock
import kotlin.time.Instant

class DocumentsViewModel(
    private val documentRepository: DocumentRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _uiState = MutableStateFlow<UiState<List<Document>>>(UiState.Loading)
    val uiState: StateFlow<UiState<List<Document>>> = _uiState.asStateFlow()

    private val _navigateToLogin = MutableSharedFlow<Unit>()
    val navigateToLogin = _navigateToLogin.asSharedFlow()

    private val plate: String get() = sessionManager.getPlate() ?: ""

//    private var hasLoaded = false

    fun loadDocuments() {
        viewModelScope.launch {
            _uiState.value = UiState.Loading
            documentRepository.getDocuments(plate)
                .onSuccess { docs -> _uiState.value = UiState.Success(docs) }
                .onFailure { error ->
                    val code = (error as? ApiException)?.code
                    when (code) {
                        ApiErrorCodes.TOKEN_EXPIRED, ApiErrorCodes.TOKEN_INVALID -> {
                            sessionManager.clearSession()
                            _navigateToLogin.emit(Unit)
                        }
                        else -> {
                            _uiState.value = UiState.Error(
                                code = code ?: "UNKNOWN",
                                message = when (code) {
                                    ApiErrorCodes.FORBIDDEN -> "Sin permisos para ver estos documentos"
                                    ApiErrorCodes.PLATE_NOT_FOUND -> "Placa no registrada"
                                    else -> error.message ?: "Error inesperado"
                                }
                            )
                        }
                    }
                }
        }
    }

    /**
     * Checks if a document URL is expired (within 5min margin).
     * Returns a valid URL — re-fetches from API if needed.
     */
    suspend fun getValidUrl(document: Document): String {
        return if (isUrlExpired(document.urlExpiresAt)) {
            // Re-fetch documents to get fresh URL
            documentRepository.getDocuments(plate)
                .getOrNull()
                ?.firstOrNull { it.id == document.id }
                ?.url ?: document.url
        } else {
            document.url
        }
    }

    companion object {
        fun isUrlExpired(urlExpiresAt: String): Boolean {
            return try {
                val expiry = Instant.parse(urlExpiresAt)
                val now = Clock.System.now()
                val marginMs = 5 * 60 * 1000L // 5 minutes
                now.toEpochMilliseconds() >= (expiry.toEpochMilliseconds() - marginMs)
            } catch (_: Exception) {
                true // If can't parse, treat as expired
            }
        }
    }
}
