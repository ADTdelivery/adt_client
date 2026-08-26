package com.adt.adtclient.sell.presentation.customerprofile

import com.adt.adtclient.sell.domain.model.CustomerProfile

data class CustomerProfileUiState(
    val isLoading: Boolean = true,
    val customerProfile: CustomerProfile? = null,
    val errorMessage: String? = null,

    // Editable fields
    val selectedOccupation: String = "",
    val selectedNationality: String = "",
    val phone: String = "",
    val mobile: String = "",
    val email: String = "",
    val street: String = "",
    val selectedCity: String = "",

    // Dirty tracking — true when any field differs from loaded value
    val isDirty: Boolean = false,

    // Save state
    val isSaving: Boolean = false,
    val saveSuccess: Boolean = false,
    val saveError: String? = null,

    // Legacy (kept for backward compat, mapped to saveSuccess/saveError)
    val isUpdatingOccupation: Boolean = false,
    val occupationUpdateSuccess: Boolean = false,
    val occupationUpdateError: String? = null
)
