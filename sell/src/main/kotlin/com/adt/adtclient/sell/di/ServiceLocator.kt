package com.adt.adtclient.sell.di

import android.content.Context
import com.adt.adtclient.sell.data.local.TokenManager
import com.adt.adtclient.sell.data.remote.ApiService
import com.adt.adtclient.sell.data.remote.AuthInterceptor
import com.adt.adtclient.sell.data.remote.RemoteDataSourceImpl
import com.adt.adtclient.sell.data.repository.LoginRepositoryImpl
import com.adt.adtclient.sell.data.repository.PartnerRepositoryImpl
import com.adt.adtclient.sell.data.repository.SearchPartnerRepositoryImpl
import com.adt.adtclient.sell.data.repository.UpdatePartnerRepositoryImpl
import com.adt.adtclient.sell.data.repository.ExpedienteRepositoryImpl
import com.adt.adtclient.sell.domain.usecase.LoginUseCase
import com.adt.adtclient.sell.domain.usecase.CreatePartnerUseCase
import com.adt.adtclient.sell.domain.usecase.SearchPartnerByDniUseCase
import com.adt.adtclient.sell.domain.usecase.UpdatePartnerUseCase
import com.adt.adtclient.sell.domain.usecase.CreateExpedienteUseCase
import com.adt.adtclient.sell.domain.usecase.GetExpedientesByAsesoraUseCase
import com.adt.adtclient.sell.domain.usecase.GetExpedienteSummaryByAsesoraUseCase
import com.adt.adtclient.sell.domain.usecase.GetExpedienteSummaryRawUseCase
import com.adt.adtclient.sell.domain.usecase.DownloadExpedientePdfUseCase
import com.adt.adtclient.sell.domain.usecase.UpdateExpedienteUseCase
import com.adt.adtclient.sell.domain.usecase.GetPartnerCardUseCase
import com.adt.adtclient.sell.domain.usecase.UpdateFcmTokenUseCase
import com.adt.adtclient.sell.domain.model.PartnerSearchResult
import com.adt.adtclient.sell.presentation.login.LoginViewModel
import com.adt.adtclient.sell.presentation.partner.CreatePartnerViewModel
import com.adt.adtclient.sell.presentation.selectclient.SelectClientViewModel
import com.adt.adtclient.sell.presentation.updatepartner.UpdatePartnerViewModel
import com.adt.adtclient.sell.presentation.vehicle.SelectVehicleViewModel
import com.adt.adtclient.sell.presentation.loansummary.LoanSummaryViewModel
import com.adt.adtclient.sell.presentation.filerequirements.FileRequirementsViewModel
import com.adt.adtclient.sell.presentation.loantracking.LoanTrackingViewModel
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory

object ServiceLocator {
    private lateinit var tokenManager: TokenManager
    private var onUnauthorizedCallback: (() -> Unit)? = null

    fun init(context: Context, onUnauthorized: () -> Unit) {
        tokenManager = TokenManager(context.applicationContext)
        onUnauthorizedCallback = onUnauthorized
    }

    fun getTokenManager(): TokenManager = tokenManager

    private val moshi = Moshi.Builder()
        .add(KotlinJsonAdapterFactory())
        .build()

    private val authInterceptor by lazy {
        AuthInterceptor(tokenManager) {
            onUnauthorizedCallback?.invoke()
        }
    }

    private val okHttp by lazy {
        OkHttpClient.Builder()
            .addInterceptor(HttpLoggingInterceptor().apply { level = HttpLoggingInterceptor.Level.BODY })
            .addInterceptor(authInterceptor)
            .build()
    }

    private val retrofit by lazy {
        Retrofit.Builder()
            .baseUrl("http://52.15.86.160:8074/")
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .client(okHttp)
            .build()
    }

    private val apiService: ApiService by lazy { retrofit.create(ApiService::class.java) }
    private val remoteDataSource by lazy { RemoteDataSourceImpl(apiService) }
    private val repository by lazy { LoginRepositoryImpl(remoteDataSource) }
    private val loginUseCase by lazy { LoginUseCase(repository) }

    private val partnerRepository by lazy { PartnerRepositoryImpl(apiService) }
    private val createPartnerUseCase by lazy { CreatePartnerUseCase(partnerRepository) }

    private val searchPartnerRepository by lazy { SearchPartnerRepositoryImpl(apiService) }
    private val searchPartnerByDniUseCase by lazy { SearchPartnerByDniUseCase(searchPartnerRepository) }

    private val updatePartnerRepository by lazy { UpdatePartnerRepositoryImpl(apiService) }
    private val updatePartnerUseCase by lazy { UpdatePartnerUseCase(updatePartnerRepository) }

    private val expedienteRepository by lazy { ExpedienteRepositoryImpl(apiService) }
    private val createExpedienteUseCase by lazy { CreateExpedienteUseCase(expedienteRepository) }
    private val getExpedientesByAsesoraUseCase by lazy { GetExpedientesByAsesoraUseCase(apiService) }
    private val getExpedienteSummaryByAsesoraUseCase by lazy { GetExpedienteSummaryByAsesoraUseCase(apiService) }
    private val getExpedienteSummaryRawUseCase by lazy { GetExpedienteSummaryRawUseCase(apiService) }
    private val updateExpedienteUseCase by lazy { UpdateExpedienteUseCase(apiService) }
    private val downloadExpedientePdfUseCase by lazy { DownloadExpedientePdfUseCase(apiService) }
    private val getPartnerCardUseCase by lazy { GetPartnerCardUseCase(apiService) }

    private val getSentinelReportUseCase by lazy { com.adt.adtclient.sell.domain.usecase.GetSentinelReportUseCase(apiService) }
    private val createSentinelReportUseCase by lazy { com.adt.adtclient.sell.domain.usecase.CreateSentinelReportUseCase(apiService) }
    private val updateFcmTokenUseCase by lazy { UpdateFcmTokenUseCase(apiService) }

    fun provideUpdateFcmTokenUseCase(): UpdateFcmTokenUseCase = updateFcmTokenUseCase

    fun provideLoginViewModel(): LoginViewModel = LoginViewModel(loginUseCase, tokenManager)
    fun provideCreatePartnerViewModel(idAsesor: Int): CreatePartnerViewModel =
        CreatePartnerViewModel(createPartnerUseCase, idAsesor)
    fun provideSelectClientViewModel(): SelectClientViewModel = SelectClientViewModel(searchPartnerByDniUseCase)
    fun provideUpdatePartnerViewModel(idAsesor: Int, partner: PartnerSearchResult): UpdatePartnerViewModel =
        UpdatePartnerViewModel(updatePartnerUseCase, idAsesor, partner)
    fun provideSelectVehicleViewModel(partnerId: Int, partnerName: String, asesoraId: Int): SelectVehicleViewModel =
        SelectVehicleViewModel(partnerId, partnerName, asesoraId, createExpedienteUseCase)
    fun provideLoanSummaryViewModel(partnerId: Int, partnerName: String, vehicleId: Int): LoanSummaryViewModel =
        LoanSummaryViewModel(partnerId, partnerName, vehicleId)
    fun provideFileRequirementsViewModel(
        partnerId: Int,
        partnerName: String,
        vehicleId: Int,
        nationality: String?,
        occupation: String?,
        asesoraId: Int
    ): FileRequirementsViewModel =
        FileRequirementsViewModel(partnerId, partnerName, vehicleId, nationality, occupation, asesoraId, createExpedienteUseCase)

    fun provideLoanTrackingViewModel(asesoraId: Int): LoanTrackingViewModel =
        LoanTrackingViewModel(asesoraId, getExpedienteSummaryByAsesoraUseCase)

    fun provideHomeViewModel(asesoraId: Int): com.adt.adtclient.sell.presentation.home.HomeViewModel =
        com.adt.adtclient.sell.presentation.home.HomeViewModel(asesoraId, getExpedienteSummaryByAsesoraUseCase)

    fun provideHomeSentinelViewModel(): com.adt.adtclient.sell.presentation.sentinel.HomeSentinelViewModel =
        com.adt.adtclient.sell.presentation.sentinel.HomeSentinelViewModel(getSentinelReportUseCase)

    fun provideRegisterSentinelReportViewModel(): com.adt.adtclient.sell.presentation.sentinel.RegisterSentinelReportViewModel =
        com.adt.adtclient.sell.presentation.sentinel.RegisterSentinelReportViewModel(createSentinelReportUseCase, tokenManager)

    fun provideExpedienteDetailsViewModel(expedienteId: Int, asesoraId: Int): com.adt.adtclient.sell.presentation.expedientedetails.ExpedienteDetailsViewModel =
        com.adt.adtclient.sell.presentation.expedientedetails.ExpedienteDetailsViewModel(
            expedienteId, asesoraId, getExpedienteSummaryByAsesoraUseCase, updateExpedienteUseCase, downloadExpedientePdfUseCase
        )

    fun provideEditExpedienteViewModel(expedienteId: Int, asesoraId: Int): com.adt.adtclient.sell.presentation.editexpediente.EditExpedienteViewModel =
        com.adt.adtclient.sell.presentation.editexpediente.EditExpedienteViewModel(
            expedienteId, asesoraId, getExpedienteSummaryRawUseCase, updateExpedienteUseCase
        )

    fun provideFinalDeliveryViewModel(expedienteId: Int): com.adt.adtclient.sell.presentation.finaldelivery.FinalDeliveryViewModel =
        com.adt.adtclient.sell.presentation.finaldelivery.FinalDeliveryViewModel(
            expedienteId, updateExpedienteUseCase
        )

    fun provideCustomersViewModel(): com.adt.adtclient.sell.presentation.customers.CustomersViewModel =
        com.adt.adtclient.sell.presentation.customers.CustomersViewModel(searchPartnerByDniUseCase)

    fun provideCustomerProfileViewModel(partnerId: Int): com.adt.adtclient.sell.presentation.customerprofile.CustomerProfileViewModel =
        com.adt.adtclient.sell.presentation.customerprofile.CustomerProfileViewModel(
            partnerId, getPartnerCardUseCase, updatePartnerUseCase, tokenManager
        )

    fun provideIdentityDocumentViewModel(expedienteId: Int, asesoraId: Int): com.adt.adtclient.sell.presentation.identity.IdentityDocumentViewModel =
        com.adt.adtclient.sell.presentation.identity.IdentityDocumentViewModel(
            expedienteId, asesoraId, getExpedienteSummaryRawUseCase, updateExpedienteUseCase
        )

    fun provideDrivingLicenseViewModel(expedienteId: Int, asesoraId: Int): com.adt.adtclient.sell.presentation.drivinglicense.DrivingLicenseViewModel =
        com.adt.adtclient.sell.presentation.drivinglicense.DrivingLicenseViewModel(
            expedienteId, asesoraId, getExpedienteSummaryRawUseCase, updateExpedienteUseCase
        )

    fun provideReciboViewModel(expedienteId: Int, asesoraId: Int): com.adt.adtclient.sell.presentation.recibo.ReciboViewModel =
        com.adt.adtclient.sell.presentation.recibo.ReciboViewModel(
            expedienteId, asesoraId, getExpedienteSummaryRawUseCase, updateExpedienteUseCase
        )

    fun provideExpedienteSentinelViewModel(expedienteId: Int, asesoraId: Int): com.adt.adtclient.sell.presentation.expedientesentinel.ExpedienteSentinelViewModel =
        com.adt.adtclient.sell.presentation.expedientesentinel.ExpedienteSentinelViewModel(
            expedienteId, asesoraId, getExpedienteSummaryRawUseCase, updateExpedienteUseCase
        )

    fun provideIncomeOccupationViewModel(expedienteId: Int, asesoraId: Int): com.adt.adtclient.sell.presentation.incomeoccupation.IncomeOccupationViewModel =
        com.adt.adtclient.sell.presentation.incomeoccupation.IncomeOccupationViewModel(
            expedienteId, asesoraId, getExpedienteSummaryRawUseCase, updateExpedienteUseCase
        )

    fun provideDomicilioViviendaViewModel(expedienteId: Int, asesoraId: Int): com.adt.adtclient.sell.presentation.domiciliovivienda.DomicilioViviendaViewModel =
        com.adt.adtclient.sell.presentation.domiciliovivienda.DomicilioViviendaViewModel(
            expedienteId, asesoraId, getExpedienteSummaryRawUseCase, updateExpedienteUseCase
        )

    fun provideReferenciasViewModel(expedienteId: Int, asesoraId: Int): com.adt.adtclient.sell.presentation.referencias.ReferenciasViewModel =
        com.adt.adtclient.sell.presentation.referencias.ReferenciasViewModel(
            expedienteId, asesoraId, getExpedienteSummaryRawUseCase, updateExpedienteUseCase
        )
}
