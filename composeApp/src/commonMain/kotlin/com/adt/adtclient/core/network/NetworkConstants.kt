package com.adt.adtclient.core.network

object NetworkConstants {
    // DEV environment base URL
    const val BASE_URL_DEV = "http://192.168.100.77:8069/"
    // RELEASE environment base URL
    const val BASE_URL_RELEASE = "http://52.15.86.160:8074/"

    // Default base URL (switch based on build)
    const val BASE_URL = BASE_URL_DEV

    // Endpoints
    const val LOGIN = "v1/auth/login"
    const val APP_VERSION = "v1/app/version"
    const val LOANS = "v1/loans"
    const val DOCUMENTS = "v1/documents"
    const val NOTIFICATIONS = "v1/notifications"
    const val PROMOTIONS = "v1/promotions"
    const val LOGOUT = "v1/auth/logout"
    const val UPLOAD_VOUCHER = "v1/installments/upload_voucher"
    const val REGISTER_PAYMENT = "api/v1/pagos/registrar"
    const val PAPELETAS = "v1/papeletas"
    const val REGISTER_PAPELETAS = "v1/papeletas/register"
    const val MAINTENANCE_LINES = "v1/maintenance/lines"
    const val MAINTENANCE_RECORD = "v1/maintenance/record"
    const val REGISTER_FCM = "v1/fcm/register"
    const val CATALOG_PRODUCTS = "v1/catalog/products"
    const val APP_IMAGES = "v1/app-images"
    const val VEHICLE_CAPTURA_STATUS = "v1/vehicles/captura-status"
    const val MAINTENANCE_PREVENTIVO_PENDIENTES = "v1/mantenimiento-preventivo/pendientes"
    const val MAINTENANCE_PREVENTIVO_ORIGENES = "v1/mantenimiento-preventivo/origenes"
    const val MAINTENANCE_PREVENTIVO_ATENCION = "v1/mantenimiento-preventivo/atencion"

    // Timeouts
    const val CONNECT_TIMEOUT_MS = 30_000L
    const val READ_TIMEOUT_MS = 30_000L
}
