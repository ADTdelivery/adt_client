package com.adt.adtclient.core.network

object NetworkConstants {
    // DEV environment base URL
    const val BASE_URL_DEV = "http://192.168.100.84:8069/"
    // RELEASE environment base URL
    const val BASE_URL_RELEASE = "http://52.15.86.160:8074/"

    // Default base URL (switch based on build)
    const val BASE_URL = BASE_URL_RELEASE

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

    // Registro de cliente "invitado" (feature/registration) + login por
    // correo/contraseña + Beneficios — implementados en `adt_comercial` según
    // context/registrar-cliente-servicios-implementados.md (reemplaza a
    // registrar-cliente-servicio-propuesto.md, la propuesta original). Mismo
    // host/envelope que el resto de estas constantes — NO es el host aparte
    // de reportes de incidentes.
    const val CUSTOMERS_REGISTER = "v1/customers/register"
    fun customersRegisterEstado(solicitudId: Long) = "v1/customers/register/$solicitudId"
    const val LOGIN_EMAIL = "v1/auth/login-email"
    const val BENEFICIOS = "v1/beneficios"

    // Items de contenido configurable desde Odoo (HU-014, ver
    // context/API-content-items.md) — carruseles/banners genéricos armados
    // por sección sin programar pantalla nueva. Sin auth (auth='none' en el
    // backend), mismo host que el resto de estas constantes. Sección usada
    // por el carrusel de "Mi Vehículo": "mi_vehiculo".
    const val CONTENT_ITEMS = "v1/content-items"

    // Credenciales Traccar del vehículo del usuario logueado (módulo
    // adt_traccar_device, ver API-traccar-credentials.md en la raíz del
    // repo). Mismo host/envelope/auth que el resto de estas constantes
    // (Bearer token de mobile.token, ya inyectado por createHttpClient) —
    // el token resuelve el vehículo solo, no hace falta mandar `plate`.
    const val TRACCAR_CREDENTIALS = "v1/app/traccar-credentials"

    // Reportes de incidentes (app del vecino, ver app-logica-movil-kmp.md).
    // Backend DISTINTO al resto de la app (host propio, todavía por confirmar) —
    // por eso tiene su propia base URL y su propio HttpClient sin headers de
    // sesión (ver core/network/IncidentReportHttpClientFactory.kt): no tiene
    // sentido, y es un riesgo de fuga de datos, mandarle el Bearer/cookie de
    // sesión del backend de préstamos a un host de terceros.
    // Misma URL para dev y release (confirmado por el usuario).
    const val MOBILE_BASE_URL_DEV = "http://52.15.86.160:8089/"
    const val MOBILE_BASE_URL_RELEASE = "http://52.15.86.160:8089/"
    const val MOBILE_BASE_URL = MOBILE_BASE_URL_DEV

    // Superficie 100% anónima: sin token/plate, solo la API key de app (ver
    // MOBILE_APP_API_KEY_HEADER más abajo) inyectada por IncidentReportHttpClientFactory.
    // Rutas relativas a MOBILE_BASE_URL (no a BASE_URL).
    const val MOBILE_CATEGORIAS = "api/mobile/categorias"
    const val MOBILE_REPORTES = "api/mobile/reportes"
    const val MOBILE_REPORTES_CERCANOS = "api/mobile/reportes/cercanos"
    fun mobileReporteMultimediaUrls(reporteId: String) = "api/mobile/reportes/$reporteId/multimedia/urls"
    fun mobileReporteMultimediaConfirmar(reporteId: String) = "api/mobile/reportes/$reporteId/multimedia/confirmar"

    // Header fijo de autenticación de la app móvil (nunca ligado a una persona,
    // sección 2 del documento). El valor real se inyecta por entorno abajo,
    // igual que BASE_URL — en CI se recomienda sobreescribirlo desde una env var
    // en vez de commitear el valor real de producción.
    const val MOBILE_APP_API_KEY_HEADER = "X-App-Api-Key"
    // Key real actualizada por el usuario, 2026-08-12 (reemplaza al default
    // "changeme-mobile-api-key" de application.yml). Misma value para dev y
    // release, igual que MOBILE_BASE_URL — si en algún momento el backend usa
    // una key de producción distinta a la de dev, hay que separarlas.
    const val MOBILE_APP_API_KEY_DEV = "db34b4264ccc57cadd11f1e70c310260c989fd89"
    const val MOBILE_APP_API_KEY_RELEASE = "db34b4264ccc57cadd11f1e70c310260c989fd89"
    const val MOBILE_APP_API_KEY = MOBILE_APP_API_KEY_DEV

    // Mapa estático embebido en el detalle de un reporte (ReporteDetalleScreen):
    // se pide una imagen PNG con el pin ya dibujado vía Google Static Maps API
    // (https://maps.googleapis.com/maps/api/staticmap), no un SDK de mapas — el
    // proyecto no tiene ninguno integrado (ni Android ni iOS, y iOS no tiene
    // CocoaPods/SPM configurado para meter el nativo). Se pide como una imagen
    // más con Coil (AsyncImage), igual que cualquier otra foto de la app.
    //
    // Key reutilizada del otro proyecto del usuario (adt_capture/app/src/main/
    // AndroidManifest.xml, meta-data com.google.android.geo.API_KEY) — 2026-08-11.
    // TODO ACCIONABLE: probada en vivo contra este mismo endpoint y el mapa
    // todavía NO carga — Google devuelve "This API is not activated on your
    // API project" (confirmado con curl). Esa key tiene habilitado "Maps SDK
    // for Android" pero no "Maps Static API" en el mismo proyecto de Google
    // Cloud. Para que funcione: entrar a console.cloud.google.com con ese
    // mismo proyecto de GCP y habilitar "Maps Static API" (no hace falta una
    // key nueva, es la misma, solo falta activar el servicio). Tier gratis:
    // 100k cargas/mes al momento de escribir esto. Hasta que se habilite, el
    // mapa se ve como el recuadro gris de fallback (Coil absorbe el error,
    // no rompe la pantalla).
    const val GOOGLE_STATIC_MAPS_API_KEY = "AIzaSyAUS_qVNz_nYYSGZTLUffSTlUaL21tfeSc"

    /** `markers=color:red|lat,lng` dibuja el pin en el punto exacto — mismo parámetro que usaría cualquier request manual a la API. */
    fun staticMapUrl(latitud: Double, longitud: Double, anchoPx: Int = 640, altoPx: Int = 360, zoom: Int = 16): String =
        "https://maps.googleapis.com/maps/api/staticmap" +
            "?center=$latitud,$longitud" +
            "&zoom=$zoom" +
            "&size=${anchoPx}x$altoPx" +
            "&scale=2" +
            "&markers=color:red%7C$latitud,$longitud" +
            "&key=$GOOGLE_STATIC_MAPS_API_KEY"

    // Timeouts
    const val CONNECT_TIMEOUT_MS = 30_000L
    const val READ_TIMEOUT_MS = 30_000L
}
