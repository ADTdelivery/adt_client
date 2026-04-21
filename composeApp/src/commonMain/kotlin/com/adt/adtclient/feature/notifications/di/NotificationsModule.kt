package com.adt.adtclient.feature.notifications.di

import com.adt.adtclient.data.repository.NotificationRepositoryImpl
import com.adt.adtclient.domain.repository.NotificationRepository
import com.adt.adtclient.feature.notifications.presentation.NotificationsViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val notificationsModule = module {
    single<NotificationRepository> { NotificationRepositoryImpl(get()) }
    viewModel { NotificationsViewModel(get(), get()) }
}
