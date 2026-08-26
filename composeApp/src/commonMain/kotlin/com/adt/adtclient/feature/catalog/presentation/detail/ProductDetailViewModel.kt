package com.adt.adtclient.feature.catalog.presentation.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.adt.adtclient.core.network.ApiErrorCodes
import com.adt.adtclient.core.network.ApiException
import com.adt.adtclient.core.storage.SessionManager
import com.adt.adtclient.core.ui.UiState
import com.adt.adtclient.domain.model.catalog.ProductDetail
import com.adt.adtclient.domain.repository.CatalogRepository
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ProductDetailViewModel(
    private val productId: Int,
    private val catalogRepository: CatalogRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _uiState = MutableStateFlow<UiState<ProductDetail>>(UiState.Loading)
    val uiState: StateFlow<UiState<ProductDetail>> = _uiState.asStateFlow()

    private val _navigateToLogin = MutableSharedFlow<Unit>()
    val navigateToLogin = _navigateToLogin.asSharedFlow()

    init {
        loadDetail()
    }

    fun retry() = loadDetail()

    private fun loadDetail() {
        viewModelScope.launch {
            _uiState.value = UiState.Loading
            catalogRepository.getProductDetail(productId)
                .onSuccess { detail ->
                    _uiState.value = UiState.Success(detail)
                }
                .onFailure { error ->
                    val code = (error as? ApiException)?.code
                    when (code) {
                        ApiErrorCodes.TOKEN_EXPIRED, ApiErrorCodes.TOKEN_INVALID -> {
                            sessionManager.clearSession()
                            _navigateToLogin.emit(Unit)
                        }
                        "PRODUCT_NOT_FOUND" -> _uiState.value = UiState.Error(
                            code = "PRODUCT_NOT_FOUND",
                            message = "Producto no encontrado.",
                            isRetryable = false
                        )
                        else -> _uiState.value = UiState.Error(
                            code = code ?: "UNKNOWN",
                            message = error.message ?: "Error inesperado"
                        )
                    }
                }
        }
    }
}
