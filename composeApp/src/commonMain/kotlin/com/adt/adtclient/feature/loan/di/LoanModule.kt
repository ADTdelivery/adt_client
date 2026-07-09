package com.adt.adtclient.feature.loan.di

import com.adt.adtclient.data.cache.LoanCache
import com.adt.adtclient.data.repository.LoanRepositoryImpl
import com.adt.adtclient.data.repository.InstallmentRepositoryImpl
import com.adt.adtclient.data.repository.CapturaStatusRepositoryImpl
import com.adt.adtclient.domain.repository.LoanRepository
import com.adt.adtclient.domain.repository.InstallmentRepository
import com.adt.adtclient.domain.repository.CapturaStatusRepository
import com.adt.adtclient.feature.loan.presentation.home.LoanViewModel
import com.adt.adtclient.feature.loan.presentation.upload.UploadDocumentViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val loanModule = module {
    single { LoanCache() }

    // Override LoanRepository binding from authModule with cache-enabled impl
    single<LoanRepository> { LoanRepositoryImpl(get(), get(), get()) }

    single<InstallmentRepository> { InstallmentRepositoryImpl(get()) }

    single<CapturaStatusRepository> { CapturaStatusRepositoryImpl(get()) }

    viewModel { LoanViewModel(get(), get(), get()) }
    viewModel { UploadDocumentViewModel(get()) }
}
