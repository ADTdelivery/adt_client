package com.adt.adtclient.data.remote

import com.adt.adtclient.core.network.ApiResponse
import com.adt.adtclient.core.network.NetworkConstants
import com.adt.adtclient.data.dto.*
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.HttpResponse
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.utils.io.charsets.Charsets
import io.ktor.utils.io.core.toByteArray
import kotlinx.serialization.Serializable

// Nota: las llamadas al backend de reportes de incidentes (api/mobile/**,
// app-logica-movil-kmp.md) NO viven acá — es un host distinto, con su propio
// HttpClient sin headers de sesión. Ver data/remote/IncidentReportApiService.kt.
class ApiService(private val httpClient: HttpClient) {

    // `password` obligatorio desde 2026-08-25 (ver LoginRequest doc comment
    // y context/registrar-cliente-servicios-implementados.md sección 4).
    // Sigue siendo JSON-RPC: SIEMPRE responde HTTP 200, el resultado real
    // (success/statusCode/error) viene adentro de `result` — AuthRepositoryImpl
    // es quien mira eso, no el status HTTP de esta llamada.
    suspend fun login(plate: String, password: String): JsonRpcResponse<LoginApiResult> {
        return httpClient.post(NetworkConstants.LOGIN) {
            contentType(ContentType.Application.Json)
            setBody(LoginRequest(plate = plate, password = password))
        }.body()
    }

    // Registro de cliente "invitado" — ya deja al usuario logueado en la
    // misma respuesta (token/expiresAt/tipoUsuario), no hace falta llamar a
    // loginEmail después. A diferencia de `login()`, es un endpoint HTTP
    // "plano": el status HTTP real coincide con `statusCode` del envelope.
    suspend fun registerCliente(request: RegisterClienteRequest): ApiResponse<RegisterClienteDataDto> {
        val jsonString = kotlinx.serialization.json.Json.encodeToString(RegisterClienteRequest.serializer(), request)
        return httpClient.post(NetworkConstants.CUSTOMERS_REGISTER) {
            // Odoo route is declared as type='http': a Content-Type: application/json
            // header makes Odoo route it through the JSON-RPC dispatcher instead,
            // which this http-type route rejects with a 400. Send the JSON body as
            // raw text/plain bytes instead, same as registerPayment/registerPapeleta.
            setBody(io.ktor.http.content.ByteArrayContent(jsonString.toByteArray(Charsets.UTF_8), contentType = ContentType.Text.Plain))
        }.body()
    }

    suspend fun getSolicitudEstado(solicitudId: Long): ApiResponse<SolicitudEstadoDataDto> {
        return httpClient.get(NetworkConstants.customersRegisterEstado(solicitudId)).body()
    }

    // Login por correo/contraseña — distingue tipoUsuario "PLACA"/"INVITADO"
    // en la respuesta (ver LoginEmailDataDto). Endpoint HTTP plano, no
    // JSON-RPC (a diferencia de login()).
    suspend fun loginEmail(request: LoginEmailRequest): ApiResponse<LoginEmailDataDto> {
        val jsonString = kotlinx.serialization.json.Json.encodeToString(LoginEmailRequest.serializer(), request)
        return httpClient.post(NetworkConstants.LOGIN_EMAIL) {
            // Odoo route is declared as type='http': a Content-Type: application/json
            // header makes Odoo route it through the JSON-RPC dispatcher instead,
            // which this http-type route rejects with a 400. Send the JSON body as
            // raw text/plain bytes instead, same as registerCliente/registerPayment.
            setBody(io.ktor.http.content.ByteArrayContent(jsonString.toByteArray(Charsets.UTF_8), contentType = ContentType.Text.Plain))
        }.body()
    }

    // `categoria` opcional — filtra server-side si se manda. No requiere
    // sesión (el backend no valida el header Authorization todavía, ver doc).
    suspend fun getBeneficios(categoria: String? = null): ApiResponse<List<BeneficioDto>> {
        return httpClient.get(NetworkConstants.BENEFICIOS) {
            if (categoria != null) parameter("categoria", categoria)
        }.body()
    }

    suspend fun getAppVersion(): ApiResponse<AppVersionDto> {
        return httpClient.get(NetworkConstants.APP_VERSION).body()
    }

    suspend fun getAppImage(code: String): ApiResponse<AppImageDto> {
        return httpClient.get(NetworkConstants.APP_IMAGES) {
            parameter("code", code)
        }.body()
    }

    // Items de contenido configurable (HU-014, ver
    // context/API-content-items.md) — sin `section` trae todos los items de
    // todas las secciones, por eso el parámetro es opcional.
    suspend fun getContentItems(section: String? = null): ApiResponse<ContentItemsDataDto> {
        return httpClient.get(NetworkConstants.CONTENT_ITEMS) {
            section?.let { parameter("section", it) }
        }.body()
    }

    suspend fun getLoanByPlate(plate: String): ApiResponse<LoanResponseDto> {
        return httpClient.get(NetworkConstants.LOANS) {
            parameter("plate", plate)
        }.body()
    }

    suspend fun getDocuments(plate: String): ApiResponse<DocumentsResponseDto> {
        return httpClient.get(NetworkConstants.DOCUMENTS) {
            parameter("plate", plate)
        }.body()
    }

    suspend fun getVehicleCapturaStatus(plate: String): ApiResponse<CapturaStatusResponseDto> {
        return httpClient.get(NetworkConstants.VEHICLE_CAPTURA_STATUS) {
            parameter("plate", plate)
        }.body()
    }

    // Credenciales Traccar del vehículo del usuario logueado (ver
    // API-traccar-credentials.md) — filtro directo por `plate` (sección 2.b),
    // más simple que depender de que el Bearer token resuelva el vehículo
    // (sección 2.a): no importa si el token venció/falta, alcanza con la
    // placa que ya tiene esta app guardada (mismo criterio de seguridad que
    // ya usa POST /v1/auth/login, según el propio doc).
    //
    // Devuelve el HttpResponse crudo en vez de `.body()` ya parseado (a
    // diferencia del resto de métodos de esta clase): este endpoint entrega
    // acceso a ubicación GPS en vivo y sus respuestas de error (401/403/404)
    // hay que poder inspeccionarlas incluso si el body no matchea
    // exactamente el ApiResponse<T> esperado — ver
    // TraccarRepositoryImpl.fetchCredentials(), mismo motivo que
    // IncidentReportApiService.toMobileResult().
    suspend fun getTraccarCredentials(plate: String): HttpResponse {
        return httpClient.get(NetworkConstants.TRACCAR_CREDENTIALS) {
            parameter("plate", plate)
        }
    }

    suspend fun getMaintenancePendientes(plate: String): ApiResponse<List<PendingMaintenanceDto>> {
        return httpClient.get(NetworkConstants.MAINTENANCE_PREVENTIVO_PENDIENTES) {
            parameter("plate", plate)
        }.body()
    }

    suspend fun getMaintenanceOrigenes(): ApiResponse<List<MaintenanceOrigenDto>> {
        return httpClient.get(NetworkConstants.MAINTENANCE_PREVENTIVO_ORIGENES).body()
    }

    suspend fun registerMaintenanceAtencion(request: MaintenanceAtencionRequest): ApiResponse<MaintenanceAtencionResponseDto> {
        val jsonString = kotlinx.serialization.json.Json.encodeToString(MaintenanceAtencionRequest.serializer(), request)
        return httpClient.post(NetworkConstants.MAINTENANCE_PREVENTIVO_ATENCION) {
            // Odoo route is declared as type='http': a Content-Type: application/json
            // header makes Odoo route it through the JSON-RPC dispatcher instead,
            // which this http-type route rejects with a 400. Send the JSON body as
            // raw text/plain bytes instead, same as registerPayment/registerPapeleta.
            setBody(io.ktor.http.content.ByteArrayContent(jsonString.toByteArray(Charsets.UTF_8), contentType = ContentType.Text.Plain))
        }.body()
    }

    suspend fun getNotifications(
        page: Int = 1,
        pageSize: Int = 20,
        unreadOnly: Boolean = false
    ): ApiResponse<NotificationsResponseDto> {
        return httpClient.get(NetworkConstants.NOTIFICATIONS) {
            parameter("page", page)
            parameter("pageSize", pageSize)
            parameter("unreadOnly", unreadOnly)
        }.body()
    }

    suspend fun markNotificationRead(notificationId: String): ApiResponse<Unit> {
        return httpClient.post("${NetworkConstants.NOTIFICATIONS}/$notificationId/read").body()
    }

    suspend fun getPromotions(
        page: Int = 1,
        pageSize: Int = 20
    ): ApiResponse<PromotionsResponseDto> {
        return httpClient.get(NetworkConstants.PROMOTIONS) {
            parameter("page", page)
            parameter("pageSize", pageSize.coerceAtMost(50))
        }.body()
    }

    suspend fun logout(plate: String, deviceId: String): ApiResponse<Unit> {
        return httpClient.post(NetworkConstants.LOGOUT) {
            contentType(ContentType.Application.Json)
            setBody(LogoutRequest(plate = plate, deviceId = deviceId))
        }.body()
    }

    suspend fun uploadVoucher(request: UploadVoucherRequest): ApiResponse<UploadVoucherResponse> {
        // Encode to JSON but send raw bytes without a Content-Type header so Odoo 'http' handler is used
        val jsonString = kotlinx.serialization.json.Json.encodeToString(UploadVoucherRequest.serializer(), request)
        return httpClient.post(NetworkConstants.UPLOAD_VOUCHER) {
            // Use ByteArrayContent with null contentType to avoid sending application/json header
            setBody(io.ktor.http.content.ByteArrayContent(jsonString.toByteArray(Charsets.UTF_8), contentType = null))
        }.body()
    }

    suspend fun registerPayment(request: RegisterPaymentRequest): ApiResponse<RegisterPaymentResponse> {
        val jsonString = kotlinx.serialization.json.Json.encodeToString(RegisterPaymentRequest.serializer(), request)
        return httpClient.post(NetworkConstants.REGISTER_PAYMENT) {
            // Backend route is configured as text/plain even with JSON body
            setBody(io.ktor.http.content.ByteArrayContent(jsonString.toByteArray(Charsets.UTF_8), contentType = ContentType.Text.Plain))
        }.body()
    }

    suspend fun getPapeletas(vehicleId: Long): PapeletasResponseDto {
        return httpClient.get(NetworkConstants.PAPELETAS) {
            parameter("idVehiculo", vehicleId)
        }.body()
    }

    suspend fun registerPapeleta(request: RegisterPapeletaRequest): RegisterPapeletaResponse {
        val jsonString = kotlinx.serialization.json.Json.encodeToString(RegisterPapeletaRequest.serializer(), request)
        return httpClient.post(NetworkConstants.REGISTER_PAPELETAS) {
            // Backend Odoo controller expects an 'http' request; avoid sending application/json request type.
            setBody(io.ktor.http.content.ByteArrayContent(jsonString.toByteArray(Charsets.UTF_8), contentType = ContentType.Text.Plain))
        }.body()
    }

    suspend fun getMaintenanceLines(vehicleId: Long): MaintenanceLinesResponse {
        // Backend expects a GET with vehicle_id as query parameter (Odoo HTTP route)
        return httpClient.get(NetworkConstants.MAINTENANCE_LINES) {
            parameter("vehicle_id", vehicleId)
        }.body()
    }

    suspend fun createMaintenance(request: CreateMaintenanceRequest): CreateMaintenanceResponse {
        return httpClient.post(NetworkConstants.MAINTENANCE_RECORD) {
            contentType(ContentType.Application.Json)
            setBody(request)
        }.body()
    }

    suspend fun getCatalogProducts(
        query: String?,
        page: Int,
        pageSize: Int,
        categoryId: Int?,
        vehicleModelId: Int?
    ): ApiResponse<CatalogProductsDataDto> {
        return httpClient.get(NetworkConstants.CATALOG_PRODUCTS) {
            if (!query.isNullOrBlank()) parameter("q", query)
            parameter("page", page)
            parameter("pageSize", pageSize)
            if (categoryId != null) parameter("categoryId", categoryId)
            if (vehicleModelId != null) parameter("vehicleModelId", vehicleModelId)
        }.body()
    }

    suspend fun getCatalogProductDetail(productId: Int): ApiResponse<CatalogProductDetailDataDto> {
        return httpClient.get("${NetworkConstants.CATALOG_PRODUCTS}/$productId").body()
    }

    suspend fun registerFcm(request: RegisterFcmRequest): Unit {
        try {
            val jsonString = kotlinx.serialization.json.Json.encodeToString(RegisterFcmRequest.serializer(), request)
            httpClient.post(NetworkConstants.REGISTER_FCM) {
                // Odoo route is declared as type='http': send raw text body, not JSON request type.
                setBody(io.ktor.http.content.ByteArrayContent(jsonString.toByteArray(Charsets.UTF_8), contentType = ContentType.Text.Plain))
            }
        } catch (e: Exception) {
            // Keep flow resilient, but log the cause for diagnostics.
            println("[registerFcm] request failed: ${e.message}")
            e.printStackTrace()
        }
    }
}

@Serializable
data class LogoutRequest(
    val plate: String,
    val deviceId: String
)
