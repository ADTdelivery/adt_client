package com.adt.adtclient

import com.adt.adtclient.core.storage.SessionManager
import com.adt.adtclient.domain.model.AppVersion
import com.adt.adtclient.domain.repository.AppVersionRepository
import com.adt.adtclient.feature.auth.presentation.splash.SplashViewModel
import com.adt.adtclient.feature.auth.presentation.splash.SplashViewModel.SplashDestination
import com.russhwolf.settings.MapSettings
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNull

@OptIn(ExperimentalCoroutinesApi::class)
class SplashViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    @BeforeTest
    fun setup() {
        Dispatchers.setMain(testDispatcher)
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun makeVersion(
        maintenanceMode: Boolean = false,
        maintenanceMessage: String? = null,
        updateRequired: Boolean = false,
        updateAvailable: Boolean = false,
        updateMessage: String? = null,
        androidStoreUrl: String? = null
    ) = AppVersion(
        latestVersion = "2.3.1",
        minimumVersion = "2.0.0",
        updateRequired = updateRequired,
        updateAvailable = updateAvailable,
        updateMessage = updateMessage,
        androidStoreUrl = androidStoreUrl,
        iosStoreUrl = null,
        maintenanceMode = maintenanceMode,
        maintenanceMessage = maintenanceMessage
    )

    private fun createFakeRepo(result: Result<AppVersion>): AppVersionRepository {
        return object : AppVersionRepository {
            override suspend fun checkVersion(): Result<AppVersion> = result
        }
    }

    private fun createSessionManager(withToken: Boolean = false): SessionManager {
        val sm = SessionManager(MapSettings())
        if (withToken) sm.saveToken("existing-token")
        return sm
    }

    @Test
    fun maintenanceMode_true_sets_Maintenance_destination() = runTest {
        val repo = createFakeRepo(Result.success(makeVersion(maintenanceMode = true, maintenanceMessage = "En mantenimiento")))
        val vm = SplashViewModel(repo, createSessionManager())

        advanceUntilIdle()

        assertIs<SplashDestination.Maintenance>(vm.destination.value)
        assertEquals("En mantenimiento", (vm.destination.value as SplashDestination.Maintenance).message)
    }

    @Test
    fun updateRequired_true_sets_ForceUpdate_with_store_url() = runTest {
        val repo = createFakeRepo(Result.success(makeVersion(updateRequired = true, androidStoreUrl = "https://play.google.com")))
        val vm = SplashViewModel(repo, createSessionManager())

        advanceUntilIdle()

        assertIs<SplashDestination.ForceUpdate>(vm.destination.value)
        assertEquals("https://play.google.com", (vm.destination.value as SplashDestination.ForceUpdate).storeUrl)
    }

    @Test
    fun updateAvailable_true_sets_SoftUpdate() = runTest {
        val repo = createFakeRepo(Result.success(makeVersion(updateAvailable = true, updateMessage = "Nueva versión")))
        val vm = SplashViewModel(repo, createSessionManager(withToken = true))

        advanceUntilIdle()

        assertIs<SplashDestination.SoftUpdate>(vm.destination.value)
        assertEquals("Nueva versión", (vm.destination.value as SplashDestination.SoftUpdate).message)
    }

    @Test
    fun no_changes_and_valid_token_sets_Home_destination() = runTest {
        val repo = createFakeRepo(Result.success(makeVersion()))
        val vm = SplashViewModel(repo, createSessionManager(withToken = true))

        advanceUntilIdle()

        assertIs<SplashDestination.Home>(vm.destination.value)
    }

    @Test
    fun no_changes_and_no_token_sets_Login_destination() = runTest {
        val repo = createFakeRepo(Result.success(makeVersion()))
        val vm = SplashViewModel(repo, createSessionManager(withToken = false))

        advanceUntilIdle()

        assertIs<SplashDestination.Login>(vm.destination.value)
    }

    @Test
    fun network_error_sets_NetworkError_destination() = runTest {
        val repo = createFakeRepo(Result.failure(RuntimeException("No internet")))
        val vm = SplashViewModel(repo, createSessionManager())

        advanceUntilIdle()

        assertIs<SplashDestination.NetworkError>(vm.destination.value)
    }

    @Test
    fun destination_is_null_initially_before_completion() = runTest {
        // Use a repo that won't complete instantly
        val repo = object : AppVersionRepository {
            override suspend fun checkVersion(): Result<AppVersion> {
                kotlinx.coroutines.delay(5000L)
                return Result.success(makeVersion())
            }
        }
        val vm = SplashViewModel(repo, createSessionManager())

        // Don't advance — destination should still be null
        assertNull(vm.destination.value)
    }
}
