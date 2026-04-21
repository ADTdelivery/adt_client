package com.adt.adtclient.feature.promotions.di

import com.adt.adtclient.data.repository.PromotionRepositoryImpl
import com.adt.adtclient.domain.repository.PromotionRepository
import com.adt.adtclient.feature.promotions.presentation.PromotionsViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val promotionsModule = module {
    single<PromotionRepository> { PromotionRepositoryImpl(get()) }
    viewModel { PromotionsViewModel(get(), get()) }
}
