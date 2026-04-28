package com.adt.adtclient.feature.loan.presentation.upload

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.adt.adtclient.core.storage.SessionManager
import com.adt.adtclient.core.ui.UiState
import com.adt.adtclient.domain.repository.InstallmentRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class UploadDocumentViewModel(
    private val installmentRepository: InstallmentRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _uiState = MutableStateFlow<UiState<String>>(UiState.Idle)
    val uiState: StateFlow<UiState<String>> = _uiState.asStateFlow()

    private val plate: String get() = sessionManager.getPlate() ?: ""

    fun upload(cuotaId: String, cuentaId: String, base64Image: String) {
        viewModelScope.launch {
            _uiState.value = UiState.Loading
            installmentRepository.uploadVoucher(cuotaId, cuentaId, base64Image)
                .onSuccess { result -> _uiState.value = UiState.Success(result) }
                .onFailure { err -> _uiState.value = UiState.Error(code = "UNKNOWN", message = err.message ?: "Error") }
        }
    }
}
