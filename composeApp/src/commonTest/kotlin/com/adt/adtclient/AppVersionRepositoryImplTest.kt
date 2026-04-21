package com.adt.adtclient

import com.adt.adtclient.core.network.ApiErrorCodes
import com.adt.adtclient.core.network.ApiException
import com.adt.adtclient.core.network.ApiResponse
import com.adt.adtclient.core.network.ApiError
import com.adt.adtclient.data.dto.AppVersionDto
import com.adt.adtclient.data.dto.StoreUrlDto
import com.adt.adtclient.data.remote.ApiService
import com.adt.adtclient.data.repository.AppVersionRepositoryImpl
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
import kotlin.test.assertTrue

class AppVersionRepositoryImplTest {

    private fun createMockApiService(responseJson: String, status: HttpStatusCode = HttpStatusCode.OK): ApiService {
        val mockEngine = MockEngine {
            respond(
                content = responseJson,
                status = status,
                headers = headersOf(HttpHeaders.ContentType, "application/json")
            )
        }
        val client = HttpClient(mockEngine) {
            install(ContentNegotiation) {
                json(Json {
                    ignoreUnknownKeys = true
                    coerceInputValues = true
                    isLenient = true
                })
            }
        }
        return ApiService(client)
    }

    @Test
    fun successful_response_maps_DTO_to_domain_model() = runTest {
        val json = """
        {
            "success": true,
            "statusCode": 200,
            "data": {
                "latestVersion": "2.3.1",
                "minimumVersion": "2.0.0",
                "updateRequired": true,
                "updateAvailable": true,
                "updateMessage": "Actualización disponible",
                "storeUrl": { "android": "https://play.google.com/store/apps/details?id=com.mototaxis" },
                "maintenanceMode": false,
                "maintenanceMessage": null
            }
        }
        """.trimIndent()

        val repo = AppVersionRepositoryImpl(createMockApiService(json))
        val result = repo.checkVersion()

        assertTrue(result.isSuccess)
        val version = result.getOrThrow()
        assertEquals("2.3.1", version.latestVersion)
        assertEquals("2.0.0", version.minimumVersion)
        assertEquals(true, version.updateRequired)
        assertEquals(true, version.updateAvailable)
        assertEquals("Actualización disponible", version.updateMessage)
        assertEquals("https://play.google.com/store/apps/details?id=com.mototaxis", version.androidStoreUrl)
        assertEquals(false, version.maintenanceMode)
    }

    @Test
    fun SERVICE_UNAVAILABLE_throws_ApiException_with_correct_code() = runTest {
        val json = """
        {
            "success": false,
            "statusCode": 503,
            "error": {
                "code": "SERVICE_UNAVAILABLE",
                "message": "Servicio en mantenimiento"
            }
        }
        """.trimIndent()

        val repo = AppVersionRepositoryImpl(createMockApiService(json))
        val result = repo.checkVersion()

        assertTrue(result.isFailure)
        val error = result.exceptionOrNull()
        assertIs<ApiException>(error)
        assertEquals("SERVICE_UNAVAILABLE", error.code)
    }

    @Test
    fun null_data_throws_ApiException_INTERNAL_ERROR() = runTest {
        val json = """
        {
            "success": true,
            "statusCode": 200,
            "data": null
        }
        """.trimIndent()

        val repo = AppVersionRepositoryImpl(createMockApiService(json))
        val result = repo.checkVersion()

        assertTrue(result.isFailure)
        val error = result.exceptionOrNull()
        assertIs<ApiException>(error)
        assertEquals(ApiErrorCodes.INTERNAL_ERROR, error.code)
    }
}
