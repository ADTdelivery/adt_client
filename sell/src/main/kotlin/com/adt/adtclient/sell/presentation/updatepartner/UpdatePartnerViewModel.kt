package com.adt.adtclient.sell.presentation.updatepartner

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.adt.adtclient.sell.domain.model.PartnerSearchResult
import com.adt.adtclient.sell.domain.usecase.UpdatePartnerUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class UpdatePartnerViewModel(
    private val updatePartnerUseCase: UpdatePartnerUseCase,
    private val idAsesor: Int,
    initialPartner: PartnerSearchResult
) : ViewModel() {

    private val _uiState = MutableStateFlow(UpdatePartnerUiState.fromPartnerSearchResult(initialPartner))
    val uiState: StateFlow<UpdatePartnerUiState> = _uiState.asStateFlow()

    fun onNameChanged(value: String) {
        val error = if (value.isNotEmpty() && value.length < 10) {
            "El nombre debe tener al menos 10 caracteres"
        } else null
        _uiState.value = _uiState.value.copy(
            name = value,
            nameError = error,
            errorMessage = null
        )
    }

    fun onNationalityChanged(value: String) {
        _uiState.value = _uiState.value.copy(nationality = value)
    }

    fun onOccupationChanged(value: String) {
        _uiState.value = _uiState.value.copy(occupation = value)
    }

    fun onMobileChanged(value: String) {
        val error = if (value.isNotEmpty() && value.length < 9) {
            "El celular debe tener al menos 9 dígitos"
        } else null
        _uiState.value = _uiState.value.copy(
            mobile = value,
            mobileError = error,
            errorMessage = null
        )
    }

    fun onStreetChanged(value: String) {
        val error = if (value.isNotEmpty() && value.length < 10) {
            "La dirección debe tener al menos 10 caracteres"
        } else null
        _uiState.value = _uiState.value.copy(
            street = value,
            streetError = error
        )
    }

    fun onCityChanged(value: String) {
        _uiState.value = _uiState.value.copy(city = value)
    }

    fun onStateIdChanged(value: String) {
        _uiState.value = _uiState.value.copy(stateId = value)
    }

    fun onPhoneChanged(value: String) {
        val error = if (value.isNotEmpty() && value.length < 9) {
            "El teléfono debe tener al menos 9 dígitos"
        } else null
        _uiState.value = _uiState.value.copy(
            phone = value,
            phoneError = error
        )
    }

    fun onEmailChanged(value: String) {
        _uiState.value = _uiState.value.copy(email = value)
    }

    fun onMaritalStatusChanged(value: String) {
        _uiState.value = _uiState.value.copy(maritalStatus = value)
    }

    fun onChildrenCountChanged(value: String) {
        _uiState.value = _uiState.value.copy(childrenCount = value)
    }

    fun onUpdatePartner() {
        if (_uiState.value.isLoading) return
        if (_uiState.value.nameError != null) return
        if (_uiState.value.mobileError != null) return
        if (_uiState.value.phoneError != null) return
        if (_uiState.value.streetError != null) return

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)

            val state = _uiState.value

            // Solo enviar los campos que se completaron
            val result = try {
                updatePartnerUseCase(
                    idAsesor = idAsesor,
                    partnerId = state.partnerId,
                    name = state.name.takeIf { it.isNotBlank() },
                    documentNumber = null, // No actualizar DNI
                    nationality = state.nationality.takeIf { it.isNotBlank() },
                    occupation = state.occupation.takeIf { it.isNotBlank() },
                    mobile = state.mobile.takeIf { it.isNotBlank() },
                    street = state.street.takeIf { it.isNotBlank() },
                    city = state.city.takeIf { it.isNotBlank() },
                    stateId = state.stateId.takeIf { it.isNotBlank() },
                    countryId = state.countryId.takeIf { it.isNotBlank() },
                    phone = state.phone.takeIf { it.isNotBlank() },
                    email = state.email.takeIf { it.isNotBlank() },
                    maritalStatus = state.maritalStatus.takeIf { it.isNotBlank() },
                    childrenCount = state.childrenCount.takeIf { it.isNotBlank() }
                )
            } catch (t: Throwable) {
                Result.failure<com.adt.adtclient.sell.domain.model.Partner>(t)
            }

            _uiState.value = _uiState.value.copy(isLoading = false)

            result.fold(
                onSuccess = { partner ->
                    _uiState.value = _uiState.value.copy(
                        updatedPartner = partner,
                        successMessage = "¡Información actualizada con éxito!",
                        errorMessage = null
                    )
                },
                onFailure = { error ->
                    _uiState.value = _uiState.value.copy(
                        errorMessage = error.message ?: "Error al actualizar la información",
                        successMessage = null
                    )
                }
            )
        }
    }
}
