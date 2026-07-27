package com.adt.adtclient.feature.preventivemaintenance.di

import com.adt.adtclient.data.repository.PreventiveMaintenanceRepositoryImpl
import com.adt.adtclient.domain.repository.PreventiveMaintenanceRepository
import com.adt.adtclient.feature.preventivemaintenance.presentation.PreventiveMaintenanceViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val preventiveMaintenanceModule = module {
    single<PreventiveMaintenanceRepository> { PreventiveMaintenanceRepositoryImpl(get()) }
    viewModel { PreventiveMaintenanceViewModel(get(), get()) }
}
