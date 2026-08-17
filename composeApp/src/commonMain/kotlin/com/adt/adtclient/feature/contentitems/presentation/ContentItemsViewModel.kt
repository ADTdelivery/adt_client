package com.adt.adtclient.feature.contentitems.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.adt.adtclient.core.ui.UiState
import com.adt.adtclient.core.ui.toUiState
import com.adt.adtclient.domain.model.ContentItem
import com.adt.adtclient.domain.repository.ContentItemsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * Carga los items configurables de una sección (HU-014, ver
 * context/API-content-items.md) — reusable por cualquier pantalla que quiera
 * un carrusel/banner de este tipo, parametrizado por `section` (ver
 * ContentItemsModule, `viewModel { params -> ... }`). Sin login/token: el
 * endpoint es público (`auth='none'`), así que no depende de SessionManager.
 */
class ContentItemsViewModel(
    private val section: String,
    private val contentItemsRepository: ContentItemsRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<UiState<List<ContentItem>>>(UiState.Loading)
    val uiState: StateFlow<UiState<List<ContentItem>>> = _uiState.asStateFlow()

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            _uiState.value = UiState.Loading
            _uiState.value = contentItemsRepository.getContentItems(section).toUiState()
        }
    }
}
