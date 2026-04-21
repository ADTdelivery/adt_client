package com.adt.adtclient

import com.adt.adtclient.feature.loan.presentation.payment.PaymentHelper
import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * Sprint 03 — PaymentHelper tests.
 */
class PaymentHelperTest {

    @Test
    fun maskAccountNumber_shows_only_last_4_chars() {
        assertEquals("•••• 0-12", PaymentHelper.maskAccountNumber("194-12345678-0-12"))
    }

    @Test
    fun maskAccountNumber_returns_full_when_4_or_fewer_chars() {
        assertEquals("1234", PaymentHelper.maskAccountNumber("1234"))
    }

    @Test
    fun maskAccountNumber_returns_full_when_exactly_4_chars() {
        assertEquals("ABCD", PaymentHelper.maskAccountNumber("ABCD"))
    }

    @Test
    fun maskAccountNumber_returns_empty_for_empty_string() {
        assertEquals("", PaymentHelper.maskAccountNumber(""))
    }

    @Test
    fun maskAccountNumber_handles_5_char_number() {
        assertEquals("•••• 2345", PaymentHelper.maskAccountNumber("12345"))
    }

    @Test
    fun maskAccountNumber_preserves_last_4_with_hyphens() {
        assertEquals("•••• 0000", PaymentHelper.maskAccountNumber("123-456-0000"))
    }
}
