package com.adt.adtclient.feature.tracking.presentation

import adtclient.composeapp.generated.resources.Res
import adtclient.composeapp.generated.resources.tuk_tuk
import android.graphics.Bitmap
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.imageResource
import org.maplibre.android.MapLibre
import org.maplibre.android.camera.CameraPosition
import org.maplibre.android.camera.CameraUpdateFactory
import org.maplibre.android.geometry.LatLng
import org.maplibre.android.maps.MapLibreMap
import org.maplibre.android.maps.MapView
import org.maplibre.android.maps.Style
import org.maplibre.android.style.layers.FillLayer
import org.maplibre.android.style.layers.LineLayer
import org.maplibre.android.style.layers.Property
import org.maplibre.android.style.layers.PropertyFactory
import org.maplibre.android.style.layers.SymbolLayer
import org.maplibre.android.style.sources.GeoJsonSource
import org.maplibre.geojson.Feature
import org.maplibre.geojson.LineString
import org.maplibre.geojson.Point
import org.maplibre.geojson.Polygon
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin

// Reemplaza Google Maps Compose (piloto 2026-08-25, ver conversación: se
// evaluó MapLibre Compose Multiplatform para Android+iOS, pero exige Kotlin
// 2.4.10 y Compose Multiplatform 1.12.0 — este último a su vez exige AGP
// 9.1.0+/compileSdk 37, una modernización de build completa que el usuario
// decidió NO encarar ahora). Se usa en cambio MapLibre Native (SDK Android
// clásico, `View` + `AndroidView`, sin exigencias de Kotlin/Compose/AGP más
// nuevas que las que ya tiene el proyecto) con tiles vectoriales gratis de
// OpenFreeMap (sin API key, sin límite de uso, a diferencia de Google Maps).
//
// A diferencia de GoogleMap (Compose declarativo con `Marker`/`Circle`/
// `Polyline`), el SDK clásico de MapLibre es imperativo: un único
// `MapLibreMap` + `Style` con fuentes GeoJSON que se actualizan a mano en
// cada cambio de estado, en vez de recomponer. `remember`s de más abajo
// guardan esas referencias vivas entre recomposiciones.
private const val STYLE_URL = "https://tiles.openfreemap.org/styles/liberty"
private val CENTRO_POR_DEFECTO = LatLng(-12.0464, -77.0428)
private const val ZOOM_POR_DEFECTO = 12.0
private const val ZOOM_PRIMER_FIX = 17.0

private const val SRC_VEHICLE = "vehicle-src"
private const val SRC_ACCURACY = "accuracy-src"
private const val SRC_ROUTE = "route-src"
private const val IMG_VEHICLE = "vehicle-icon"

@Composable
actual fun VehicleTrackingMapContent(
    hasPosition: Boolean,
    latitude: Double,
    longitude: Double,
    accuracy: Double,
    routePoints: List<RoutePoint>,
    routeVisible: Boolean,
    recenterTick: Int,
    modifier: Modifier
) {
    val lifecycleOwner = LocalLifecycleOwner.current

    var mapView by remember { mutableStateOf<MapView?>(null) }
    var mapLibreMap by remember { mutableStateOf<MapLibreMap?>(null) }
    var vehicleSource by remember { mutableStateOf<GeoJsonSource?>(null) }
    var accuracySource by remember { mutableStateOf<GeoJsonSource?>(null) }
    var routeSource by remember { mutableStateOf<GeoJsonSource?>(null) }
    // Referencias a las capas (no solo las fuentes) para poder ocultarlas
    // con `visibility` en vez de mandarles una geometría vacía — un Polygon/
    // LineString de GeoJSON no admite "sin puntos" (mínimo 2 para una línea,
    // 4 para un anillo cerrado), a diferencia del `Circle`/`Polyline`
    // opcionales de Google Maps Compose.
    var routeLayer by remember { mutableStateOf<LineLayer?>(null) }
    var accuracyFillLayer by remember { mutableStateOf<FillLayer?>(null) }
    var accuracyOutlineLayer by remember { mutableStateOf<LineLayer?>(null) }
    var currentZoom by remember { mutableStateOf(ZOOM_POR_DEFECTO) }
    var isUserInteracting by remember { mutableStateOf(false) }
    var previousPosition by remember { mutableStateOf<LatLng?>(null) }
    val hasInitializedCamera = remember { mutableStateOf(false) }

    // Ícono propio del vehículo — mismo bitmap/escala que la versión Google
    // Maps (tuk_tuk.png, sin rotación: ver ese comentario en el git blame de
    // este archivo / memoria del proyecto traccar_vehicle_tracking.md).
    val vehicleBitmap = imageResource(Res.drawable.tuk_tuk)
    val vehicleAndroidBitmap: Bitmap = remember(vehicleBitmap) {
        val original = vehicleBitmap.asAndroidBitmap()
        val targetWidthPx = 260
        val targetHeightPx = (original.height.toFloat() / original.width * targetWidthPx).toInt()
        Bitmap.createScaledBitmap(original, targetWidthPx, targetHeightPx, true)
    }

    Box(modifier = modifier) {
        AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = { context ->
                MapLibre.getInstance(context)
                MapView(context).apply {
                    onCreate(null)
                    mapView = this
                    getMapAsync { map ->
                        map.cameraPosition = CameraPosition.Builder()
                            .target(CENTRO_POR_DEFECTO)
                            .zoom(ZOOM_POR_DEFECTO)
                            .build()

                        map.addOnCameraMoveStartedListener { reason ->
                            isUserInteracting = reason == MapLibreMap.OnCameraMoveStartedListener.REASON_API_GESTURE
                        }
                        // Google Maps Compose derivaba `isUserInteracting` de
                        // `cameraPositionState.isMoving` (se vuelve false solo
                        // al asentarse la cámara) — acá hace falta resetearlo
                        // a mano en el mismo evento de "asentada".
                        map.addOnCameraIdleListener {
                            currentZoom = map.cameraPosition.zoom
                            isUserInteracting = false
                        }

                        map.setStyle(Style.Builder().fromUri(STYLE_URL)) { style ->
                            style.addImage(IMG_VEHICLE, vehicleAndroidBitmap)

                            val routeGeoJson = GeoJsonSource(SRC_ROUTE)
                            val accuracyGeoJson = GeoJsonSource(SRC_ACCURACY)
                            val vehicleGeoJson = GeoJsonSource(
                                SRC_VEHICLE,
                                Feature.fromGeometry(Point.fromLngLat(CENTRO_POR_DEFECTO.longitude, CENTRO_POR_DEFECTO.latitude))
                            )
                            style.addSource(routeGeoJson)
                            style.addSource(accuracyGeoJson)
                            style.addSource(vehicleGeoJson)

                            // Empiezan ocultas (`visibility(NONE)`): recién se
                            // muestran cuando el primer LaunchedEffect de más
                            // abajo confirma que hay datos reales que dibujar.
                            val newRouteLayer = LineLayer("route-line", SRC_ROUTE).withProperties(
                                PropertyFactory.lineColor("#6D3BD9"),
                                PropertyFactory.lineWidth(4f),
                                PropertyFactory.visibility(Property.NONE)
                            )
                            val newAccuracyFillLayer = FillLayer("accuracy-fill", SRC_ACCURACY).withProperties(
                                PropertyFactory.fillColor("#6D3BD9"),
                                PropertyFactory.fillOpacity(0.15f),
                                PropertyFactory.visibility(Property.NONE)
                            )
                            val newAccuracyOutlineLayer = LineLayer("accuracy-outline", SRC_ACCURACY).withProperties(
                                PropertyFactory.lineColor("#6D3BD9"),
                                PropertyFactory.lineWidth(1.5f),
                                PropertyFactory.lineOpacity(0.6f),
                                PropertyFactory.visibility(Property.NONE)
                            )
                            style.addLayer(newRouteLayer)
                            style.addLayer(newAccuracyFillLayer)
                            style.addLayer(newAccuracyOutlineLayer)
                            style.addLayer(
                                SymbolLayer("vehicle-symbol", SRC_VEHICLE).withProperties(
                                    PropertyFactory.iconImage(IMG_VEHICLE),
                                    PropertyFactory.iconAllowOverlap(true),
                                    PropertyFactory.iconIgnorePlacement(true)
                                )
                            )

                            routeSource = routeGeoJson
                            accuracySource = accuracyGeoJson
                            vehicleSource = vehicleGeoJson
                            routeLayer = newRouteLayer
                            accuracyFillLayer = newAccuracyFillLayer
                            accuracyOutlineLayer = newAccuracyOutlineLayer
                            mapLibreMap = map
                        }
                    }
                }
            }
        )

        // Barra de escala estilo apps de flota — sin cambios, es matemática
        // pura (Web Mercator), no depende del SDK de mapas.
        ScaleBar(
            zoom = currentZoom.toFloat(),
            latitude = if (hasPosition) latitude else CENTRO_POR_DEFECTO.latitude,
            modifier = Modifier.align(Alignment.BottomStart).padding(start = 12.dp, bottom = 12.dp)
        )
    }

    // Lifecycle del MapView clásico — a diferencia de GoogleMap (Compose
    // puro), un MapView de Android View necesita que le reenvíen onStart/
    // onResume/onPause/onStop/onDestroy a mano.
    DisposableEffect(lifecycleOwner, mapView) {
        val view = mapView
        if (view == null) {
            return@DisposableEffect onDispose {}
        }
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_START -> view.onStart()
                Lifecycle.Event.ON_RESUME -> view.onResume()
                Lifecycle.Event.ON_PAUSE -> view.onPause()
                Lifecycle.Event.ON_STOP -> view.onStop()
                else -> {}
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            view.onDestroy()
        }
    }

    // Actualiza la fuente del recorrido (polyline) cada vez que cambian los
    // puntos, y su capa (visible/oculta) con el ícono "ojo".
    LaunchedEffect(routeSource, routeLayer, routePoints, routeVisible) {
        val source = routeSource ?: return@LaunchedEffect
        val layer = routeLayer ?: return@LaunchedEffect
        val shouldShow = routeVisible && routePoints.size >= 2
        if (shouldShow) {
            source.setGeoJson(LineString.fromLngLats(routePoints.map { Point.fromLngLat(it.lng, it.lat) }))
        }
        layer.setProperties(PropertyFactory.visibility(if (shouldShow) Property.VISIBLE else Property.NONE))
    }

    // Círculo de precisión — se construye como un polígono real (no un
    // `circle-radius` en píxeles, que no escalaría igual que el `radius` en
    // metros que sí tenía `Circle` de Google Maps Compose). Solo tiene
    // sentido con un accuracy > 0 real (Traccar puede mandar 0 cuando el
    // dispositivo no lo reporta) — mismo chequeo que la versión Google Maps.
    LaunchedEffect(accuracySource, accuracyFillLayer, accuracyOutlineLayer, hasPosition, latitude, longitude, accuracy) {
        val source = accuracySource ?: return@LaunchedEffect
        val fillLayer = accuracyFillLayer ?: return@LaunchedEffect
        val outlineLayer = accuracyOutlineLayer ?: return@LaunchedEffect
        val shouldShow = hasPosition && accuracy > 0.0
        if (shouldShow) {
            source.setGeoJson(circlePolygon(latitude, longitude, accuracy))
        }
        val visibility = PropertyFactory.visibility(if (shouldShow) Property.VISIBLE else Property.NONE)
        fillLayer.setProperties(visibility)
        outlineLayer.setProperties(visibility)
    }

    // Botón "recentrar" (columna de íconos flotante, ver VehicleTrackingScreen)
    // — se ignora el valor inicial (0, nadie tocó nada todavía).
    LaunchedEffect(mapLibreMap, recenterTick) {
        val map = mapLibreMap ?: return@LaunchedEffect
        if (recenterTick == 0 || !hasPosition) return@LaunchedEffect
        map.animateCamera(
            CameraUpdateFactory.newCameraPosition(
                CameraPosition.Builder().target(LatLng(latitude, longitude)).zoom(ZOOM_PRIMER_FIX).build()
            )
        )
    }

    // Animación suave entre la posición anterior y la nueva — mismo criterio
    // que la versión Google Maps (24 pasos, ~16ms cada uno), actualizando a
    // mano la fuente GeoJSON del vehículo (no hay `MarkerState` acá).
    LaunchedEffect(mapLibreMap, vehicleSource, hasPosition, latitude, longitude) {
        val map = mapLibreMap ?: return@LaunchedEffect
        val source = vehicleSource ?: return@LaunchedEffect
        if (!hasPosition) return@LaunchedEffect
        val newPosition = LatLng(latitude, longitude)

        if (!hasInitializedCamera.value) {
            source.setGeoJson(Point.fromLngLat(newPosition.longitude, newPosition.latitude))
            map.moveCamera(
                CameraUpdateFactory.newCameraPosition(
                    CameraPosition.Builder().target(newPosition).zoom(ZOOM_PRIMER_FIX).build()
                )
            )
            previousPosition = newPosition
            hasInitializedCamera.value = true
            return@LaunchedEffect
        }

        val start = previousPosition ?: newPosition
        val steps = 24
        for (i in 1..steps) {
            if (isUserInteracting) break
            val fraction = i / steps.toFloat()
            val lat = lerp(start.latitude, newPosition.latitude, fraction)
            val lng = lerp(start.longitude, newPosition.longitude, fraction)
            source.setGeoJson(Point.fromLngLat(lng, lat))
            if (!isUserInteracting) {
                map.moveCamera(CameraUpdateFactory.newLatLng(LatLng(lat, lng)))
            }
            delay(16L)
        }
        previousPosition = newPosition
    }
}

@Composable
private fun ScaleBar(zoom: Float, latitude: Double, modifier: Modifier = Modifier) {
    val density = LocalDensity.current
    val maxBarWidthPx = with(density) { 90.dp.toPx() }
    val metersPerPixel = 156_543.03392 * cos(latitude * Math.PI / 180) / 2.0.pow(zoom.toDouble())
    val maxMeters = metersPerPixel * maxBarWidthPx
    val niceMeters = niceScaleValue(maxMeters)
    val barWidthDp = with(density) { (niceMeters / metersPerPixel).toFloat().dp }
    val label = if (niceMeters >= 1000) "${roundTo1Decimal(niceMeters / 1000)} km" else "${niceMeters.toInt()} m"

    Column(modifier = modifier) {
        Text(text = label, fontSize = 11.sp, color = Color(0xFF424242))
        Box(
            modifier = Modifier
                .width(barWidthDp)
                .height(3.dp)
                .background(Color(0xFF424242))
        )
    }
}

private val NICE_SCALE_VALUES = doubleArrayOf(
    1.0, 2.0, 5.0, 10.0, 20.0, 50.0, 100.0, 200.0, 500.0,
    1_000.0, 2_000.0, 5_000.0, 10_000.0, 20_000.0, 50_000.0, 100_000.0
)

private fun niceScaleValue(maxMeters: Double): Double =
    NICE_SCALE_VALUES.lastOrNull { it <= maxMeters } ?: NICE_SCALE_VALUES.first()

private fun roundTo1Decimal(value: Double): Double = (value * 10).toInt() / 10.0

private fun lerp(start: Double, end: Double, fraction: Float): Double =
    start + (end - start) * fraction

// Aproxima un círculo real de `radiusMeters` alrededor de (lat, lng) como un
// polígono de 48 lados (proyección equirectangular — suficientemente precisa
// para radios de precisión GPS, siempre <1km). Reemplaza a `Circle(radius=
// metros)` de Google Maps Compose: `circle-radius` de MapLibre es en
// píxeles de pantalla, no escala con el zoom/latitud como un radio real.
private fun circlePolygon(lat: Double, lng: Double, radiusMeters: Double, points: Int = 48): Polygon {
    val earthRadius = 6_378_137.0
    val latRad = lat * Math.PI / 180
    val coords = (0..points).map { i ->
        val angle = 2 * Math.PI * i / points
        val dx = radiusMeters * cos(angle)
        val dy = radiusMeters * sin(angle)
        val dLat = dy / earthRadius
        val dLng = dx / (earthRadius * cos(latRad))
        Point.fromLngLat(lng + dLng * 180 / Math.PI, lat + dLat * 180 / Math.PI)
    }
    return Polygon.fromLngLats(listOf(coords))
}
