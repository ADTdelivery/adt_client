package com.adt.adtclient

import com.adt.adtclient.core.network.ApiErrorCodes
import com.adt.adtclient.core.network.ApiException
import com.adt.adtclient.core.storage.SessionManager
import com.adt.adtclient.domain.model.*
import com.adt.adtclient.domain.repository.AuthRepository
import com.adt.adtclient.domain.repository.LoanRepository
import com.adt.adtclient.feature.auth.presentation.login.LoginViewModel
import com.russhwolf.settings.MapSettings
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class LoginViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    @BeforeTest
    fun setup() {
        Dispatchers.setMain(testDispatcher)
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun makeLoginResult(token: String = "jwt-abc") = LoginResult(
        token = token,
        vehicleId = 1,
        licensePlate = "ABC-123",
        partnerId = 8,
        partnerName = "Juan Pérez",
        expiresAt = "2026-07-13T16:03:47Z"
    )

    private fun makeLoan() = Loan(
        id = "L001",
        referenceNo = "CC00001",
        state = "en_curso",
        customer = Customer(
            id = "C001",
            fullName = "Juan Pérez",
            phone = "987654321",
            address = "Av. Lima 123",
            nationality = "Peruana",
            maritalStatus = MaritalStatus.SINGLE
        ),
        totalDebt = 5000.0,
        paidAmount = 2000.0,
        pendingAmount = 3000.0,
        paidPercentage = 40.0,
        currency = "PEN",
        installments = emptyList(),
        paymentAccounts = emptyList(),
        contacts = emptyList()
    )

    private fun createFakeAuthRepo(loginResult: Result<LoginResult>): AuthRepository {
        return object : AuthRepository {
            override suspend fun login(plate: String): Result<LoginResult> = loginResult
            override suspend fun logout(plate: String, deviceId: String): Result<Unit> = Result.success(Unit)
            override suspend fun registerFcm(
                fcmToken: String,
                platform: String,
                deviceId: String,
                deviceName: String,
                deviceOs: String,
                appVersion: String
            ): Result<Unit> = Result.success(Unit)
        }
    }

    private fun createFakeLoanRepo(result: Result<Loan> = Result.success(makeLoan())): LoanRepository {
        return object : LoanRepository {
            override suspend fun getLoanByPlate(plate: String): Result<Loan> = result
            override suspend fun getCachedLoan(plate: String): Loan? = null
        }
    }

    private fun createSessionManager(): SessionManager = SessionManager(MapSettings())

    private fun createFakePlatformActions() = object : com.adt.adtclient.core.platform.PlatformActions {
        override fun copyToClipboard(text: String, label: String) {}
        override fun openDialer(phone: String) {}
        override fun openWhatsApp(phone: String, message: String?, onNotInstalled: () -> Unit) {}
        override fun pickImage(onResult: (String?) -> Unit) {}
        override fun takePhoto(onResult: (String?) -> Unit) {}
        override fun downloadFile(url: String, fileName: String?) {}
        override fun showToast(message: String) {}
        override fun readFileAsBase64(pathOrUri: String, onResult: (String?) -> Unit) {}
        override fun getFcmToken(onResult: (String?) -> Unit) { onResult("fake-fcm-token") }
    }

    private fun createFakeDeviceInfoProvider() = object : com.adt.adtclient.core.network.DeviceInfoProvider {
        override fun getHeaders(sessionManager: SessionManager): Map<String, String> = mapOf(
            "X-Platform" to "test",
            "X-Device-Model" to "Test Device",
            "X-Device-OS" to "Test OS",
            "X-App-Version" to "1.0.0"
        )
    }

    @Test
    fun button_disabled_with_5_or_fewer_chars() = runTest {
        val vm = LoginViewModel(
            createFakeAuthRepo(Result.success(makeLoginResult())),
            createFakeLoanRepo(),
            createSessionManager(),
            createFakePlatformActions(),
            createFakeDeviceInfoProvider()
        )

        vm.onPlateChanged("ABC12")
        assertFalse(vm.uiState.value.isButtonEnabled)
    }

    @Test
    fun button_enabled_with_exactly_6_chars() = runTest {
        val vm = LoginViewModel(
            createFakeAuthRepo(Result.success(makeLoginResult())),
            createFakeLoanRepo(),
            createSessionManager(),
            createFakePlatformActions(),
            createFakeDeviceInfoProvider()
        )

        vm.onPlateChanged("ABC123")
        assertTrue(vm.uiState.value.isButtonEnabled)
    }

    @Test
    fun onLoginClicked_ignores_second_call_while_loading() = runTest {
        var callCount = 0
        val authRepo = object : AuthRepository {
            override suspend fun login(plate: String): Result<LoginResult> {
                callCount++
                kotlinx.coroutines.delay(2000L)
                return Result.success(makeLoginResult())
            }
            override suspend fun logout(plate: String, deviceId: String): Result<Unit> = Result.success(Unit)
            override suspend fun registerFcm(
                fcmToken: String,
                platform: String,
                deviceId: String,
                deviceName: String,
                deviceOs: String,
                appVersion: String
            ): Result<Unit> = Result.success(Unit)
        }
        val vm = LoginViewModel(authRepo, createFakeLoanRepo(), createSessionManager(), createFakePlatformActions(), createFakeDeviceInfoProvider())

        vm.onPlateChanged("ABC123")
        vm.onLoginClicked()
        testDispatcher.scheduler.advanceTimeBy(100)
        // Now loading — second click should be ignored
        vm.onLoginClicked()
        advanceUntilIdle()

        assertEquals(1, callCount, "AuthRepository.login should only be called once")
    }

    @Test
    fun PLATE_NOT_FOUND_sets_fieldError_not_globalError() = runTest {
        val authRepo = createFakeAuthRepo(
            Result.failure(ApiException(ApiErrorCodes.PLATE_NOT_FOUND, "Not found"))
        )
        val vm = LoginViewModel(authRepo, createFakeLoanRepo(), createSessionManager(), createFakePlatformActions(), createFakeDeviceInfoProvider())

        var globalErrorEmitted = false
        val job = launch {
            vm.globalError.collect { globalErrorEmitted = true }
        }

        vm.onPlateChanged("ABC123")
        vm.onLoginClicked()
        advanceUntilIdle()

        assertNotNull(vm.uiState.value.fieldError)
        assertTrue(vm.uiState.value.fieldError!!.contains("Placa no registrada"))
        assertFalse(globalErrorEmitted, "Global error should NOT be emitted for PLATE_NOT_FOUND")

        job.cancel()
    }

    @Test
    fun PLATE_INVALID_FORMAT_sets_fieldError() = runTest {
        val authRepo = createFakeAuthRepo(
            Result.failure(ApiException(ApiErrorCodes.PLATE_INVALID_FORMAT, "Invalid"))
        )
        val vm = LoginViewModel(authRepo, createFakeLoanRepo(), createSessionManager(), createFakePlatformActions(), createFakeDeviceInfoProvider())

        vm.onPlateChanged("ABC123")
        vm.onLoginClicked()
        advanceUntilIdle()

        assertNotNull(vm.uiState.value.fieldError)
        assertTrue(vm.uiState.value.fieldError!!.contains("Formato"))
    }

    @Test
    fun INTERNAL_ERROR_emits_globalError() = runTest {
        val authRepo = createFakeAuthRepo(
            Result.failure(ApiException(ApiErrorCodes.INTERNAL_ERROR, "Server error"))
        )
        val vm = LoginViewModel(authRepo, createFakeLoanRepo(), createSessionManager(), createFakePlatformActions(), createFakeDeviceInfoProvider())

        var capturedError: String? = null
        val job = launch {
            vm.globalError.collect { capturedError = it }
        }

        vm.onPlateChanged("ABC123")
        vm.onLoginClicked()
        advanceUntilIdle()

        assertNull(vm.uiState.value.fieldError, "Field error should be null for INTERNAL_ERROR")
        assertEquals("Server error", capturedError)

        job.cancel()
    }

    @Test
    fun successful_login_saves_token_and_sets_navigateToHome() = runTest {
        val sm = createSessionManager()
        val authRepo = createFakeAuthRepo(Result.success(makeLoginResult(token = "my-jwt-token")))
        val loanRepo = createFakeLoanRepo()
        val vm = LoginViewModel(authRepo, loanRepo, sm, createFakePlatformActions(), createFakeDeviceInfoProvider())

        vm.onPlateChanged("ABC123")
        vm.onLoginClicked()
        advanceUntilIdle()

        assertTrue(vm.uiState.value.navigateToHome)
        assertEquals("my-jwt-token", sm.getToken())
    }

    @Test
    fun plate_formatted_uppercase_before_API_call() = runTest {
        var capturedPlate: String? = null
        val authRepo = object : AuthRepository {
            override suspend fun login(plate: String): Result<LoginResult> {
                capturedPlate = plate
                return Result.success(makeLoginResult())
            }
            override suspend fun logout(plate: String, deviceId: String): Result<Unit> = Result.success(Unit)
            override suspend fun registerFcm(
                fcmToken: String,
                platform: String,
                deviceId: String,
                deviceName: String,
                deviceOs: String,
                appVersion: String
            ): Result<Unit> = Result.success(Unit)
        }
        val vm = LoginViewModel(authRepo, createFakeLoanRepo(), createSessionManager(), createFakePlatformActions(), createFakeDeviceInfoProvider())

        vm.onPlateChanged("abc123")
        vm.onLoginClicked()
        advanceUntilIdle()

        assertEquals("ABC123", capturedPlate)
    }

    @Test
    fun login_success_but_loan_fails_still_navigates_to_home() = runTest {
        val sm = createSessionManager()
        val authRepo = createFakeAuthRepo(Result.success(makeLoginResult(token = "token-123")))
        val loanRepo = createFakeLoanRepo(Result.failure(RuntimeException("Loan service down")))
        val vm = LoginViewModel(authRepo, loanRepo, sm, createFakePlatformActions(), createFakeDeviceInfoProvider())

        vm.onPlateChanged("ABC123")
        vm.onLoginClicked()
        advanceUntilIdle()

        assertTrue(vm.uiState.value.navigateToHome)
        assertEquals("token-123", sm.getToken())
    }
}
