package com.adt.adtclient.feature.documents.di

import com.adt.adtclient.data.repository.DocumentRepositoryImpl
import com.adt.adtclient.domain.repository.DocumentRepository
import com.adt.adtclient.feature.documents.presentation.DocumentsViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val documentsModule = module {
    single<DocumentRepository> { DocumentRepositoryImpl(get()) }
    viewModel { DocumentsViewModel(get(), get()) }
}
