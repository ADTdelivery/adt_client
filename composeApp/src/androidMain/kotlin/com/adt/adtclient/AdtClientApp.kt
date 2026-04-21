package com.adt.adtclient

import android.app.Application
import com.adt.adtclient.core.di.initKoin
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.context.startKoin
import com.adt.adtclient.core.di.commonModules
import com.adt.adtclient.core.di.platformModule

/**
 * Application entry point.
 * Initializes Koin DI framework (KMP equivalent of @HiltAndroidApp).
 */
class AdtClientApp : Application() {
    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidLogger()
            androidContext(this@AdtClientApp)
            modules(commonModules + platformModule())
        }
    }
}
