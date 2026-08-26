package com.adt.adtclient.feature.promotions.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.adt.adtclient.core.network.ApiErrorCodes
import com.adt.adtclient.core.network.ApiException
import com.adt.adtclient.core.storage.SessionManager
import com.adt.adtclient.core.ui.UiState
import com.adt.adtclient.domain.model.LinkType
import com.adt.adtclient.domain.model.Promotion
import com.adt.adtclient.domain.repository.PromotionRepository
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class PromotionsViewModel(
    private val promotionRepository: PromotionRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _uiState = MutableStateFlow<UiState<List<Promotion>>>(UiState.Loading)
    val uiState: StateFlow<UiState<List<Promotion>>> = _uiState.asStateFlow()

    private val _navigateToLogin = MutableSharedFlow<Unit>()
    val navigateToLogin = _navigateToLogin.asSharedFlow()

    private val _navigateDeepLink = MutableSharedFlow<String>()
    val navigateDeepLink = _navigateDeepLink.asSharedFlow()

    private val _openWebView = MutableSharedFlow<String>()
    val openWebView = _openWebView.asSharedFlow()


    fun loadPromotions() {
        viewModelScope.launch {
            _uiState.value = UiState.Loading
            promotionRepository.getPromotions(page = 1, pageSize = 20)
                .onSuccess { promos -> _uiState.value = UiState.Success(promos) }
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
                                message = error.message ?: "Error inesperado"
                            )
                        }
                    }
                }
        }
    }

    fun onPromotionCtaClicked(promo: Promotion) {
        viewModelScope.launch {
            when (promo.linkType) {
                LinkType.DEEP_LINK -> promo.deepLink?.let { _navigateDeepLink.emit(it) }
                LinkType.EXTERNAL -> promo.externalUrl?.let { _openWebView.emit(it) }
                LinkType.WHATSAPP -> {
                    // try externalUrl first, then deepLink as phone number
                    val raw = promo.externalUrl?.takeIf { it.isNotBlank() } ?: promo.deepLink
                    raw?.let { phoneOrUrl ->
                        val waUrl = if (phoneOrUrl.startsWith("http")) phoneOrUrl
                        else {
                            val clean = phoneOrUrl.replace("+", "").replace(" ", "").replace("-", "")
                            "https://wa.me/$clean"
                        }
                        _openWebView.emit(waUrl)
                    }
                }
                LinkType.NONE -> { /* informational only */ }
            }
        }
    }
}
