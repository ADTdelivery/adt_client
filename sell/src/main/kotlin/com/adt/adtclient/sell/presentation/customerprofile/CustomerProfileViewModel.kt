package com.adt.adtclient.sell.presentation.customerprofile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.adt.adtclient.sell.data.local.TokenManager
import com.adt.adtclient.sell.domain.usecase.GetPartnerCardUseCase
import com.adt.adtclient.sell.domain.usecase.UpdatePartnerUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class CustomerProfileViewModel(
    private val partnerId: Int,
    private val getPartnerCardUseCase: GetPartnerCardUseCase,
    private val updatePartnerUseCase: UpdatePartnerUseCase,
    private val tokenManager: TokenManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(CustomerProfileUiState())
    val uiState: StateFlow<CustomerProfileUiState> = _uiState.asStateFlow()

    // Original values to detect dirty state
    private var originalOccupation = ""
    private var originalNationality = ""
    private var originalPhone = ""
    private var originalMobile = ""
    private var originalEmail = ""
    private var originalStreet = ""
    private var originalCity = ""

    init {
        loadCustomerProfile()
    }

    private fun loadCustomerProfile() {
        viewModelScope.launch {
            _uiState.value = CustomerProfileUiState(isLoading = true)

            val result = getPartnerCardUseCase(partnerId)

            result.fold(
                onSuccess = { profile ->
                    val p = profile.partner
                    originalOccupation = p.occupation ?: ""
                    originalNationality = p.nationality ?: ""
                    originalPhone = p.phone ?: ""
                    originalMobile = p.mobile ?: ""
                    originalEmail = p.email ?: ""
                    originalStreet = p.street ?: ""
                    originalCity = p.city ?: ""

                    _uiState.value = CustomerProfileUiState(
                        isLoading = false,
                        customerProfile = profile,
                        selectedOccupation = originalOccupation,
                        selectedNationality = originalNationality,
                        phone = originalPhone,
                        mobile = originalMobile,
                        email = originalEmail,
                        street = originalStreet,
                        selectedCity = originalCity,
                        isDirty = false
                    )
                },
                onFailure = { error ->
                    _uiState.value = CustomerProfileUiState(
                        isLoading = false,
                        errorMessage = error.message ?: "Error al cargar el perfil"
                    )
                }
            )
        }
    }

    private fun checkDirty(
        occupation: String = _uiState.value.selectedOccupation,
        nationality: String = _uiState.value.selectedNationality,
        phone: String = _uiState.value.phone,
        mobile: String = _uiState.value.mobile,
        email: String = _uiState.value.email,
        street: String = _uiState.value.street,
        city: String = _uiState.value.selectedCity
    ): Boolean =
        occupation != originalOccupation ||
        nationality != originalNationality ||
        phone != originalPhone ||
        mobile != originalMobile ||
        email != originalEmail ||
        street != originalStreet ||
        city != originalCity

    fun onOccupationChanged(value: String) {
        _uiState.value = _uiState.value.copy(
            selectedOccupation = value,
            isDirty = checkDirty(occupation = value),
            saveSuccess = false, saveError = null
        )
    }

    fun onNationalityChanged(value: String) {
        _uiState.value = _uiState.value.copy(
            selectedNationality = value,
            isDirty = checkDirty(nationality = value),
            saveSuccess = false, saveError = null
        )
    }

    fun onPhoneChanged(value: String) {
        _uiState.value = _uiState.value.copy(
            phone = value,
            isDirty = checkDirty(phone = value),
            saveSuccess = false, saveError = null
        )
    }

    fun onMobileChanged(value: String) {
        _uiState.value = _uiState.value.copy(
            mobile = value,
            isDirty = checkDirty(mobile = value),
            saveSuccess = false, saveError = null
        )
    }

    fun onEmailChanged(value: String) {
        _uiState.value = _uiState.value.copy(
            email = value,
            isDirty = checkDirty(email = value),
            saveSuccess = false, saveError = null
        )
    }

    fun onStreetChanged(value: String) {
        _uiState.value = _uiState.value.copy(
            street = value,
            isDirty = checkDirty(street = value),
            saveSuccess = false, saveError = null
        )
    }

    fun onCityChanged(value: String) {
        _uiState.value = _uiState.value.copy(
            selectedCity = value,
            isDirty = checkDirty(city = value),
            saveSuccess = false, saveError = null
        )
    }

    fun onSave() {
        val state = _uiState.value
        if (state.isSaving || !state.isDirty) return

        viewModelScope.launch {
            _uiState.value = state.copy(isSaving = true, saveError = null)

            val idAsesor = tokenManager.getUserId()

            val result = try {
                updatePartnerUseCase(
                    idAsesor = idAsesor,
                    partnerId = partnerId,
                    occupation = state.selectedOccupation.takeIf { it.isNotBlank() },
                    nationality = state.selectedNationality.takeIf { it.isNotBlank() },
                    phone = state.phone.takeIf { it.isNotBlank() },
                    mobile = state.mobile.takeIf { it.isNotBlank() },
                    email = state.email.takeIf { it.isNotBlank() },
                    street = state.street.takeIf { it.isNotBlank() },
                    city = state.selectedCity.takeIf { it.isNotBlank() }
                )
            } catch (t: Throwable) {
                Result.failure(t)
            }

            result.fold(
                onSuccess = {
                    // Update originals so dirty resets
                    originalOccupation = state.selectedOccupation
                    originalNationality = state.selectedNationality
                    originalPhone = state.phone
                    originalMobile = state.mobile
                    originalEmail = state.email
                    originalStreet = state.street
                    originalCity = state.selectedCity

                    _uiState.value = _uiState.value.copy(
                        isSaving = false,
                        saveSuccess = true,
                        isDirty = false,
                        // legacy
                        occupationUpdateSuccess = true,
                        isUpdatingOccupation = false
                    )
                },
                onFailure = { error ->
                    _uiState.value = _uiState.value.copy(
                        isSaving = false,
                        saveError = error.message ?: "Error al guardar los cambios",
                        // legacy
                        isUpdatingOccupation = false,
                        occupationUpdateError = error.message
                    )
                }
            )
        }
    }

    fun dismissSaveSuccess() {
        _uiState.value = _uiState.value.copy(saveSuccess = false, occupationUpdateSuccess = false)
    }

    // Legacy
    fun onUpdateOccupation() = onSave()
    fun dismissOccupationSuccess() = dismissSaveSuccess()

    fun retry() {
        loadCustomerProfile()
    }
}
