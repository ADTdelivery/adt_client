package com.adt.adtclient.feature.papeletas.di

import com.adt.adtclient.data.repository.PapeletasRepositoryImpl
import com.adt.adtclient.domain.repository.PapeletasRepository
import com.adt.adtclient.feature.papeletas.presentation.PapeletasViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val papeletasModule = module {
    single<PapeletasRepository> { PapeletasRepositoryImpl(get()) }
    viewModel { PapeletasViewModel(get(), get()) }
}

