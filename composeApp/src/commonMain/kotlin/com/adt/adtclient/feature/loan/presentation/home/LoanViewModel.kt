package com.adt.adtclient.feature.loan.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.adt.adtclient.core.network.ApiErrorCodes
import com.adt.adtclient.core.network.ApiException
import com.adt.adtclient.core.storage.SessionManager
import com.adt.adtclient.core.ui.UiState
import com.adt.adtclient.domain.model.CapturaStatus
import com.adt.adtclient.domain.model.Loan
import com.adt.adtclient.domain.repository.CapturaStatusRepository
import com.adt.adtclient.domain.repository.LoanRepository
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class LoanViewModel(
    private val loanRepository: LoanRepository,
    private val sessionManager: SessionManager,
    private val capturaStatusRepository: CapturaStatusRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<UiState<Loan>>(UiState.Loading)
    val uiState: StateFlow<UiState<Loan>> = _uiState.asStateFlow()

    private val _capturaStatus = MutableStateFlow<CapturaStatus?>(null)
    val capturaStatus: StateFlow<CapturaStatus?> = _capturaStatus.asStateFlow()

    private val _navigateToLogin = MutableSharedFlow<Unit>()
    val navigateToLogin = _navigateToLogin.asSharedFlow()

    private val plate: String get() = sessionManager.getPlate() ?: ""

    init {
        loadLoan()
    }

    fun loadLoan() {
        viewModelScope.launch {
            _uiState.value = UiState.Loading

            // Show cache immediately if available (smooth experience)
            loanRepository.getCachedLoan(plate)?.let {
                _uiState.value = UiState.Success(it)
            }

            // Always refresh from server
            loanRepository.getLoanByPlate(plate)
                .onSuccess { _uiState.value = UiState.Success(it) }
                .onFailure { error ->
                    val code = (error as? ApiException)?.code
                    when (code) {
                        ApiErrorCodes.TOKEN_EXPIRED,
                        ApiErrorCodes.TOKEN_INVALID,
                        ApiErrorCodes.TOKEN_MISSING -> {
                            sessionManager.clearSession()
                            _navigateToLogin.emit(Unit)
                        }
                        else -> {
                            // Only show error if no cache is present
                            if (_uiState.value !is UiState.Success) {
                                _uiState.value = UiState.Error(
                                    code = code ?: "UNKNOWN",
                                    message = error.message ?: "Error inesperado"
                                )
                            }
                        }
                    }
                }

            loadCapturaStatus()
        }
    }

    private suspend fun loadCapturaStatus() {
        capturaStatusRepository.getCapturaStatus(plate)
            .onSuccess { _capturaStatus.value = it }
            .onFailure {
                // Non-critical: module may not be installed on backend (503) or plate
                // not found. Silently keep the previous/null state.
                _capturaStatus.value = null
            }
    }
}
