package com.adt.adtclient.sell.presentation.referencias

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.adt.adtclient.sell.data.remote.dto.ExpedienteSummaryDataDto
import com.adt.adtclient.sell.domain.usecase.GetExpedienteSummaryRawUseCase
import com.adt.adtclient.sell.domain.usecase.UpdateExpedienteUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class ReferenceFormState(
    val number: Int,
    val name: String = "",
    val phone: String = "",
    val vinculo: String? = null,
    val vinculoLabel: String? = null
) {
    val isComplete: Boolean
        get() = name.isNotBlank() && phone.isNotBlank() && !vinculo.isNullOrBlank()
}

data class ReferenciasUiState(
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val expedienteId: Int = 0,
    val references: List<ReferenceFormState> = emptyList(),
    val pendingFields: Map<String, Any> = emptyMap(),
    val errorMessage: String? = null,
    val successMessage: String? = null
) {
    val completedCount: Int
        get() = references.count { it.isComplete }
}

class ReferenciasViewModel(
    private val expedienteId: Int,
    private val asesoraId: Int,
    private val getSummaryRawUseCase: GetExpedienteSummaryRawUseCase,
    private val updateExpedienteUseCase: UpdateExpedienteUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(ReferenciasUiState(expedienteId = expedienteId))
    val uiState: StateFlow<ReferenciasUiState> = _uiState.asStateFlow()

    init {
        loadData()
    }

    fun clearMessages() {
        _uiState.value = _uiState.value.copy(errorMessage = null, successMessage = null)
    }

    fun loadData() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            val result = getSummaryRawUseCase(asesoraId)

            result.fold(
                onSuccess = { summaryList ->
                    val data = summaryList.find { it.meta.expedienteId == expedienteId }
                    if (data == null) {
                        _uiState.value = _uiState.value.copy(isLoading = false, errorMessage = "Expediente no encontrado")
                    } else {
                        _uiState.value = mapDtoToState(data)
                    }
                },
                onFailure = { error ->
                    _uiState.value = _uiState.value.copy(isLoading = false, errorMessage = error.message)
                }
            )
        }
    }

    private fun mapDtoToState(dto: ExpedienteSummaryDataDto): ReferenciasUiState {
        fun parseValue(value: Any?): String = when (value) {
            is String -> value
            else -> value?.toString().orEmpty().takeIf { it != "false" } ?: ""
        }

        val refs = listOf(
            dto.referencias?.ref1 to 1,
            dto.referencias?.ref2 to 2,
            dto.referencias?.ref3 to 3,
            dto.referencias?.ref4 to 4
        ).map { (ref, number) ->
            ReferenceFormState(
                number = number,
                name = parseValue(ref?.name),
                phone = parseValue(ref?.phone),
                vinculo = parseValue(ref?.vinculo).ifBlank { null },
                vinculoLabel = ref?.vinculoLabel
            )
        }

        return ReferenciasUiState(
            expedienteId = dto.meta.expedienteId,
            isLoading = false,
            references = refs,
            pendingFields = emptyMap()
        )
    }

    fun onFieldChanged(field: String, value: Any) {
        val pending = _uiState.value.pendingFields.toMutableMap()
        pending[field] = value

        val regex = Regex("ref_(\\d)_(name|phone|vinculo)")
        val match = regex.matchEntire(field)
        val updatedRefs = if (match != null) {
            val number = match.groupValues[1].toInt()
            val type = match.groupValues[2]
            _uiState.value.references.map { ref ->
                if (ref.number != number) ref else when (type) {
                    "name" -> ref.copy(name = value as String)
                    "phone" -> ref.copy(phone = value as String)
                    "vinculo" -> ref.copy(
                        vinculo = value as String,
                        vinculoLabel = when (value) {
                            "familiar" -> "Familiar"
                            "amigo" -> "Amigo"
                            "colega" -> "Colega"
                            "otro" -> "Otro"
                            else -> null
                        }
                    )
                    else -> ref
                }
            }
        } else {
            _uiState.value.references
        }

        _uiState.value = _uiState.value.copy(references = updatedRefs, pendingFields = pending)
    }

    fun onSaveFields() {
        viewModelScope.launch {
            if (_uiState.value.pendingFields.isEmpty()) {
                _uiState.value = _uiState.value.copy(errorMessage = "No hay cambios para guardar")
                return@launch
            }

            _uiState.value = _uiState.value.copy(isSaving = true, errorMessage = null, successMessage = null)
            val result = updateExpedienteUseCase(expedienteId, _uiState.value.pendingFields)
            result.fold(
                onSuccess = {
                    _uiState.value = _uiState.value.copy(isSaving = false, successMessage = "Referencias guardadas con éxito")
                    loadData()
                },
                onFailure = { error ->
                    _uiState.value = _uiState.value.copy(isSaving = false, errorMessage = error.message)
                }
            )
        }
    }
}

