package com.adt.adtclient.core.di

import com.adt.adtclient.core.network.AndroidDeviceInfoProvider
import com.adt.adtclient.core.network.DeviceInfoProvider
import com.adt.adtclient.core.network.NetworkMonitor
import com.adt.adtclient.core.platform.AndroidLocationProvider
import com.adt.adtclient.core.platform.AndroidPlatformActions
import com.adt.adtclient.core.platform.AndroidReverseGeocoder
import com.adt.adtclient.core.platform.LocationProvider
import com.adt.adtclient.core.platform.PlatformActions
import com.adt.adtclient.core.platform.ReverseGeocoder
import org.koin.core.module.Module
import org.koin.dsl.module

actual fun platformModule(): Module = module {
    single<DeviceInfoProvider> { AndroidDeviceInfoProvider(get()) }
    single { NetworkMonitor(get()) }
    // Pass a debug flag (true for now). If you have a build flag, replace with that value.
    single<PlatformActions> { AndroidPlatformActions(get(), false) }
    single<LocationProvider> { AndroidLocationProvider(get()) }
    single<ReverseGeocoder> { AndroidReverseGeocoder(get()) }
}
