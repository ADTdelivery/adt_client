package com.adt.adtclient.feature.maintenance.di

import com.adt.adtclient.data.repository.MaintenanceRepositoryImpl
import com.adt.adtclient.domain.repository.MaintenanceRepository
import com.adt.adtclient.feature.maintenance.presentation.MaintenanceViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val maintenanceModule = module {
    single<MaintenanceRepository> { MaintenanceRepositoryImpl(get()) }
    viewModel { MaintenanceViewModel(get(), get()) }
}
