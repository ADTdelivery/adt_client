package com.adt.adtclient

import com.adt.adtclient.core.storage.SessionManager
import com.adt.adtclient.domain.model.LoginResult
import com.adt.adtclient.domain.repository.AuthRepository
import com.adt.adtclient.feature.profile.presentation.ProfileViewModel
import com.adt.adtclient.feature.profile.presentation.ProfileViewModel.LogoutState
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
class ProfileViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    @BeforeTest
    fun setup() { Dispatchers.setMain(testDispatcher) }

    @AfterTest
    fun tearDown() { Dispatchers.resetMain() }

    private fun session(plate: String = "ABC-123", token: String = "jwt"): SessionManager {
        val sm = SessionManager(MapSettings())
        sm.savePlate(plate); sm.saveToken(token)
        sm.saveCustomerInfo("Juan Ríos", "+51987654321", "Av. Lima", "PE", "SINGLE")
        return sm
    }

    private fun fakeRepo(result: Result<Unit> = Result.success(Unit)): AuthRepository {
        return object : AuthRepository {
            var capturedPlate: String? = null
            var capturedDeviceId: String? = null
            override suspend fun login(plate: String): Result<LoginResult> = Result.failure(NotImplementedError())
            override suspend fun logout(plate: String, deviceId: String): Result<Unit> {
                capturedPlate = plate; capturedDeviceId = deviceId
                return result
            }
        }
    }

    @Test
    fun onLogoutConfirmed_clears_token_BEFORE_calling_API() = runTest {
        var tokenAtApiCallTime: String? = "NOT_CHECKED"
        val sm = session()
        val repo = object : AuthRepository {
            override suspend fun login(plate: String): Result<LoginResult> = Result.failure(NotImplementedError())
            override suspend fun logout(plate: String, deviceId: String): Result<Unit> {
                tokenAtApiCallTime = sm.getToken()
                return Result.success(Unit)
            }
        }
        val vm = ProfileViewModel(repo, sm)
        vm.onLogoutConfirmed()
        advanceUntilIdle()
        assertNull(tokenAtApiCallTime, "Token must be cleared BEFORE API call")
    }

    @Test
    fun logout_navigates_to_Done_even_on_500_error() = runTest {
        val repo = fakeRepo(Result.failure(Exception("500 Internal Server Error")))
        val vm = ProfileViewModel(repo, session())
        vm.onLogoutConfirmed()
        advanceUntilIdle()
        assertIs<LogoutState.Done>(vm.logoutState.value)
    }

    @Test
    fun logout_navigates_to_Done_on_SESSION_ALREADY_CLOSED() = runTest {
        val repo = fakeRepo(Result.success(Unit)) // 409 is suppressed in repo
        val vm = ProfileViewModel(repo, session())
        vm.onLogoutConfirmed()
        advanceUntilIdle()
        assertIs<LogoutState.Done>(vm.logoutState.value)
    }

    @Test
    fun logout_navigates_to_Done_without_network() = runTest {
        val repo = fakeRepo(Result.failure(Exception("No network")))
        val vm = ProfileViewModel(repo, session())
        vm.onLogoutConfirmed()
        advanceUntilIdle()
        assertIs<LogoutState.Done>(vm.logoutState.value)
    }

    @Test
    fun onLogoutCancelled_returns_to_Idle() = runTest {
        val vm = ProfileViewModel(fakeRepo(), session())
        vm.onLogoutClicked()
        assertIs<LogoutState.ShowConfirmDialog>(vm.logoutState.value)
        vm.onLogoutCancelled()
        assertIs<LogoutState.Idle>(vm.logoutState.value)
    }

    @Test
    fun getInitials_JuanRios_returns_JR() {
        assertEquals("JR", ProfileViewModel.getInitials("Juan Ríos"))
    }

    @Test
    fun getInitials_single_name_returns_first_two_letters() {
        assertEquals("AN", ProfileViewModel.getInitials("Ana"))
    }

    @Test
    fun getInitials_empty_string_returns_questionmarks() {
        assertEquals("??", ProfileViewModel.getInitials(""))
    }

    @Test
    fun deviceId_sent_in_logout_request_body() = runTest {
        val sm = session()
        val deviceId = sm.getDeviceId()
        var capturedDeviceId: String? = null
        val repo = object : AuthRepository {
            override suspend fun login(plate: String): Result<LoginResult> = Result.failure(NotImplementedError())
            override suspend fun logout(plate: String, deviceId: String): Result<Unit> {
                capturedDeviceId = deviceId
                return Result.success(Unit)
            }
        }
        val vm = ProfileViewModel(repo, sm)
        vm.onLogoutConfirmed()
        advanceUntilIdle()
        assertEquals(deviceId, capturedDeviceId)
    }
}
