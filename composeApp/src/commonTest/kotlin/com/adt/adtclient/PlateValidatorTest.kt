package com.adt.adtclient

import com.adt.adtclient.domain.util.PlateValidator
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class PlateValidatorTest {

    @Test
    fun filterInput_removes_symbols() {
        assertEquals("ABC123", PlateValidator.filterInput("ABC-123"))
    }

    @Test
    fun filterInput_converts_to_uppercase() {
        assertEquals("ABC123", PlateValidator.filterInput("abc123"))
    }

    @Test
    fun filterInput_truncates_to_6_chars() {
        assertEquals("ABCDEF", PlateValidator.filterInput("ABCDEFGH"))
    }

    @Test
    fun filterInput_removes_spaces_and_special_chars() {
        assertEquals("ABC123", PlateValidator.filterInput("A B C! 1@2#3"))
    }

    @Test
    fun isDisplayValid_false_for_3_chars() {
        assertFalse(PlateValidator.isValidForDisplay("ABC"))
    }

    @Test
    fun isDisplayValid_false_for_empty() {
        assertFalse(PlateValidator.isValidForDisplay(""))
    }

    @Test
    fun isDisplayValid_true_for_6_alphanumeric_chars() {
        assertTrue(PlateValidator.isValidForDisplay("ABC123"))
    }

    @Test
    fun isDisplayValid_true_for_4_chars() {
        assertTrue(PlateValidator.isValidForDisplay("9699"))
    }

    @Test
    fun isDisplayValid_true_for_7_chars() {
        assertTrue(PlateValidator.isValidForDisplay("ABC1234"))
    }

    @Test
    fun formatForApi_returns_uppercase_no_hyphen() {
        assertEquals("ABC123", PlateValidator.formatForApi("ABC123"))
    }

    @Test
    fun formatForApi_handles_lowercase_input() {
        assertEquals("ABC123", PlateValidator.formatForApi("abc123"))
    }

    @Test
    fun formatForApi_strips_symbols() {
        assertEquals("ABC123", PlateValidator.formatForApi("ABC-123"))
    }

    @Test
    fun formatForApi_returns_short_input_unchanged() {
        assertEquals("ABC", PlateValidator.formatForApi("ABC"))
    }

    @Test
    fun isApiValid_accepts_ABC123_format() {
        assertTrue(PlateValidator.isValidForApi("ABC123"))
    }

    @Test
    fun isApiValid_accepts_9699NC_format() {
        assertTrue(PlateValidator.isValidForApi("9699NC"))
    }

    @Test
    fun isApiValid_rejects_lowercase() {
        assertFalse(PlateValidator.isValidForApi("abc123"))
    }

    @Test
    fun isApiValid_rejects_too_short() {
        assertFalse(PlateValidator.isValidForApi("AB"))
    }
}
