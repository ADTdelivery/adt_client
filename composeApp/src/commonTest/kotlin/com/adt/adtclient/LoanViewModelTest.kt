package com.adt.adtclient

import com.adt.adtclient.core.network.ApiErrorCodes
import com.adt.adtclient.core.network.ApiException
import com.adt.adtclient.core.storage.SessionManager
import com.adt.adtclient.core.ui.UiState
import com.adt.adtclient.data.cache.LoanCache
import com.adt.adtclient.domain.model.*
import com.adt.adtclient.domain.repository.CapturaStatusRepository
import com.adt.adtclient.domain.repository.LoanRepository
import com.adt.adtclient.feature.loan.presentation.home.LoanViewModel
import com.russhwolf.settings.MapSettings
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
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
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class LoanViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    @BeforeTest
    fun setup() {
        Dispatchers.setMain(testDispatcher)
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun makeLoan() = Loan(
        id = "L001",
        referenceNo = "CC00001",
        state = "en_curso",
        customer = Customer("C1", "Juan Pérez", "999", "Av 1", "PE", MaritalStatus.SINGLE),
        totalDebt = 15000.0,
        paidAmount = 6000.0,
        pendingAmount = 9000.0,
        paidPercentage = 40.0,
        currency = "PEN",
        installments = listOf(
            Installment(1, "Cuota 1", "2025-01-15", 1000.0, InstallmentStatus.PAID, "2025-01-14", 0.0, LateFeeStatus.NONE),
            Installment(2, "Cuota 2", "2025-02-15", 1000.0, InstallmentStatus.OVERDUE, null, 50.0, LateFeeStatus.PENDING),
            Installment(3, "Cuota 3", "2025-03-15", 1000.0, InstallmentStatus.PENDING, null, 0.0, LateFeeStatus.NONE)
        ),
        paymentAccounts = emptyList(),
        contacts = emptyList()
    )

    private fun createSessionManager(plate: String = "ABC-123", token: String = "jwt"): SessionManager {
        val sm = SessionManager(MapSettings())
        sm.savePlate(plate)
        sm.saveToken(token)
        return sm
    }

    private fun createFakeRepo(
        networkResult: Result<Loan>,
        cachedLoan: Loan? = null
    ): LoanRepository = object : LoanRepository {
        override suspend fun getLoanByPlate(plate: String): Result<Loan> = networkResult
        override suspend fun getCachedLoan(plate: String): Loan? = cachedLoan
    }

    private fun createFakeCapturaStatusRepo(): CapturaStatusRepository = object : CapturaStatusRepository {
        override suspend fun getCapturaStatus(plate: String): Result<CapturaStatus> =
            Result.failure(ApiException(ApiErrorCodes.SERVICE_UNAVAILABLE, "not available in tests"))
    }

    @Test
    fun init_loads_loan_and_emits_Success_state() = runTest {
        val loan = makeLoan()
        val vm = LoanViewModel(
            createFakeRepo(Result.success(loan)),
            createSessionManager(),
            createFakeCapturaStatusRepo()
        )
        advanceUntilIdle()

        assertIs<UiState.Success<Loan>>(vm.uiState.value)
        assertEquals("Juan Pérez", (vm.uiState.value as UiState.Success<Loan>).data.customer.fullName)
    }

    @Test
    fun cache_shown_immediately_while_network_loads() = runTest {
        val cached = makeLoan().copy(referenceNo = "CACHED")
        val fresh = makeLoan().copy(referenceNo = "FRESH")
        val repo = object : LoanRepository {
            override suspend fun getLoanByPlate(plate: String): Result<Loan> {
                kotlinx.coroutines.delay(2000)
                return Result.success(fresh)
            }
            override suspend fun getCachedLoan(plate: String): Loan? = cached
        }
        val vm = LoanViewModel(repo, createSessionManager(), createFakeCapturaStatusRepo())

        // Advance past cache but not network
        testDispatcher.scheduler.advanceTimeBy(100)
        testDispatcher.scheduler.runCurrent()

        // Should show cached data
        assertIs<UiState.Success<Loan>>(vm.uiState.value)
        assertEquals("CACHED", (vm.uiState.value as UiState.Success<Loan>).data.referenceNo)

        // Advance until network completes
        advanceUntilIdle()
        assertEquals("FRESH", (vm.uiState.value as UiState.Success<Loan>).data.referenceNo)
    }

    @Test
    fun TOKEN_EXPIRED_emits_navigateToLogin() = runTest {
        val repo = createFakeRepo(
            Result.failure(ApiException(ApiErrorCodes.TOKEN_EXPIRED, "Token expired"))
        )
        val vm = LoanViewModel(repo, createSessionManager(), createFakeCapturaStatusRepo())

        var navigated = false
        val job = launch(kotlinx.coroutines.test.UnconfinedTestDispatcher(testScheduler)) {
            vm.navigateToLogin.collect { navigated = true }
        }
        advanceUntilIdle()

        assertTrue(navigated, "Should navigate to login on TOKEN_EXPIRED")
        job.cancel()
    }

    @Test
    fun TOKEN_EXPIRED_clears_stored_token() = runTest {
        val sm = createSessionManager()
        val repo = createFakeRepo(
            Result.failure(ApiException(ApiErrorCodes.TOKEN_EXPIRED, "Token expired"))
        )
        val vm = LoanViewModel(repo, sm, createFakeCapturaStatusRepo())

        // Consume navigation event
        val job = launch(kotlinx.coroutines.test.UnconfinedTestDispatcher(testScheduler)) { vm.navigateToLogin.collect { } }
        advanceUntilIdle()

        assertNull(sm.getToken(), "Token should be cleared after TOKEN_EXPIRED")
        job.cancel()
    }

    @Test
    fun network_error_with_cache_keeps_Success_state() = runTest {
        val cached = makeLoan()
        val repo = createFakeRepo(
            Result.failure(ApiException(ApiErrorCodes.INTERNAL_ERROR, "Server down")),
            cachedLoan = cached
        )
        val vm = LoanViewModel(repo, createSessionManager(), createFakeCapturaStatusRepo())
        advanceUntilIdle()

        // Should keep cached success, not show error
        assertIs<UiState.Success<Loan>>(vm.uiState.value)
    }

    @Test
    fun network_error_without_cache_emits_Error_state() = runTest {
        val repo = createFakeRepo(
            Result.failure(ApiException(ApiErrorCodes.INTERNAL_ERROR, "Server down")),
            cachedLoan = null
        )
        val vm = LoanViewModel(repo, createSessionManager(), createFakeCapturaStatusRepo())
        advanceUntilIdle()

        assertIs<UiState.Error>(vm.uiState.value)
        assertEquals("INTERNAL_ERROR", (vm.uiState.value as UiState.Error).code)
    }

    @Test
    fun loadLoan_refreshes_even_when_cache_exists() = runTest {
        var apiCallCount = 0
        val loan = makeLoan()
        val repo = object : LoanRepository {
            override suspend fun getLoanByPlate(plate: String): Result<Loan> {
                apiCallCount++
                return Result.success(loan)
            }
            override suspend fun getCachedLoan(plate: String): Loan? = loan
        }
        val vm = LoanViewModel(repo, createSessionManager(), createFakeCapturaStatusRepo())
        advanceUntilIdle()

        assertEquals(1, apiCallCount, "API should be called even when cache exists")
    }
}
