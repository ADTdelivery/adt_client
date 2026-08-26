package com.adt.adtclient.feature.incidentreport.di

import com.adt.adtclient.core.network.createIncidentReportHttpClient
import com.adt.adtclient.core.network.createPlatformEngine
import com.adt.adtclient.data.local.IncidentReportLocalStore
import com.adt.adtclient.data.remote.IncidentReportApiService
import com.adt.adtclient.data.remote.S3UploadClient
import com.adt.adtclient.data.repository.IncidentReportRepositoryImpl
import com.adt.adtclient.domain.repository.IncidentReportRepository
import com.adt.adtclient.feature.incidentreport.presentation.CreateIncidentReportViewModel
import com.adt.adtclient.feature.incidentreport.presentation.IncidentCategoriesViewModel
import com.adt.adtclient.feature.incidentreport.presentation.IncidentReportsFeedViewModel
import com.adt.adtclient.feature.incidentreport.sync.IncidentReportSyncCoordinator
import org.koin.core.module.dsl.viewModel
import org.koin.core.qualifier.named
import org.koin.dsl.module

/**
 * Flujo de reportes de incidentes (app-logica-movil-kmp.md,
 * api-referencia-servicios.md). Registrado aparte del resto porque habla con
 * un backend/host distinto al del resto de la app (ver
 * NetworkConstants.MOBILE_BASE_URL) y usa su propia credencial (API key fija
 * de la app, no requiere login de persona para leer/reportar). Excepción:
 * `CreateIncidentReportViewModel` sí inyecta `SessionManager` (registrado en
 * `core/di/Modules.kt`, mismo contenedor Koin) desde 2026-08-20, para
 * prellenar los datos del reportante desde la sesión por placa — Koin
 * resuelve `get()` a través de todos los módulos cargados, no hace falta
 * declarar `SessionManager` de nuevo acá.
 */
private val INCIDENT_REPORT_HTTP_CLIENT = named("incidentReportHttpClient")

val incidentReportModule = module {
    single { IncidentReportLocalStore(get()) }

    // HttpClient propio: otro host, sin headers de sesión del backend de
    // préstamos (ver createIncidentReportHttpClient). Calificado porque
    // networkModule ya registra un HttpClient sin calificar para ese backend
    // — sin el named(), Koin choca por tener dos definiciones del mismo tipo.
    single(INCIDENT_REPORT_HTTP_CLIENT) {
        createIncidentReportHttpClient(engine = createPlatformEngine(), isDebug = true)
    }
    single { IncidentReportApiService(get(INCIDENT_REPORT_HTTP_CLIENT)) }

    // Engine propio también para S3 (no el HttpClient principal ni el de arriba): ver S3UploadClient.
    single { S3UploadClient(createPlatformEngine()) }

    single<IncidentReportRepository> { IncidentReportRepositoryImpl(get(), get(), get(), get()) }
    single { IncidentReportSyncCoordinator(get(), get()) }

    viewModel { IncidentCategoriesViewModel(get()) }
    viewModel { CreateIncidentReportViewModel(get(), get(), get(), get()) }
    viewModel { IncidentReportsFeedViewModel(get(), get()) }
}
