package com.adt.adtclient.core.di

import com.adt.adtclient.core.network.DeviceInfoProvider
import com.adt.adtclient.core.network.IosDeviceInfoProvider
import com.adt.adtclient.core.network.NetworkMonitor
import com.adt.adtclient.core.platform.IosLocationProvider
import com.adt.adtclient.core.platform.IosPlatformActions
import com.adt.adtclient.core.platform.IosReverseGeocoder
import com.adt.adtclient.core.platform.LocationProvider
import com.adt.adtclient.core.platform.PlatformActions
import com.adt.adtclient.core.platform.ReverseGeocoder
import org.koin.core.module.Module
import org.koin.dsl.module

actual fun platformModule(): Module = module {
    single<DeviceInfoProvider> { IosDeviceInfoProvider() }
    single { NetworkMonitor() }
    single<PlatformActions> { IosPlatformActions() }
    single<LocationProvider> { IosLocationProvider() }
    single<ReverseGeocoder> { IosReverseGeocoder() }
}
