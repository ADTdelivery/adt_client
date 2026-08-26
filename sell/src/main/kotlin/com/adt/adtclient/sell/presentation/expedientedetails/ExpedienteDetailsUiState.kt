package com.adt.adtclient.sell.presentation.expedientedetails

import com.adt.adtclient.sell.domain.model.Expediente
import com.adt.adtclient.sell.domain.usecase.ExpedientePdfDownload

/**
 * Estado de la UI de Detalles del Expediente
 */
data class ExpedienteDetailsUiState(
    val expediente: Expediente? = null,
    val isLoading: Boolean = false,
    val isEditable: Boolean = false,
    val isSaving: Boolean = false,
    val isDownloadingPdf: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null,
    val pdfToOpen: ExpedientePdfDownload? = null,

    // Campos editables
    val updatedFields: MutableMap<String, Any> = mutableMapOf(),

    // Campos faltantes calculados localmente (ignora el campo missing del backend)
    val missingFields: List<String> = emptyList()
) {
    val hasIncompleteData: Boolean
        get() = missingFields.isNotEmpty()
}
