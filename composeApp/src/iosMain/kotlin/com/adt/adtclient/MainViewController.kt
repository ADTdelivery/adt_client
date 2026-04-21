package com.adt.adtclient

import androidx.compose.ui.window.ComposeUIViewController
import com.adt.adtclient.core.di.initKoin

fun MainViewController(): platform.UIKit.UIViewController {
    initKoin()
    return ComposeUIViewController { App() }
}
