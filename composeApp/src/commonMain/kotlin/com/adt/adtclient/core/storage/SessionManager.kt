package com.adt.adtclient.core.storage

import com.adt.adtclient.data.cache.LoanCache
import com.russhwolf.settings.Settings
import com.russhwolf.settings.set
import com.russhwolf.settings.get

class SessionManager(
    private val settings: Settings,
    // Defaulted so existing single-arg call sites (tests) keep compiling;
    // production DI (Modules.kt) passes the shared Koin singleton so
    // clearSession() actually flushes the same cache the app reads from.
    private val loanCache: LoanCache = LoanCache()
) {

    companion object {
        private const val KEY_TOKEN = "auth_token"
        private const val KEY_PLATE = "user_plate"
        private const val KEY_DEVICE_ID = "device_id"
        private const val KEY_CUSTOMER_NAME = "customer_name"
        private const val KEY_CUSTOMER_PHONE = "customer_phone"
        private const val KEY_CUSTOMER_ADDRESS = "customer_address"
        private const val KEY_CUSTOMER_NATIONALITY = "customer_nationality"
        private const val KEY_CUSTOMER_MARITAL_STATUS = "customer_marital_status"
        private const val KEY_VEHICLE_ID = "vehicle_id"
        private const val KEY_SESSION_ID = "session_id"
        private const val KEY_IS_GUEST = "is_guest_user"
    }

    // Token management
    fun saveToken(token: String) {
        settings[KEY_TOKEN] = token
    }

    fun getToken(): String? = settings.getStringOrNull(KEY_TOKEN)

    fun clearToken() {
        settings.remove(KEY_TOKEN)
    }

    fun hasToken(): Boolean = getToken() != null

    // Plate management
    fun savePlate(plate: String) {
        settings[KEY_PLATE] = plate
    }

    fun getPlate(): String? = settings.getStringOrNull(KEY_PLATE)

    // Device ID - persistent UUID
    fun getDeviceId(): String {
        val existing = settings.getStringOrNull(KEY_DEVICE_ID)
        if (existing != null) return existing
        val newId = generateUuid()
        settings[KEY_DEVICE_ID] = newId
        return newId
    }

    // Customer info (saved from loan response for profile)
    fun saveCustomerInfo(
        name: String,
        phone: String,
        address: String,
        nationality: String,
        maritalStatus: String
    ) {
        settings[KEY_CUSTOMER_NAME] = name
        settings[KEY_CUSTOMER_PHONE] = phone
        settings[KEY_CUSTOMER_ADDRESS] = address
        settings[KEY_CUSTOMER_NATIONALITY] = nationality
        settings[KEY_CUSTOMER_MARITAL_STATUS] = maritalStatus
    }

    fun getCustomerName(): String = settings.getStringOrNull(KEY_CUSTOMER_NAME) ?: ""
    fun getCustomerPhone(): String = settings.getStringOrNull(KEY_CUSTOMER_PHONE) ?: ""
    fun getCustomerAddress(): String = settings.getStringOrNull(KEY_CUSTOMER_ADDRESS) ?: ""

    // Vehicle id (stored as string for multiplatform safety)
    fun saveVehicleId(id: Long) { settings[KEY_VEHICLE_ID] = id.toString() }

    fun getVehicleId(): Long? = settings.getStringOrNull(KEY_VEHICLE_ID)?.toLongOrNull()

    // Session cookie id
    fun saveSessionId(sessionId: String) { settings[KEY_SESSION_ID] = sessionId }
    fun getSessionId(): String? = settings.getStringOrNull(KEY_SESSION_ID)

    // Tipo de usuario: placa (vehículo real, login normal por placa) vs.
    // "invitado" (se registró desde "Registrar cliente" / "Únete a la
    // flota" pero todavía no tiene vehículo asignado — ver
    // RegisterClientViewModel.submit() y [[register_client_flow]]). Gatea
    // NavRoutes.VEHICLE_HOME en App.kt: un invitado ve
    // GuestVehiclePromoScreen en vez del hub normal de "Mi Vehículo". El
    // login por placa (LoginViewModel) siempre guarda `false` explícitamente
    // al loguear, por si el mismo dispositivo tenía una sesión de invitado
    // previa sin cerrar sesión.
    fun saveIsGuestUser(isGuest: Boolean) { settings[KEY_IS_GUEST] = isGuest }
    fun isGuestUser(): Boolean = settings.getBoolean(KEY_IS_GUEST, false)

    // Platform name (overridden per platform)
    fun getPlatformName(): String = "multiplatform"

    // Clear all session data on logout / forced session expiry: persisted
    // state (token, plate, customer info, vehicle, guest flag, etc.) AND
    // in-memory caches (LoanCache) that would otherwise keep showing the
    // previous account's data if another user logs into the same device.
    // Preserves KEY_DEVICE_ID on purpose: it identifies the physical
    // device, not the logged-in account (FCM/device-header churn otherwise).
    fun clearSession() {
        val deviceId = settings.getStringOrNull(KEY_DEVICE_ID)
        settings.clear()
        if (deviceId != null) settings[KEY_DEVICE_ID] = deviceId
        loanCache.clear()
    }

    private fun generateUuid(): String {
        // Simple UUID generation for multiplatform
        val chars = "0123456789abcdef"
        val sections = listOf(8, 4, 4, 4, 12)
        return sections.joinToString("-") { length ->
            (1..length).map { chars.random() }.joinToString("")
        }
    }
}
