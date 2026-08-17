package com.adt.adtclient.feature.tracking.di

import com.adt.adtclient.core.network.createPlatformEngine
import com.adt.adtclient.core.network.createTraccarHttpClient
import com.adt.adtclient.data.remote.TraccarSocketDataSource
import com.adt.adtclient.data.repository.TraccarRepositoryImpl
import com.adt.adtclient.domain.repository.TraccarRepository
import com.adt.adtclient.domain.usecase.TraccarUseCase
import com.adt.adtclient.feature.tracking.presentation.VehicleTrackingViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.core.qualifier.named
import org.koin.dsl.module

/**
 * Rastreo GPS de vehículos (Traccar, ver API-traccar-credentials.md).
 * `TraccarRepositoryImpl` necesita DOS HttpClient: el `ApiService`/cliente
 * principal sin calificar de `networkModule` (paso 1, pedir credenciales al
 * backend Odoo filtrando por placa) y este cliente aparte con cookies
 * habilitadas (pasos 2 y 3, hablan directo con el servidor Traccar dinámico
 * de esas credenciales) — de ahí el named(), para no chocar con el
 * HttpClient sin calificar de networkModule.
 */
private val TRACCAR_HTTP_CLIENT = named("traccarHttpClient")

val trackingModule = module {
    single(TRACCAR_HTTP_CLIENT) {
        createTraccarHttpClient(engine = createPlatformEngine(), isDebug = true)
    }
    single { TraccarSocketDataSource(get(TRACCAR_HTTP_CLIENT)) }
    single<TraccarRepository> { TraccarRepositoryImpl(get(), get(TRACCAR_HTTP_CLIENT), get()) }
    single { TraccarUseCase(get()) }

    // sessionManager (placa guardada por el login) y ReverseGeocoder
    // (dirección legible para la sección "Ubicación" del bottom sheet) ya
    // registrados sin calificar en dataModule/platformModule.
    viewModel { VehicleTrackingViewModel(get(), get(), get()) }
}
