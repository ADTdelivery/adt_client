package com.adt.adtclient.feature.incidentreport.presentation

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.PullToRefreshDefaults
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.adt.adtclient.core.platform.PlatformActions
import com.adt.adtclient.core.ui.components.EmptyStateView
import com.adt.adtclient.core.ui.theme.Brand100
import com.adt.adtclient.core.ui.theme.Brand700
import com.adt.adtclient.core.ui.theme.Brand900
import com.adt.adtclient.core.ui.theme.ErrorDark
import com.adt.adtclient.core.ui.theme.NeutralGray100
import com.adt.adtclient.core.ui.theme.NeutralGray500
import com.adt.adtclient.core.ui.theme.NeutralGray900
import com.adt.adtclient.core.ui.theme.NeutralWhite
import com.adt.adtclient.domain.model.incidentreport.EstadoReporte
import com.adt.adtclient.domain.model.incidentreport.ReporteResumen
import org.koin.compose.koinInject

/**
 * Pantalla de entrada del flujo: CTA "Reportar incidente" + feed público de
 * reportes del sistema (`GET /reportes` y `GET /reportes/cercanos`,
 * api-referencia-servicios.md). Reemplaza la vieja cola local "Mis reportes"
 * (sacada por decisión del usuario: mostraba reportes como "pendientes" aun
 * después de subirse bien) — esto viene del servidor y no tiene ese problema
 * porque no hay estado local que se pueda desincronizar. Sin datos
 * personales, ver [ReporteResumen].
 *
 * Tres modos ([FeedModo]): "Todos"/"Cerca de mí" comparten la lista
 * scrolleable de tarjetas (tocar una navega a [ReporteDetalleScreen], pantalla
 * completa); "Mapa" reemplaza la lista por [ReportesMapaContent] (Android
 * únicamente — ver esa nota) y tocar un pin abre [ReporteDetalleBottomSheet]
 * en vez de navegar, a pedido explícito del usuario. El header/CTA y la fila
 * de filtros quedan fuera de cualquiera de los dos (ni la lista ni el mapa
 * deben scrollearlos) — antes vivían como `item{}` de un único `LazyColumn`;
 * eso dejó de funcionar en cuanto el mapa necesitó ser un hermano de altura
 * fija en vez de un ítem más de una lista que scrollea.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IncidentReportListScreen(
    viewModel: IncidentReportsFeedViewModel,
    onCreateReport: () -> Unit,
    onReporteClick: (ReporteResumen, categoriaNombre: String?) -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var reporteParaSheet by remember { mutableStateOf<ReporteResumen?>(null) }

    Column(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxWidth().statusBarsPadding().padding(horizontal = 16.dp, vertical = 12.dp)) {
            Text(
                text = "Reportes de seguridad",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = Brand900
            )
            Spacer(Modifier.height(16.dp))
            // Rojo (ErrorDark, el mismo semántico de "alerta" que ya usa el
            // resto de la app, no un rojo suelto) + el Lottie de sirena en
            // loop — a pedido explícito del usuario, para que la tarjeta
            // llame la atención y de verdad invite a reportar.
            Card(
                modifier = Modifier.fillMaxWidth().clickable(onClick = onCreateReport),
                shape = androidx.compose.foundation.shape.RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = ErrorDark),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 14.dp, horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(modifier = Modifier.size(56.dp)) {
                        // Loop infinito acá quemaba CPU/GPU todo el tiempo que
                        // esta pantalla queda abierta (el usuario puede
                        // quedarse navegando "Todos"/"Mapa" un buen rato, a
                        // diferencia de la de envío, que dura segundos) —
                        // suficiente con unas vueltas para llamar la atención
                        // al entrar, después se queda quieta en el último frame.
                        LottieAsset(fileName = "sos_alert.json", modifier = Modifier.fillMaxSize(), iterations = 10)
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Reportar incidente", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = NeutralWhite)
                        Text("Ubicación, evidencia y datos de contacto", style = MaterialTheme.typography.bodySmall, color = NeutralWhite.copy(alpha = 0.85f))
                    }
                    Text("›", style = MaterialTheme.typography.headlineSmall, color = NeutralWhite)
                }
            }
        }

        Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
            Text("Reportes de la comunidad", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = NeutralGray900)
            Spacer(Modifier.height(4.dp))
            Text(
                "Todos los reportes del sistema, sin datos personales",
                style = MaterialTheme.typography.bodySmall,
                color = NeutralGray500
            )
            Spacer(Modifier.height(10.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = state.modo == FeedModo.TODOS,
                    onClick = { viewModel.setModo(FeedModo.TODOS) },
                    label = { Text("Todos") },
                    colors = FilterChipDefaults.filterChipColors(selectedContainerColor = Brand100, selectedLabelColor = Brand900)
                )
                FilterChip(
                    selected = state.modo == FeedModo.CERCA_DE_MI,
                    onClick = { viewModel.setModo(FeedModo.CERCA_DE_MI) },
                    label = { Text("Cerca de mí") },
                    colors = FilterChipDefaults.filterChipColors(selectedContainerColor = Brand100, selectedLabelColor = Brand900)
                )
                FilterChip(
                    selected = state.modo == FeedModo.MAPA,
                    onClick = { viewModel.setModo(FeedModo.MAPA) },
                    label = { Text("Mapa") },
                    colors = FilterChipDefaults.filterChipColors(selectedContainerColor = Brand100, selectedLabelColor = Brand900)
                )
            }

            if (state.modo == FeedModo.CERCA_DE_MI) {
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(5.0, 10.0, 20.0, 50.0).forEach { km ->
                        FilterChip(
                            selected = state.radioKm == km,
                            onClick = { viewModel.setRadioKm(km) },
                            label = { Text("${km.toInt()} km") },
                            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = Brand100, selectedLabelColor = Brand900)
                        )
                    }
                }
            }

            Spacer(Modifier.height(10.dp))
            EstadoFiltroRow(seleccionado = state.estadoFiltro, onSeleccionar = viewModel::setEstadoFiltro)
            Spacer(Modifier.height(4.dp))
        }

        if (state.modo == FeedModo.MAPA) {
            ReportesMapaContent(
                reportes = state.reportes,
                categoriasPorId = state.categoriasPorId,
                onReporteClick = { reporte, _ -> reporteParaSheet = reporte },
                modifier = Modifier.weight(1f).fillMaxWidth()
            )
        } else {
            ReportesListaContent(
                viewModel = viewModel,
                state = state,
                onReporteClick = onReporteClick,
                modifier = Modifier.weight(1f).fillMaxWidth()
            )
        }
    }

    reporteParaSheet?.let { reporte ->
        val platformActions = koinInject<PlatformActions>()
        ReporteDetalleBottomSheet(
            reporte = reporte,
            categoriaNombre = state.categoriasPorId[reporte.categoriaId],
            platformActions = platformActions,
            onDismiss = { reporteParaSheet = null }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ReportesListaContent(
    viewModel: IncidentReportsFeedViewModel,
    state: FeedUiState,
    onReporteClick: (ReporteResumen, categoriaNombre: String?) -> Unit,
    modifier: Modifier = Modifier
) {
    val listState = rememberLazyListState()
    val pullRefreshState = rememberPullToRefreshState()

    val isNearEnd by remember {
        derivedStateOf {
            val lastVisible = listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
            val total = listState.layoutInfo.totalItemsCount
            total > 0 && lastVisible >= total - 4
        }
    }
    LaunchedEffect(isNearEnd) { if (isNearEnd) viewModel.loadNextPage() }

    // El pull-to-refresh dispara el mismo reinicio que "Reintentar" (secc. de
    // errores más abajo) — misma acción, dos gatillos. Solo cuenta como
    // "refrescando" cuando ya hay una lista visible: la primera carga usa el
    // spinner grande de más abajo, no el indicador de swipe.
    val isRefreshing = state.isLoading && state.reportes.isNotEmpty()

    PullToRefreshBox(
        isRefreshing = isRefreshing,
        onRefresh = viewModel::retry,
        state = pullRefreshState,
        modifier = modifier,
        indicator = {
            PullToRefreshDefaults.Indicator(
                state = pullRefreshState,
                isRefreshing = isRefreshing,
                color = Brand700,
                modifier = Modifier.align(Alignment.TopCenter)
            )
        }
    ) {
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 88.dp)
        ) {
            when {
                state.isLoading && state.reportes.isEmpty() -> item {
                    Row(modifier = Modifier.fillMaxWidth().padding(32.dp), horizontalArrangement = Arrangement.Center) {
                        CircularProgressIndicator(color = Brand700)
                    }
                }

                state.error != null && state.reportes.isEmpty() -> item {
                    Column(modifier = Modifier.fillMaxWidth().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(state.error ?: "", style = MaterialTheme.typography.bodyMedium, color = NeutralGray500)
                        Spacer(Modifier.height(8.dp))
                        TextButton(onClick = viewModel::retry) { Text("Reintentar") }
                    }
                }

                state.reportes.isEmpty() -> item {
                    EmptyStateView(
                        icon = "🛡️",
                        title = "Todavía no hay reportes",
                        subtitle = if (state.modo == FeedModo.CERCA_DE_MI) "No encontramos reportes en este radio." else "Cuando alguien reporte un incidente, va a aparecer acá.",
                        modifier = Modifier.fillMaxWidth().padding(top = 24.dp)
                    )
                }

                else -> {
                    itemsIndexed(state.reportes, key = { _, item -> item.id }) { _, reporte ->
                        Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp)) {
                            val categoriaNombre = state.categoriasPorId[reporte.categoriaId]
                            ReporteResumenCard(
                                reporte = reporte,
                                categoriaNombre = categoriaNombre,
                                onClick = { onReporteClick(reporte, categoriaNombre) }
                            )
                        }
                    }
                    if (state.isLoadingMore) {
                        item {
                            Row(modifier = Modifier.fillMaxWidth().padding(16.dp), horizontalArrangement = Arrangement.Center) {
                                CircularProgressIndicator(modifier = Modifier.padding(4.dp), color = Brand700)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EstadoFiltroRow(seleccionado: EstadoReporte?, onSeleccionar: (EstadoReporte?) -> Unit) {
    val opciones = listOf(
        null to "Todos",
        EstadoReporte.PENDIENTE to "Pendiente",
        EstadoReporte.ASIGNADO to "Asignado",
        EstadoReporte.EN_ATENCION to "En atención",
        EstadoReporte.RESUELTO to "Resuelto"
    )
    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(opciones) { (estado, label) ->
            FilterChip(
                selected = seleccionado == estado,
                onClick = { onSeleccionar(estado) },
                label = { Text(label) }
            )
        }
    }
}

@Composable
private fun ReporteResumenCard(reporte: ReporteResumen, categoriaNombre: String?, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        shape = androidx.compose.foundation.shape.RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = NeutralWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = categoriaNombre ?: "Reporte",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = NeutralGray900,
                    modifier = Modifier.weight(1f)
                )
                val estadoColores = reporte.estado.colors()
                StatusPill(reporte.estado.label(), estadoColores.background, estadoColores.foreground)
            }

            Spacer(Modifier.height(6.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                val prioridadColores = reporte.prioridad.colors()
                StatusPill(reporte.prioridad.label(), prioridadColores.background, prioridadColores.foreground)
                reporte.distanciaKm?.let { km ->
                    Spacer(Modifier.width(6.dp))
                    StatusPill(formatDistancia(km), NeutralGray100, NeutralGray500)
                }
                if (reporte.multimedia.isNotEmpty()) {
                    Spacer(Modifier.width(6.dp))
                    StatusPill("${reporte.multimedia.size} 📎", NeutralGray100, NeutralGray500)
                }
            }

            Spacer(Modifier.height(8.dp))

            Text(
                text = reporte.ubicacionLegible ?: "Ubicación en revisión",
                style = MaterialTheme.typography.bodySmall,
                color = NeutralGray900
            )

            Spacer(Modifier.height(4.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(reporte.codigoSeguimiento, style = MaterialTheme.typography.labelSmall, color = NeutralGray500)
                Text(formatRelativeTime(reporte.fechaCreacionIso), style = MaterialTheme.typography.labelSmall, color = NeutralGray500)
            }
        }
    }
}

internal fun formatDistancia(km: Double): String =
    if (km < 1.0) "${(km * 1000).toInt()} m" else "${(km * 10).toInt() / 10.0} km"
