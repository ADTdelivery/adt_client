package com.adt.adtclient.domain.util

object PlateValidator {
    private val PLATE_REGEX = Regex("^[A-Z0-9]{4,7}$")
    private val INPUT_REGEX = Regex("^[A-Z0-9]{0,7}$")

    fun formatForApi(rawInput: String): String {
        return rawInput.uppercase().filter { it.isLetterOrDigit() }
    }

    fun isValidForDisplay(input: String): Boolean =
        input.length in 4..7 && INPUT_REGEX.matches(input.uppercase())

    fun isValidForApi(formatted: String): Boolean =
        PLATE_REGEX.matches(formatted)

    fun filterInput(input: String): String =
        input.uppercase().filter { it.isLetterOrDigit() }.take(7)
}
