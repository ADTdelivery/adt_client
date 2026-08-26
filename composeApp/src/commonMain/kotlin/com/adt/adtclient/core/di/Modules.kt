package com.adt.adtclient.core.di

import com.adt.adtclient.core.network.DeviceInfoProvider
import com.adt.adtclient.core.network.NetworkMonitor
import com.adt.adtclient.core.network.createHttpClient
import com.adt.adtclient.core.network.createPlatformEngine
import com.adt.adtclient.core.storage.SessionManager
import com.adt.adtclient.data.remote.ApiService
import com.adt.adtclient.feature.auth.di.authModule
import com.adt.adtclient.feature.documents.di.documentsModule
import com.adt.adtclient.feature.loan.di.loanModule
import com.adt.adtclient.feature.notifications.di.notificationsModule
import com.adt.adtclient.feature.profile.di.profileModule
import com.adt.adtclient.feature.promotions.di.promotionsModule
import com.adt.adtclient.feature.papeletas.di.papeletasModule
import com.adt.adtclient.feature.catalog.di.catalogModule
import com.adt.adtclient.feature.preventivemaintenance.di.preventiveMaintenanceModule
import com.adt.adtclient.feature.incidentreport.di.incidentReportModule
import com.adt.adtclient.feature.tracking.di.trackingModule
import com.adt.adtclient.feature.contentitems.di.contentItemsModule
import com.adt.adtclient.feature.vehiclehome.di.vehicleHomeModule
import com.adt.adtclient.feature.registration.di.registrationModule
import com.russhwolf.settings.Settings
import org.koin.core.module.Module
import org.koin.dsl.module

/**
 * Common DI modules shared across all platforms.
 * Platform-specific modules must provide: DeviceInfoProvider, NetworkMonitor, Settings
 */

val dataModule = module {
    single { Settings() }
    // SessionManager also depends on LoanCache (loanModule) so that
    // clearSession() can wipe that in-memory cache along with the
    // persisted session data — see SessionManager.clearSession().
    single { SessionManager(get(), get()) }
}

val networkModule = module {
    single {
        createHttpClient(
            engine = createPlatformEngine(),
            sessionManager = get(),
            deviceInfoProvider = get(),
            isDebug = true // TODO: switch based on build type
        )
    }
    single { ApiService(get()) }
}

/**
 * All common modules. Combine with platform-specific modules in initKoin().
 */
val commonModules = listOf(
    dataModule, networkModule, authModule, loanModule,
    documentsModule, notificationsModule, promotionsModule, profileModule,
    com.adt.adtclient.feature.maintenance.di.maintenanceModule,
    papeletasModule, catalogModule, preventiveMaintenanceModule, incidentReportModule,
    trackingModule, contentItemsModule, vehicleHomeModule, registrationModule
)

/**
 * Platform-specific modules must be provided by each platform.
 * See: androidModule, iosModule
 */
expect fun platformModule(): Module
