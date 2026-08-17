package com.adt.adtclient.feature.contentitems.di

import com.adt.adtclient.data.repository.ContentItemsRepositoryImpl
import com.adt.adtclient.domain.repository.ContentItemsRepository
import com.adt.adtclient.feature.contentitems.presentation.ContentItemsViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

/**
 * Items de contenido configurable (HU-014, ver context/API-content-items.md)
 * — `ContentItemsViewModel` recibe la sección como parámetro en vez de tener
 * un ViewModel por pantalla, ya que la API es de propósito general (varias
 * pantallas pueden pedir carruseles con secciones distintas). Uso en la
 * pantalla: `koinViewModel<ContentItemsViewModel>(parameters = { parametersOf("mi_vehiculo") })`.
 */
val contentItemsModule = module {
    single<ContentItemsRepository> { ContentItemsRepositoryImpl(get()) }
    viewModel { params -> ContentItemsViewModel(params.get(), get()) }
}
