package com.adt.adtclient.feature.vehiclehome.di

import com.adt.adtclient.data.repository.BeneficiosRepositoryImpl
import com.adt.adtclient.domain.repository.BeneficiosRepository
import com.adt.adtclient.feature.vehiclehome.presentation.AttachVoucherViewModel
import com.adt.adtclient.feature.vehiclehome.presentation.BeneficiosViewModel
import com.adt.adtclient.feature.vehiclehome.presentation.PaymentFlowViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

/**
 * DI de la nueva pantalla "Mi Vehículo" (feature/vehiclehome, 2026-08-23) —
 * un módulo por feature, mismo criterio que `loanModule`/`documentsModule`.
 * `AttachVoucherViewModel` reusa el `InstallmentRepository` ya registrado en
 * `loanModule` (`get()`), no se vuelve a bindear acá.
 *
 * "Beneficios": `ServiciosRepository`/`ServiciosViewModel` (modelo `Servicio`,
 * entrega anterior de esta misma sesión) quedaron orphaned — reemplazados por
 * `BeneficiosRepository`/`BeneficiosViewModel` (modelo `Beneficio`, spec
 * ampliada 2026-08-24, ver ese archivo/[[vehiclehome_beneficios]]). Ver TODO
 * en `BeneficiosRepositoryImpl`, no hay backend real todavía.
 */
val vehicleHomeModule = module {
    viewModel { PaymentFlowViewModel() }
    viewModel { AttachVoucherViewModel(get()) }
    single<BeneficiosRepository> { BeneficiosRepositoryImpl(get()) }
    viewModel { BeneficiosViewModel(get()) }
}
