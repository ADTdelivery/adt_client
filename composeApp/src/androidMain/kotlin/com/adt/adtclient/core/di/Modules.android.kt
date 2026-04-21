package com.adt.adtclient.core.di

import com.adt.adtclient.core.network.AndroidDeviceInfoProvider
import com.adt.adtclient.core.network.DeviceInfoProvider
import com.adt.adtclient.core.network.NetworkMonitor
import com.adt.adtclient.core.platform.AndroidPlatformActions
import com.adt.adtclient.core.platform.PlatformActions
import org.koin.core.module.Module
import org.koin.dsl.module

actual fun platformModule(): Module = module {
    single<DeviceInfoProvider> { AndroidDeviceInfoProvider(get()) }
    single { NetworkMonitor(get()) }
    single<PlatformActions> { AndroidPlatformActions(get()) }
}
