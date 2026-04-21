package com.adt.adtclient.feature.loan.presentation.payment

/**
 * Pure masking logic — testable without platform dependencies.
 */
object PaymentHelper {

    /**
     * Masks account number: "194-12345678-0-12" → "•••• 0-12"
     * Shows last 4 chars; returns full string if 4 or fewer chars.
     */
    fun maskAccountNumber(number: String): String {
        return if (number.length > 4) "•••• ${number.takeLast(4)}" else number
    }
}
