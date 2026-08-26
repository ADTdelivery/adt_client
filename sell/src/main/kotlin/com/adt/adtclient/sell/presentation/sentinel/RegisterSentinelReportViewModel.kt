package com.adt.adtclient.sell.presentation.sentinel

import android.util.Base64
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.adt.adtclient.sell.data.local.TokenManager
import com.adt.adtclient.sell.data.model.CreateSentinelReportImage
import com.adt.adtclient.sell.domain.usecase.CreateSentinelReportUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.File
import java.text.SimpleDateFormat
import java.util.*

sealed class RegisterSentinelReportUiState {
    object Initial : RegisterSentinelReportUiState()
    object Loading : RegisterSentinelReportUiState()
    data class Success(val recordId: Int, val validUntil: String) : RegisterSentinelReportUiState()
    data class Error(val message: String) : RegisterSentinelReportUiState()
    data class ExistingReport(
        val queryDate: String,
        val queryUser: String,
        val message: String
    ) : RegisterSentinelReportUiState()
}

data class ImageData(
    val path: String,
    val description: String,
    val sequence: Int
)

class RegisterSentinelReportViewModel(
    private val createSentinelReportUseCase: CreateSentinelReportUseCase,
    private val tokenManager: TokenManager
) : ViewModel() {
    private val _uiState = MutableStateFlow<RegisterSentinelReportUiState>(
        RegisterSentinelReportUiState.Initial
    )
    val uiState: StateFlow<RegisterSentinelReportUiState> = _uiState.asStateFlow()

    fun saveReport(advisorName: String, dni: String, images: List<ImageData>) {
        viewModelScope.launch {
            try {
                _uiState.value = RegisterSentinelReportUiState.Loading

                // Validate fields
                if (advisorName.isBlank()) {
                    _uiState.value = RegisterSentinelReportUiState.Error(
                        "El nombre del asesor es requerido"
                    )
                    return@launch
                }

                if (dni.isBlank()) {
                    _uiState.value = RegisterSentinelReportUiState.Error(
                        "El DNI es requerido"
                    )
                    return@launch
                }

                if (images.isEmpty()) {
                    _uiState.value = RegisterSentinelReportUiState.Error(
                        "Debe subir al menos una imagen"
                    )
                    return@launch
                }

                // Validate all images exist
                images.forEach { imageData ->
                    val imageFile = File(imageData.path)
                    if (!imageFile.exists()) {
                        _uiState.value = RegisterSentinelReportUiState.Error(
                            "Una o más imágenes no existen"
                        )
                        return@launch
                    }
                }

                // Get user ID from token
                val userId = tokenManager.getUserId()
                if (userId == null) {
                    _uiState.value = RegisterSentinelReportUiState.Error(
                        "No se pudo obtener el ID del usuario. Inicie sesión nuevamente."
                    )
                    return@launch
                }

                // Convert all images to base64
                val dateFormat = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault())
                val timestamp = dateFormat.format(Date())

                val imageList = images.mapIndexed { index, imageData ->
                    val imageFile = File(imageData.path)
                    val imageBytes = imageFile.readBytes()
                    val base64Image = Base64.encodeToString(imageBytes, Base64.NO_WRAP)
                    val filename = "sentinel_${dni}_pagina${index + 1}_$timestamp.jpg"

                    CreateSentinelReportImage(
                        imageBase64 = base64Image,
                        imageFilename = filename,
                        description = imageData.description,
                        sequence = imageData.sequence
                    )
                }

                // Get current date in format YYYY-MM-DD
                val queryDateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                val currentDate = queryDateFormat.format(Date())

                // Call API
                val response = createSentinelReportUseCase(
                    documentNumber = dni,
                    images = imageList,
                    queryUserId = userId,
                    queryDate = currentDate
                )

                // Handle response
                if (response.result.success) {
                    val recordId = response.result.recordId ?: 0

                    // Calculate valid until date (last day of current month)
                    val calendar = Calendar.getInstance()
                    calendar.set(Calendar.DAY_OF_MONTH, calendar.getActualMaximum(Calendar.DAY_OF_MONTH))
                    val validUntilFormat = SimpleDateFormat("MMMM dd, yyyy", Locale.ENGLISH)
                    val validUntil = validUntilFormat.format(calendar.time)

                    _uiState.value = RegisterSentinelReportUiState.Success(recordId, validUntil)
                } else {
                    // Check if it's an existing report error
                    if (response.result.error == "existing_current_month" && response.result.data != null) {
                        _uiState.value = RegisterSentinelReportUiState.ExistingReport(
                            queryDate = response.result.data.queryDate,
                            queryUser = response.result.data.queryUser,
                            message = response.result.message
                        )
                    } else {
                        _uiState.value = RegisterSentinelReportUiState.Error(
                            response.result.message
                        )
                    }
                }
            } catch (e: Exception) {
                _uiState.value = RegisterSentinelReportUiState.Error(
                    "Error al guardar el reporte: ${e.message}"
                )
            }
        }
    }

    fun resetState() {
        _uiState.value = RegisterSentinelReportUiState.Initial
    }
}


