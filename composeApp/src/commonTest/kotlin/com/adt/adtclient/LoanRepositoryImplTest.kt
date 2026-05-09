package com.adt.adtclient

import com.adt.adtclient.core.network.ApiErrorCodes
import com.adt.adtclient.core.network.ApiException
import com.adt.adtclient.core.storage.SessionManager
import com.adt.adtclient.data.cache.LoanCache
import com.adt.adtclient.data.remote.ApiService
import com.adt.adtclient.data.repository.LoanRepositoryImpl
import com.adt.adtclient.domain.model.InstallmentStatus
import com.adt.adtclient.domain.model.LateFeeStatus
import com.russhwolf.settings.MapSettings
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class LoanRepositoryImplTest {

    private fun createMockApiService(responseJson: String): ApiService {
        val mockEngine = MockEngine {
            respond(
                content = responseJson,
                status = HttpStatusCode.OK,
                headers = headersOf(HttpHeaders.ContentType, "application/json")
            )
        }
        val client = HttpClient(mockEngine) {
            install(ContentNegotiation) {
                json(Json { ignoreUnknownKeys = true; coerceInputValues = true; isLenient = true })
            }
        }
        return ApiService(client)
    }

    private fun createSessionManager(token: String? = "jwt-token"): SessionManager {
        val sm = SessionManager(MapSettings())
        token?.let { sm.saveToken(it) }
        return sm
    }

    private val successJson = """
    {
        "success": true,
        "statusCode": 200,
        "data": {
            "customer": { "id": "C1", "fullName": "Juan", "phone": null, "address": "Av1", "nationality": "PE", "maritalStatus": "SINGLE" },
            "loan": {
                "id": "L001",
                "referenceNo": "CC00001",
                "state": "en_curso",
                "totalDebt": 15000.0,
                "paidAmount": 6000.0,
                "pendingAmount": 9000.0,
                "paidPercentage": 40.0,
                "currency": "PEN",
                "plate": "ABC-123",
                "paymentType": "semanal",
                "cuotaTotal": 104,
                "cuotasPagadas": 2,
                "cuotasRetrasadas": 5,
                "montoCuotasRetrasadas": 1375.0,
                "montoCuotaPendiente": 275.0,
                "totalPendienteCobrar": 1650.0,
                "installments": [
                    { "number": 1, "name": "Cuota 1", "dueDate": "2025-01-15", "amount": 1000.0, "status": "PAID", "paidAt": "2025-01-14", "lateFee": 0.0, "lateFeeStatus": "NONE", "totalConMora": 1000.0 },
                    { "number": 2, "name": "Cuota 2", "dueDate": "2025-02-15", "amount": 1000.0, "status": "OVERDUE", "paidAt": null, "lateFee": 50.0, "lateFeeStatus": "PENDING", "totalConMora": 1050.0 },
                    { "number": 3, "name": "Cuota 3", "dueDate": "2025-03-15", "amount": 1000.0, "status": "PENDING", "paidAt": null, "lateFee": 0.0, "lateFeeStatus": "NONE", "totalConMora": 1000.0 }
                ]
            },
            "paymentAccounts": [],
            "contacts": []
        }
    }
    """.trimIndent()

    @Test
    fun successful_response_maps_correctly_to_Loan_domain_model() = runTest {
        val repo = LoanRepositoryImpl(createMockApiService(successJson), LoanCache(), createSessionManager())
        val result = repo.getLoanByPlate("ABC-123")

        assertTrue(result.isSuccess)
        val loan = result.getOrThrow()
        assertEquals("L001", loan.id)
        assertEquals("Juan", loan.customer.fullName)
        assertEquals("", loan.customer.phone)
        assertEquals(15000.0, loan.totalDebt)
        assertEquals("ABC-123", loan.plate)
        assertEquals("semanal", loan.paymentType)
        assertEquals(104, loan.cuotaTotal)
        assertEquals(3, loan.installments.size)
        assertEquals(1050.0, loan.installments[1].totalConMora)
    }

    @Test
    fun installment_status_OVERDUE_maps_to_InstallmentStatus_OVERDUE() = runTest {
        val repo = LoanRepositoryImpl(createMockApiService(successJson), LoanCache(), createSessionManager())
        val loan = repo.getLoanByPlate("ABC-123").getOrThrow()

        assertEquals(InstallmentStatus.OVERDUE, loan.installments[1].status)
    }

    @Test
    fun lateFeeStatus_PENDING_maps_to_LateFeeStatus_PENDING() = runTest {
        val repo = LoanRepositoryImpl(createMockApiService(successJson), LoanCache(), createSessionManager())
        val loan = repo.getLoanByPlate("ABC-123").getOrThrow()

        assertEquals(LateFeeStatus.PENDING, loan.installments[1].lateFeeStatus)
    }

    @Test
    fun error_404_throws_ApiException_PLATE_NOT_FOUND() = runTest {
        val json = """
        { "success": false, "statusCode": 404, "error": { "code": "PLATE_NOT_FOUND", "message": "Not found" } }
        """.trimIndent()
        val repo = LoanRepositoryImpl(createMockApiService(json), LoanCache(), createSessionManager())
        val result = repo.getLoanByPlate("ZZZ-999")

        assertTrue(result.isFailure)
        val error = result.exceptionOrNull()
        assertIs<ApiException>(error)
        assertEquals("PLATE_NOT_FOUND", error.code)
    }

    @Test
    fun error_401_throws_ApiException_TOKEN_EXPIRED() = runTest {
        val json = """
        { "success": false, "statusCode": 401, "error": { "code": "TOKEN_EXPIRED", "message": "Token expired" } }
        """.trimIndent()
        val repo = LoanRepositoryImpl(createMockApiService(json), LoanCache(), createSessionManager())
        val result = repo.getLoanByPlate("ABC-123")

        assertTrue(result.isFailure)
        val error = result.exceptionOrNull()
        assertIs<ApiException>(error)
        assertEquals("TOKEN_EXPIRED", error.code)
    }

    @Test
    fun successful_response_saved_to_cache() = runTest {
        val cache = LoanCache()
        val repo = LoanRepositoryImpl(createMockApiService(successJson), cache, createSessionManager())
        repo.getLoanByPlate("ABC-123")

        val cached = cache.get("ABC-123")
        assertNotNull(cached)
        assertEquals("L001", cached.id)
    }

    @Test
    fun no_token_throws_ApiException_TOKEN_MISSING() = runTest {
        val sm = createSessionManager(token = null)
        val repo = LoanRepositoryImpl(createMockApiService(successJson), LoanCache(), sm)
        val result = repo.getLoanByPlate("ABC-123")

        assertTrue(result.isFailure)
        val error = result.exceptionOrNull()
        assertIs<ApiException>(error)
        assertEquals(ApiErrorCodes.TOKEN_MISSING, error.code)
    }
}
