package com.adt.adtclient

import com.adt.adtclient.core.platform.PlatformActions
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * Sprint 03 — PlatformActions contract tests using a fake implementation.
 * Verifies that clipboard receives full unmasked number, dialer gets correct phone, etc.
 */
class PlatformActionsTest {

    private class FakePlatformActions : PlatformActions {
        var lastClipboardText: String? = null
        var lastClipboardLabel: String? = null
        var lastDialerPhone: String? = null
        var lastWhatsAppPhone: String? = null
        var whatsAppInstalled: Boolean = true

        override fun copyToClipboard(text: String, label: String) {
            lastClipboardText = text
            lastClipboardLabel = label
        }

        override fun openDialer(phone: String) {
            lastDialerPhone = phone
        }

        override fun openWhatsApp(phone: String, message: String?, onNotInstalled: () -> Unit) {
            lastWhatsAppPhone = phone
            if (!whatsAppInstalled) {
                onNotInstalled()
            }
        }

        override fun pickImage(onResult: (String?) -> Unit) {
            TODO("Not yet implemented")
        }

        override fun takePhoto(onResult: (String?) -> Unit) {
            TODO("Not yet implemented")
        }

        override fun downloadFile(url: String, fileName: String?) {
            TODO("Not yet implemented")
        }

        override fun showToast(message: String) {
            TODO("Not yet implemented")
        }

        override fun readFileAsBase64(
            pathOrUri: String,
            onResult: (String?) -> Unit
        ) {
            TODO("Not yet implemented")
        }
    }

    @Test
    fun clipboard_receives_full_unmasked_number() {
        val actions = FakePlatformActions()
        val fullNumber = "194-12345678-0-12"
        actions.copyToClipboard(fullNumber, "account_number")
        assertEquals(fullNumber, actions.lastClipboardText)
    }

    @Test
    fun clipboard_label_is_set_correctly() {
        val actions = FakePlatformActions()
        actions.copyToClipboard("123", "phone")
        assertEquals("phone", actions.lastClipboardLabel)
    }

    @Test
    fun openDialer_receives_phone_as_is() {
        val actions = FakePlatformActions()
        actions.openDialer("+51 011 234 567")
        assertEquals("+51 011 234 567", actions.lastDialerPhone)
    }

    @Test
    fun openWhatsApp_receives_phone_and_calls_back_when_not_installed() {
        val actions = FakePlatformActions()
        actions.whatsAppInstalled = false
        var callbackInvoked = false
        actions.openWhatsApp("+51987654321") { callbackInvoked = true }
        assertTrue(callbackInvoked, "onNotInstalled should be called when WA is not installed")
    }

    @Test
    fun openWhatsApp_does_not_call_back_when_installed() {
        val actions = FakePlatformActions()
        actions.whatsAppInstalled = true
        var callbackInvoked = false
        actions.openWhatsApp("+51987654321") { callbackInvoked = true }
        assertEquals(false, callbackInvoked)
    }
}
