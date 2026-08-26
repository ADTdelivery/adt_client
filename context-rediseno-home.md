# Contexto para rediseño: nueva pantalla "Home" en lugar de bottom navigation

## Propósito de este documento

Insumo para diseñar una nueva pantalla de entrada tipo "home" (varias opciones/tarjetas) que **reemplace** el `PillTabBar` (bottom navigation) actual como forma principal de moverse por la app. Es un inventario de todo lo que la app ya tiene — features, pantallas, flujos y cómo se relacionan — para que el rediseño parta de lo real, no de una lista adivinada. No es un plan de implementación todavía.

## Stack técnico (contexto rápido)

- Kotlin Multiplatform (Android + iOS) con Compose Multiplatform, Clean Architecture (`domain`/`data`/`presentation` por feature), MVVM con `StateFlow`.
- Koin para DI, un módulo (`XModule.kt`) por feature bajo `feature/<nombre>/di/`.
- Ktor para red, Coil 3 para imágenes, `multiplatform-settings` para persistencia simple (sesión), Navigation Compose para el grafo de rutas.
- Un solo `NavHost` en `App.kt` con todas las rutas (`object NavRoutes`). El bottom nav actual (`PillTabBar`) es un componente propio en `core/ui/components/PillTabBar.kt`, no un `NavigationBar` de Material3.
- **Dos backends distintos**: el principal (Odoo, con sesión por placa vía `SessionManager`) y uno aparte solo para Reportes de incidentes (anónimo salvo los datos del reportante, host distinto, API key fija — ver `feature/incidentreport/`).
- Diseño: paleta morada (`Brand900`…`Brand50`, ver `core/ui/theme/Colors.kt`), sin librería de Material Icons (los íconos son `Res.drawable/*.png` propios o, cuando no existe un asset, emoji/glifos Unicode simples — patrón usado consistentemente en todo el proyecto).

## Navegación actual: 6 tabs + pantallas colgadas de cada uno

El `PillTabBar` tiene 6 pills fijas (`core/ui/components/PillTabBar.kt`, usado desde `App.kt`). Cada una es la **raíz** de un grupo de pantallas relacionadas a las que se navega con `popUpTo(HOME){saveState=true} + launchSingleTop + restoreState` (mismo patrón repetido en todos los puntos de navegación entre tabs).

### 1. "Préstamo" (`NavRoutes.HOME`) — `feature/loan`
Pantalla de inicio real de la app (primera cosa que ve el usuario tras login). `LoanScreen`:
- Progreso del préstamo (barra + % + cuotas pagadas/totales).
- Card "Pago semanal": cuotas retrasadas, cuota actual, total a pagar, botón "Pagar" → `PaymentBottomSheet`.
- Tabla de cuotas por pagar (`InstallmentTable`/`InstallmentRow`/`InstallmentCard`), cada una puede estar "En mora"/"Pendiente".
- Botón "Cargar documento" → `NavRoutes.UPLOAD` (`UploadDocumentScreen`, subir comprobante de pago contra una cuota específica — cámara/galería).
- Accesos directos a "Cuenta Autorizada" y "Atención al cliente" (`SupportBottomSheet`).
- Header compartido con notificaciones (badge de no leídos) y perfil.

### 2. "Vehículo" (`NavRoutes.DOCUMENTS`) — landing propio + 4 sub-secciones
`MiVehiculoScreen` (`feature/documents`) es en sí un mini-menú, no una pantalla de contenido — muestra 4 accesos + un carrusel:
- **Documentos del vehículo** → `NavRoutes.VEHICLE_DOCUMENTS` (`feature/documents/DocumentsScreen`) — papeles del vehículo, subida/verificación de documentos.
- **Mantenimiento TVS** → `NavRoutes.MAINTENANCE` (`feature/maintenance/MaintenanceScreen`) — historial de mantenimientos, botón para crear uno nuevo → `NavRoutes.CREATE_MAINTENANCE` (`CreateMaintenanceScreen`).
- **Papeletas** → `NavRoutes.PAPELETAS` (`feature/papeletas/PapeletasScreen`) — multas/papeletas de tránsito del vehículo, registrar una nueva → `NavRoutes.CREATE_PAPELETA` (`CreatePapeletaScreen`).
- **Ubicación del Vehículo** → `NavRoutes.VEHICLE_TRACKING` (`feature/tracking/VehicleTrackingScreen`) — GPS en vivo del vehículo vía WebSocket (Traccar), mapa con la posición actual, bottom sheet con detalle (`VehicleBottomSheetContent`).
- **Carrusel "Mi Vehículo"** (`feature/contentitems`, HU-014): contenido configurable desde Odoo (promos/avisos), se muestra como overlay de pantalla completa al entrar a este tab (no embebido), con soporte de deep link interno por ítem.

### 3. "Promos" (`NavRoutes.PROMOTIONS`) — `feature/promotions`
`PromotionsScreen` — feed de promociones/ofertas, cada una puede traer un deep link interno (navega directo a otra pantalla de la app, p. ej. a un producto del catálogo).

### 4. "Tienda" (`NavRoutes.CATALOG`) — `feature/catalog`
- `ProductListScreen` — catálogo de productos/repuestos, con badges de mantenimiento preventivo pendiente.
- `ProductDetailScreen` (`catalog/product/{productId}`) — detalle de un producto.
- **Mantenimiento preventivo** (`feature/preventivemaintenance`, ruta `catalog/mantenimiento-preventivo?reglaId=`) — pantalla de pantalla completa que se auto-abre (una vez por sesión) cuando hay "reglas" de mantenimiento preventivo pendientes, ya sea al entrar orgánicamente a Tienda o vía deep link desde una notificación push (`adt://mantenimiento/campana/...`). Tiene su propio `AttentionBottomSheet`.

### 5. "Reportes" / seguridad vecinal (`NavRoutes.INCIDENT_REPORT_CAPTURE`) — `feature/incidentreport`
El único tab cuya raíz **no** es una pantalla de contenido sino la cámara:
- **Raíz del tab**: `CapturarEvidenciaScreen` — viewfinder de cámara en vivo (CameraX real en Android, placeholder en iOS), pantalla completa, edge-to-edge, sin bottom bar mientras está activa. Captura foto o video (o elige de galería) → va directo al formulario con la evidencia precargada.
- **Formulario** (`NavRoutes.INCIDENT_REPORT_CREATE`, `CreateIncidentReportScreen`): categoría fija en "Robo" (elegida sola, no la pide al usuario), datos del reportante autocompletados desde la sesión (nombre/apellido parseados de `SessionManager.getCustomerName()`, teléfono de la sesión, "documento de identidad" = placa del vehículo — no hay DNI real guardado en la app), y 3 campos reales: Ubicación (mapa interactivo Google Maps Compose con marcador + círculo de precisión, Android-only), Comentario (opcional, máx. 500), Evidencia (tiles horizontales, obligatoria al menos una).
- **Historial/feed público** (`NavRoutes.INCIDENT_REPORTS`, `IncidentReportListScreen`) — reachable solo desde el banner "Ver reportes cercanos o historial" de la cámara, o el botón "Reportar incidente" (ambos llevan a la cámara realmente). Modos "Todos"/"Cerca de mí"/"Mapa" (mapa interactivo con pines, Android-only). Es donde aterriza el usuario después de enviar un reporte con éxito.
- **Detalle de un reporte** (`NavRoutes.INCIDENT_REPORT_DETAIL`, `ReporteDetalleScreen`) — evidencia pública, ubicación, punto de atención asignado si ya lo hay.
- Backend **completamente distinto** al resto de la app (host propio, sin `Authorization`, solo `X-App-Api-Key`) — el reportante SÍ se identifica (nombre/apellido/documento obligatorios), pero nada de esto se pide manualmente en la UI actual.
- Cola local + sync en segundo plano si falla el envío (`IncidentReportSyncCoordinator`, sin WorkManager — solo sincroniza con la app abierta).

### 6. "Perfil" (`NavRoutes.PROFILE`) — `feature/profile`
`ProfileScreen` — datos de la cuenta, logout.

## Pantallas que NO son tabs (accesibles desde header/otros flujos)

- **Notificaciones** (`NavRoutes.NOTIFICATIONS`, `feature/notifications`) — feed in-app, accesible desde el ícono de campana (con badge de no leídos) presente en varias de las pantallas de tab (Préstamo, Vehículo, Promos, Tienda). Soporta deep link a cualquier otra ruta interna, incluyendo el flujo de mantenimiento preventivo.
- **Splash** (`NavRoutes.SPLASH`) — chequeo de sesión, force-update bloqueante, modo mantenimiento (dialogs a nivel app, no de pantalla).
- **Login** (`NavRoutes.LOGIN`) — login por placa del vehículo (no usuario/contraseña tradicional).
- **Upload de comprobante** (`NavRoutes.UPLOAD`) — colgado de una cuota específica del préstamo.

## Mecanismos transversales a tener en cuenta en el rediseño

- **Deep links internos**: notificaciones push y promociones pueden apuntar a cualquier ruta interna (`navController.navigate(deepLink)` con try/catch silencioso si la ruta no existe en esa versión). Un rediseño de navegación tiene que preservar que todas las rutas sigan siendo alcanzables por string, aunque cambie cómo se llega a ellas desde la UI.
- **Sesión por placa** (`SessionManager`): casi todo el árbol (Préstamo/Vehículo/Promos/Tienda/Perfil) depende de sesión activa y usa `customerName`/`unreadCount` pasados a cada pantalla — Reportes es la única isla anónima (con su propio backend).
- **`popUpTo(HOME){saveState=true}` como patrón único** de cambio de tab — preserva scroll/estado de ViewModel al volver. Cualquier nuevo "home con opciones" que reemplace al bottom bar debería seguir usando este mismo mecanismo para no perder ese comportamiento.
- **Auto-aperturas de pantalla completa**: mantenimiento preventivo pendiente (al entrar a Tienda) y el carrusel de contenido de Vehículo se auto-muestran una vez por sesión/entrada — comportamiento a decidir si se mantiene igual en el rediseño.
- **Limitaciones Android-only documentadas**: mapas interactivos (Google Maps Compose, tanto en Reportes como en Vehículo/tracking) y la cámara en vivo (CameraX) solo tienen implementación real en Android — iOS muestra placeholders informativos (sin CocoaPods/SPM configurado en el proyecto). Cualquier feature nueva del rediseño que necesite algo similar hereda esta misma restricción salvo que se decida invertir en configurar dependencias nativas para iOS.
- **Sin librería de íconos**: el rediseño de un home con "varias opciones" (probablemente tarjetas/grid con íconos) va a necesitar decidir entre reusar los `Res.drawable/*.png` existentes (money_bag, google_docs, limited_offer, shopping_bag, secure, account, location, camera, gallery, wrench, settings, etc. — ver `composeApp/src/commonMain/composeResources/drawable/`) o encargar assets nuevos — no hay Material Icons como atajo.

## Candidatos a "opciones" del nuevo home (mapeo directo desde lo actual)

Si el nuevo home reemplaza 1:1 al bottom bar, las opciones mínimas son las 6 raíces de tab de hoy. Pero varias pantallas que hoy están *anidadas dentro* de un tab (no son raíz) podrían promoverse a opciones de primer nivel del nuevo home, ya que conceptualmente son features independientes:

| Hoy (raíz de tab) | Hoy (anidado, 2do nivel) |
|---|---|
| Préstamo (pagos, cuotas) | Cargar comprobante |
| Vehículo (menú intermedio) | Documentos del vehículo |
| | Mantenimiento TVS |
| | Papeletas |
| Ubicación del vehículo | |
| Promos | |
| Tienda (catálogo) | Mantenimiento preventivo (auto-modal) |
| Reportes de seguridad (cámara) | Historial/feed de reportes |
| Perfil | |
| *(sin tab)* | Notificaciones |

## Preguntas abiertas para la próxima etapa (no resueltas en este documento)

1. ¿El nuevo home reemplaza el bottom bar en **todas** las pantallas, o convive con navegación normal una vez dentro de una sección (p. ej. bottom bar desaparece, pero cada sección tiene su propio botón "volver al home")?
2. ¿Se aplana el menú de "Vehículo" (Documentos/Mantenimiento/Papeletas/Ubicación) a 4 opciones de primer nivel en el nuevo home, o se mantiene como sub-menú?
3. ¿"Reportes" sigue abriendo la cámara directo, o en un home con más opciones visibles tiene más sentido que abra el feed/historial primero y la cámara sea una acción explícita ("Reportar incidente")?
4. ¿Notificaciones pasa a ser una opción visible del home (hoy solo vive como ícono de campana), o se mantiene como acceso secundario?
5. ¿Se conserva el patrón `popUpTo(HOME){saveState=true}` tal cual, o el nuevo home implica repensar el back stack (por ejemplo, "home" deja de ser sinónimo de `NavRoutes.HOME`/Préstamo)?
