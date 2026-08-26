package com.adt.adtclient.sell.presentation.partner

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.adt.adtclient.sell.domain.usecase.CreatePartnerUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class CreatePartnerViewModel(
    private val createPartnerUseCase: CreatePartnerUseCase,
    private val idAsesor: Int
) : ViewModel() {
    private val _uiState = MutableStateFlow(CreatePartnerUiState())
    val uiState: StateFlow<CreatePartnerUiState> = _uiState.asStateFlow()

    fun onNombreChanged(value: String) {
        val error = if (value.isNotEmpty() && value.length < 3) {
            "El nombre debe tener al menos 3 caracteres"
        } else null
        _uiState.value = _uiState.value.copy(
            nombre = value,
            nombreError = error,
            errorMessage = null
        )
        // Update full name
        updateFullName()
    }

    fun onApellidoPaternoChanged(value: String) {
        val error = if (value.isNotEmpty() && value.length < 3) {
            "El apellido paterno debe tener al menos 3 caracteres"
        } else null
        _uiState.value = _uiState.value.copy(
            apellidoPaterno = value,
            apellidoPaternoError = error,
            errorMessage = null
        )
        // Update full name
        updateFullName()
    }

    fun onApellidoMaternoChanged(value: String) {
        val error = if (value.isNotEmpty() && value.length < 3) {
            "El apellido materno debe tener al menos 3 caracteres"
        } else null
        _uiState.value = _uiState.value.copy(
            apellidoMaterno = value,
            apellidoMaternoError = error,
            errorMessage = null
        )
        // Update full name
        updateFullName()
    }

    private fun updateFullName() {
        val state = _uiState.value
        val fullName = listOf(state.nombre, state.apellidoPaterno, state.apellidoMaterno)
            .filter { it.isNotBlank() }
            .joinToString(" ")
        _uiState.value = _uiState.value.copy(name = fullName)
    }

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

    fun onDocumentNumberChanged(value: String) {
        val error = if (value.isNotEmpty() && value.length < 8) {
            "ID number must be at least 8 characters long."
        } else null
        _uiState.value = _uiState.value.copy(
            documentNumber = value,
            documentNumberError = error,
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

    fun onCountryIdChanged(value: String) {
        _uiState.value = _uiState.value.copy(countryId = value)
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

    fun onCreatePartner() {
        if (_uiState.value.isLoading) return
        if (_uiState.value.documentNumberError != null) return
        if (_uiState.value.nombreError != null) return
        if (_uiState.value.apellidoPaternoError != null) return
        if (_uiState.value.apellidoMaternoError != null) return
        if (_uiState.value.nameError != null) return
        if (_uiState.value.mobileError != null) return
        if (_uiState.value.streetError != null) return
        if (_uiState.value.phoneError != null) return

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)

            val state = _uiState.value
            val result = try {
                createPartnerUseCase(
                    idAsesor = idAsesor,
                    nombre = state.nombre.takeIf { it.isNotBlank() },
                    apellidoPaterno = state.apellidoPaterno.takeIf { it.isNotBlank() },
                    apellidoMaterno = state.apellidoMaterno.takeIf { it.isNotBlank() },
                    name = state.name,
                    documentNumber = state.documentNumber,
                    nationality = state.nationality.takeIf { it.isNotBlank() },
                    occupation = state.occupation.takeIf { it.isNotBlank() },
                    mobile = state.mobile,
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
                    _uiState.value = _uiState.value.copy(createdPartner = partner)
                },
                onFailure = { error ->
                    _uiState.value = _uiState.value.copy(
                        errorMessage = error.message ?: "Failed to create customer"
                    )
                }
            )
        }
    }
}
