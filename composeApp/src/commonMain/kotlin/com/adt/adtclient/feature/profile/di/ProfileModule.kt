package com.adt.adtclient.feature.profile.di

import com.adt.adtclient.core.ui.GlobalErrorHandler
import com.adt.adtclient.data.repository.AuthRepositoryImpl
import com.adt.adtclient.domain.repository.AuthRepository
import com.adt.adtclient.feature.profile.presentation.ProfileViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val profileModule = module {
    single<AuthRepository> { AuthRepositoryImpl(get()) }
    single { GlobalErrorHandler(get()) }
    viewModel { ProfileViewModel(get(), get()) }
}
