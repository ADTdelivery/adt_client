package com.adt.adtclient.feature.registration.di

import com.adt.adtclient.core.ubigeo.UbigeoProvider
import com.adt.adtclient.data.repository.RegisterClienteRepositoryImpl
import com.adt.adtclient.domain.repository.RegisterClienteRepository
import com.adt.adtclient.feature.registration.presentation.RegisterClientViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

/**
 * Flujo "Registrar cliente" (alcanzable desde el login vía "Únete a la
 * flota"). Backend implementado desde 2026-08-25 — ver
 * `context/registrar-cliente-servicios-implementados.md` — así que
 * `RegisterClienteRepository` ya llama al `ApiService` real, no simula nada.
 * `UbigeoProvider` sigue siendo el dataset estático de provincias/distritos
 * del Perú (no viene de backend). `SessionManager`/`ApiService`/
 * `PlatformActions` no se declaran acá — ya están registrados en otros
 * módulos (`dataModule`/`networkModule`/plataforma), Koin los resuelve entre
 * módulos.
 */
val registrationModule = module {
    single { UbigeoProvider() }
    single<RegisterClienteRepository> { RegisterClienteRepositoryImpl(get()) }
    viewModel { RegisterClientViewModel(get(), get(), get(), get()) }
}
