package com.adt.adtclient.core.platform

import platform.Foundation.NSString
import platform.Foundation.NSURL
import platform.UIKit.UIApplication
import platform.UIKit.UIPasteboard

class IosPlatformActions : PlatformActions {

    override fun copyToClipboard(text: String, label: String) {
        UIPasteboard.generalPasteboard.string = text
    }

    override fun openDialer(phone: String) {
        val url = NSURL.URLWithString("tel:$phone") ?: return
        UIApplication.sharedApplication.openURL(url)
    }

    override fun openWhatsApp(phone: String, onNotInstalled: () -> Unit) {
        val clean = phone.replace("+", "").replace(" ", "")
        val url = NSURL.URLWithString("https://wa.me/$clean") ?: return
        val waUrl = NSURL.URLWithString("whatsapp://")
        if (waUrl != null && UIApplication.sharedApplication.canOpenURL(waUrl)) {
            UIApplication.sharedApplication.openURL(url)
        } else {
            onNotInstalled()
        }
    }
}
