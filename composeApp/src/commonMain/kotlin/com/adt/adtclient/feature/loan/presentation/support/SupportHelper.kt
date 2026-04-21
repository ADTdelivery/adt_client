package com.adt.adtclient.feature.loan.presentation.support

import androidx.compose.ui.graphics.Color
import com.adt.adtclient.domain.model.ContactRole

/**
 * Pure helper logic for support contacts — testable without platform dependencies.
 */
object SupportHelper {

    /**
     * Cleans phone number for WhatsApp URL: "+51 987 654 321" → "51987654321"
     */
    fun cleanPhoneForWhatsApp(phone: String): String =
        phone.replace("+", "").replace(" ", "").replace("-", "")

    /**
     * Returns (backgroundColor, textColor) pair for a ContactRole badge.
     */
    fun badgeColors(role: ContactRole): Pair<Color, Color> = when (role) {
        ContactRole.SUPPORT     -> Pair(Color(0xFFEFE8FC), Color(0xFF2F0A6B))
        ContactRole.COLLECTIONS -> Pair(Color(0xFFFEF9E7), Color(0xFFB7770D))
        ContactRole.EMERGENCY   -> Pair(Color(0xFFFDEDEC), Color(0xFFC0392B))
    }

    /**
     * Human-readable label for a ContactRole.
     */
    fun roleLabel(role: ContactRole): String = when (role) {
        ContactRole.SUPPORT     -> "Soporte general"
        ContactRole.COLLECTIONS -> "Cobranzas"
        ContactRole.EMERGENCY   -> "Emergencia"
    }
}
