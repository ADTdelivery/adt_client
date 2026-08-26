package com.adt.adtclient.sell.presentation.finaldelivery

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.adt.adtclient.sell.domain.usecase.UpdateExpedienteUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.File
import android.util.Base64

data class FinalDeliveryUiState(
    val expedienteId: Int = 0,
    val fotoEntregaUri: String? = null,
    val placa: String = "",
    val chasis: String = "",
    val isLoading: Boolean = false,
    val isValid: Boolean = false,
    val successMessage: String? = null,
    val errorMessage: String? = null
)

class FinalDeliveryViewModel(
    private val expedienteId: Int,
    private val updateExpedienteUseCase: UpdateExpedienteUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(FinalDeliveryUiState(expedienteId = expedienteId))
    val uiState: StateFlow<FinalDeliveryUiState> = _uiState.asStateFlow()

    fun onPhotoSelected(photoPath: String) {
        _uiState.value = _uiState.value.copy(
            fotoEntregaUri = photoPath
        )
        validateForm()
    }

    fun onPlacaChanged(placa: String) {
        _uiState.value = _uiState.value.copy(placa = placa)
        validateForm()
    }

    fun onChasisChanged(chasis: String) {
        _uiState.value = _uiState.value.copy(chasis = chasis)
        validateForm()
    }

    private fun validateForm() {
        val state = _uiState.value
        // Al menos uno de los campos debe estar lleno
        val isValid = state.fotoEntregaUri != null ||
                      state.placa.isNotBlank() ||
                      state.chasis.isNotBlank()
        _uiState.value = state.copy(isValid = isValid)
    }

    fun onCompleteFile() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isLoading = true,
                errorMessage = null
            )

            val state = _uiState.value
            val vals = mutableMapOf<String, Any>()

            // Agregar foto si existe
            if (state.fotoEntregaUri != null) {
                val base64Photo = convertImageToBase64(state.fotoEntregaUri)
                if (base64Photo != null) {
                    vals["foto_entrega"] = base64Photo
                }
            }

            // Agregar placa si no está vacía
            if (state.placa.isNotBlank()) {
                vals["placa"] = state.placa
            }

            // Agregar chasis si no está vacío
            if (state.chasis.isNotBlank()) {
                vals["chasis"] = state.chasis
            }

            // Llamar al servicio de actualización
            val result = updateExpedienteUseCase(expedienteId, vals)

            result.fold(
                onSuccess = {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        successMessage = "Expediente actualizado correctamente. Los datos han sido sincronizados con Odoo."
                    )
                },
                onFailure = { error ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = error.message ?: "Error al actualizar el expediente"
                    )
                }
            )
        }
    }

    fun clearMessages() {
        _uiState.value = _uiState.value.copy(
            successMessage = null,
            errorMessage = null
        )
    }

    private fun convertImageToBase64(imagePath: String): String? {
        return try {
            val file = File(imagePath)
            if (!file.exists()) return null

            val bytes = file.readBytes()
            Base64.encodeToString(bytes, Base64.NO_WRAP)
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
}
