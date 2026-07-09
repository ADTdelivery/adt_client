package com.adt.adtclient.feature.auth.di

import com.adt.adtclient.data.repository.AppImageRepositoryImpl
import com.adt.adtclient.data.repository.AppVersionRepositoryImpl
import com.adt.adtclient.domain.repository.AppImageRepository
import com.adt.adtclient.domain.repository.AppVersionRepository
import com.adt.adtclient.domain.repository.AuthRepository
import com.adt.adtclient.domain.repository.LoanRepository
import com.adt.adtclient.feature.auth.presentation.login.LoginViewModel
import com.adt.adtclient.feature.auth.presentation.splash.SplashViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val authModule = module {
    // Repositories
    single<AppVersionRepository> { AppVersionRepositoryImpl(get()) }
    single<AppImageRepository> { AppImageRepositoryImpl(get()) }

    // ViewModels
    viewModel { SplashViewModel(get(), get()) }
    viewModel { LoginViewModel(get(), get(), get(), get(), get(), get()) }
}
