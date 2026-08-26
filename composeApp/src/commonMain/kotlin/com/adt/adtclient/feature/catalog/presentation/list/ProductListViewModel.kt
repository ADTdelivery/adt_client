package com.adt.adtclient.feature.catalog.presentation.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.adt.adtclient.core.network.ApiErrorCodes
import com.adt.adtclient.core.network.ApiException
import com.adt.adtclient.core.storage.SessionManager
import com.adt.adtclient.domain.model.catalog.Product
import com.adt.adtclient.domain.repository.CatalogRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ProductListUiState(
    val loading: Boolean = true,
    val isRefreshing: Boolean = false,
    val items: List<Product> = emptyList(),
    val error: String? = null,
    val isLoadingMore: Boolean = false,
    val endReached: Boolean = false,
    val query: String = "",
    val selectedCategoryId: Int? = null,
    val selectedVehicleModelId: Int? = null,
    val currentPage: Int = 1
)

class ProductListViewModel(
    private val catalogRepository: CatalogRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProductListUiState())
    val uiState: StateFlow<ProductListUiState> = _uiState.asStateFlow()

    private val _navigateToLogin = MutableSharedFlow<Unit>()
    val navigateToLogin = _navigateToLogin.asSharedFlow()

    private var searchJob: Job? = null

    fun onQueryChange(query: String) {
        _uiState.update { it.copy(query = query) }
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            delay(300)
            loadProducts(resetPage = true)
        }
    }

    fun loadNextPage() {
        val state = _uiState.value
        if (state.isLoadingMore || state.endReached || state.loading) return
        loadProducts(resetPage = false)
    }

    fun retry() = loadProducts(resetPage = true, isRefresh = false)

    fun onPullRefresh() = loadProducts(resetPage = true, isRefresh = true)

    private fun loadProducts(resetPage: Boolean, isRefresh: Boolean = false) {
        viewModelScope.launch {
            val state = _uiState.value
            val page = if (resetPage) 1 else state.currentPage + 1

            when {
                isRefresh -> _uiState.update { it.copy(isRefreshing = true, error = null) }
                resetPage -> _uiState.update {
                    it.copy(loading = true, error = null, items = emptyList(), currentPage = 1, endReached = false)
                }
                else -> _uiState.update { it.copy(isLoadingMore = true) }
            }

            catalogRepository.getProducts(
                query = state.query.takeIf { it.isNotBlank() },
                page = page,
                pageSize = PAGE_SIZE,
                categoryId = state.selectedCategoryId,
                vehicleModelId = state.selectedVehicleModelId
            ).onSuccess { productPage ->
                _uiState.update { current ->
                    val newItems = if (resetPage) productPage.items else current.items + productPage.items
                    current.copy(
                        loading = false,
                        isRefreshing = false,
                        isLoadingMore = false,
                        items = newItems,
                        currentPage = page,
                        endReached = !productPage.hasNext,
                        error = null
                    )
                }
            }.onFailure { error ->
                val code = (error as? ApiException)?.code
                if (code == ApiErrorCodes.TOKEN_EXPIRED || code == ApiErrorCodes.TOKEN_INVALID) {
                    sessionManager.clearSession()
                    _navigateToLogin.emit(Unit)
                } else {
                    _uiState.update {
                        it.copy(loading = false, isRefreshing = false, isLoadingMore = false, error = error.message ?: "Error inesperado")
                    }
                }
            }
        }
    }

    companion object {
        private const val PAGE_SIZE = 20
    }
}
