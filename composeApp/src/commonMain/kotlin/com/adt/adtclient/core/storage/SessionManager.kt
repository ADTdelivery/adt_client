package com.adt.adtclient.core.storage

import com.russhwolf.settings.Settings
import com.russhwolf.settings.set
import com.russhwolf.settings.get

class SessionManager(private val settings: Settings) {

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

    // Platform name (overridden per platform)
    fun getPlatformName(): String = "multiplatform"

    // Clear all session data
    fun clearSession() {
        settings.clear()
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
