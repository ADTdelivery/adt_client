package com.adt.adtclient.feature.catalog.di

import com.adt.adtclient.data.repository.CatalogRepositoryImpl
import com.adt.adtclient.domain.repository.CatalogRepository
import com.adt.adtclient.feature.catalog.presentation.detail.ProductDetailViewModel
import com.adt.adtclient.feature.catalog.presentation.list.ProductListViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val catalogModule = module {
    single<CatalogRepository> { CatalogRepositoryImpl(get()) }
    viewModel { ProductListViewModel(get(), get()) }
    viewModel { params -> ProductDetailViewModel(params.get(), get(), get()) }
}
