package com.adt.adtclient.sell.domain.model

// Helper para validar campos obligatorios en el flujo New File
object PartnerValidator {

    fun hasAllRequiredFields(partner: PartnerSearchResult): Boolean {
        // isNullOrBlank() valida: null, "", y strings solo con espacios
        return !partner.name.isNullOrBlank() &&
               !partner.documentNumber.isNullOrBlank() &&
               !partner.nationality.isNullOrBlank() &&
               !partner.occupation.isNullOrBlank() &&
               !partner.mobile.isNullOrBlank() &&
                !partner.phone.isNullOrBlank() &&
                !partner.email.isNullOrBlank() &&
                !partner.street.isNullOrBlank() &&
                !partner.city.isNullOrBlank() &&
                !partner.stateId.isNullOrBlank() &&
                !partner.maritalStatus.isNullOrBlank() &&
                !partner.childrenCount.isNullOrBlank()


    }

    fun getMissingFields(partner: PartnerSearchResult): List<String> {
        val missing = mutableListOf<String>()
        if (partner.name.isNullOrBlank()) missing.add("Nombre")
        if (partner.documentNumber.isNullOrBlank()) missing.add("DNI")
        if (partner.nationality.isNullOrBlank()) missing.add("Nacionalidad")
        if (partner.occupation.isNullOrBlank()) missing.add("Ocupación")
        if (partner.mobile.isNullOrBlank()) missing.add("Móvil")
        if (partner.phone.isNullOrBlank()) missing.add("Teléfono")
        if (partner.email.isNullOrBlank()) missing.add("Correo electrónico")
        if (partner.street.isNullOrBlank()) missing.add("Dirección")
        if (partner.city.isNullOrBlank()) missing.add("Ciudad")
        if (partner.stateId.isNullOrBlank()) missing.add("Departamento")
        if (partner.maritalStatus.isNullOrBlank()) missing.add("Estado civil")
        if (partner.childrenCount.isNullOrBlank()) missing.add("Número de hijos")
        if (partner.countryId.isNullOrBlank()) missing.add("País")
        if (partner.countryName.isNullOrBlank()) missing.add("País")
        if (partner.stateName.isNullOrBlank()) missing.add("Departamento")
        if (partner.stateName.isNullOrBlank()) missing.add("Departamento")
        if (partner.nationalityLabel.isNullOrBlank()) missing.add("Nacionalidad")
        if (partner.occupationLabel.isNullOrBlank()) missing.add("Ocupación")

        return missing
    }
}
