package com.adt.adtclient.core.di

import org.koin.core.KoinApplication
import org.koin.core.context.startKoin
import org.koin.core.module.Module

/**
 * Initialize Koin with all common + platform-specific modules.
 * Call this once at app startup (from Application.onCreate on Android,
 * or from MainViewController on iOS).
 */
fun initKoin(
    additionalModules: List<Module> = emptyList()
): KoinApplication {
    return startKoin {
        modules(commonModules + platformModule() + additionalModules)
    }
}
