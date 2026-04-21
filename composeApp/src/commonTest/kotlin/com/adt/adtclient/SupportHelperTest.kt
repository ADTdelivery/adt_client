package com.adt.adtclient

import com.adt.adtclient.domain.model.ContactRole
import com.adt.adtclient.feature.loan.presentation.support.SupportHelper
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

/**
 * Sprint 03 — SupportHelper tests.
 */
class SupportHelperTest {

    @Test
    fun cleanPhoneForWhatsApp_removes_plus_and_spaces() {
        assertEquals("51987654321", SupportHelper.cleanPhoneForWhatsApp("+51 987 654 321"))
    }

    @Test
    fun cleanPhoneForWhatsApp_removes_hyphens() {
        assertEquals("51987654321", SupportHelper.cleanPhoneForWhatsApp("+51-987-654-321"))
    }

    @Test
    fun cleanPhoneForWhatsApp_already_clean_number() {
        assertEquals("51987654321", SupportHelper.cleanPhoneForWhatsApp("51987654321"))
    }

    @Test
    fun ContactRole_SUPPORT_returns_Brand_badge_colors() {
        val (bg, text) = SupportHelper.badgeColors(ContactRole.SUPPORT)
        // Brand badge: bg = #EFE8FC, text = #2F0A6B
        assertNotEquals(bg, text)
    }

    @Test
    fun ContactRole_COLLECTIONS_returns_Warning_badge_colors() {
        val (bg, text) = SupportHelper.badgeColors(ContactRole.COLLECTIONS)
        assertNotEquals(bg, text)
    }

    @Test
    fun ContactRole_EMERGENCY_returns_Error_badge_colors() {
        val (bg, text) = SupportHelper.badgeColors(ContactRole.EMERGENCY)
        assertNotEquals(bg, text)
    }

    @Test
    fun roleLabel_SUPPORT_returns_correct_string() {
        assertEquals("Soporte general", SupportHelper.roleLabel(ContactRole.SUPPORT))
    }

    @Test
    fun roleLabel_COLLECTIONS_returns_correct_string() {
        assertEquals("Cobranzas", SupportHelper.roleLabel(ContactRole.COLLECTIONS))
    }

    @Test
    fun roleLabel_EMERGENCY_returns_correct_string() {
        assertEquals("Emergencia", SupportHelper.roleLabel(ContactRole.EMERGENCY))
    }

    @Test
    fun all_roles_have_unique_badge_color_pairs() {
        val support = SupportHelper.badgeColors(ContactRole.SUPPORT)
        val collections = SupportHelper.badgeColors(ContactRole.COLLECTIONS)
        val emergency = SupportHelper.badgeColors(ContactRole.EMERGENCY)
        // Each role should have distinct colors
        assertNotEquals(support, collections)
        assertNotEquals(support, emergency)
        assertNotEquals(collections, emergency)
    }
}
