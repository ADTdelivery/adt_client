package com.adt.adtclient.feature.vehiclehome.presentation

import adtclient.composeapp.generated.resources.Res
import adtclient.composeapp.generated.resources.abogado
import adtclient.composeapp.generated.resources.mecanico
import adtclient.composeapp.generated.resources.salud
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.adt.adtclient.core.ui.UiState
import com.adt.adtclient.core.ui.components.ErrorFullScreen
import com.adt.adtclient.core.ui.components.ShimmerBox
import com.adt.adtclient.core.ui.theme.NeutralGray200
import com.adt.adtclient.core.ui.theme.NeutralGray600
import com.adt.adtclient.core.ui.theme.NeutralGray900
import com.adt.adtclient.core.ui.theme.NeutralWhite
import com.adt.adtclient.core.ui.theme.PurpleAccent
import com.adt.adtclient.core.ui.theme.PurpleLight
import com.adt.adtclient.domain.model.Beneficio
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource

/**
 * Módulo "Beneficios" (spec 2026-08-24, "GestiMoto — Módulo de Beneficios")
 * — reemplaza a la entrega anterior de esta misma sesión (`ServicesListScreen`
 * /`ServiceDetailScreen`, modelo `Servicio`), que queda orphaned (mismo
 * criterio de siempre: no se borra, solo deja de estar conectada). Header
 * propio (`BackHeader`, sin avatar/nombre/notificaciones — mismo criterio ya
 * establecido para esta sección). Reusa `BeneficiosRepository`/
 * `BeneficiosViewModel` (capa de datos ya existente) y `PlatformActions
 * .openWhatsApp` (ya extendido con mensaje prellenado, ver [[vehiclehome_beneficios]]).
 */
internal fun localDrawableParaImagen(url: String): DrawableResource? = when (url) {
    "local:abogado" -> Res.drawable.abogado
    "local:mecanico" -> Res.drawable.mecanico
    "local:salud" -> Res.drawable.salud
    else -> null
}

/**
 * Imagen de un beneficio (portada de card, ítem de la galería, etc.) — si la
 * URL es un marcador "local:" (ver `BeneficiosRepositoryImpl`, todavía sin
 * backend real) usa el drawable embebido; si no, carga progresivamente vía
 * Coil (`AsyncImage`, ya soporta placeholder mientras carga — el fondo
 * `NeutralGray200` queda visible hasta que la imagen real esté lista).
 */
@Composable
internal fun BeneficioImagen(url: String, contentDescription: String?, modifier: Modifier = Modifier, contentScale: ContentScale = ContentScale.Crop) {
    val local = localDrawableParaImagen(url)
    Box(modifier = modifier.background(NeutralGray200)) {
        if (local != null) {
            Image(painter = painterResource(local), contentDescription = contentDescription, modifier = Modifier.fillMaxSize(), contentScale = contentScale)
        } else {
            AsyncImage(model = url, contentDescription = contentDescription, modifier = Modifier.fillMaxSize(), contentScale = contentScale)
        }
    }
}

@Composable
fun BenefitsHubScreen(
    uiState: UiState<List<Beneficio>>,
    categoriaSeleccionada: String,
    onCategoriaSelected: (String) -> Unit,
    onBack: () -> Unit,
    onBeneficioClick: (Beneficio) -> Unit,
    onRetry: () -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        BackHeader(onBack = onBack)

        when (uiState) {
            is UiState.Error -> ErrorFullScreen(message = uiState.message, onRetry = onRetry)
            is UiState.Loading, is UiState.Idle -> BenefitsHubSkeleton()
            is UiState.Success -> {
                val categorias = listOf(CATEGORIA_TODOS) + uiState.data.map { it.categoria }.distinct()
                val beneficiosFiltrados = if (categoriaSeleccionada == CATEGORIA_TODOS) {
                    uiState.data
                } else {
                    uiState.data.filter { it.categoria == categoriaSeleccionada }
                }

                Column(modifier = Modifier.fillMaxSize()) {
                    Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
                        Text("Beneficios", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = NeutralGray900)
                        Text(
                            "Todo lo que tienes disponible, en un solo lugar.",
                            style = MaterialTheme.typography.bodySmall,
                            color = NeutralGray600
                        )
                    }
                    Spacer(Modifier.height(12.dp))
                    CategoryFilterChips(
                        categorias = categorias,
                        seleccionada = categoriaSeleccionada,
                        onSelected = onCategoriaSelected
                    )
                    Spacer(Modifier.height(6.dp))

                    Column(
                        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Spacer(Modifier.height(2.dp))
                        if (beneficiosFiltrados.isEmpty()) {
                            Text("No hay beneficios en esta categoría todavía.", style = MaterialTheme.typography.bodySmall, color = NeutralGray600)
                        } else {
                            beneficiosFiltrados.forEach { beneficio ->
                                BenefitCard(beneficio = beneficio, onClick = { onBeneficioClick(beneficio) })
                            }
                        }
                        Spacer(Modifier.height(16.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun CategoryFilterChips(categorias: List<String>, seleccionada: String, onSelected: (String) -> Unit) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(categorias) { categoria ->
            val activo = categoria == seleccionada
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .background(if (activo) PurpleAccent else NeutralGray200)
                    .clickable { onSelected(categoria) }
                    .padding(horizontal = 16.dp, vertical = 9.dp)
            ) {
                Text(
                    categoria.replaceFirstChar { it.uppercase() },
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = if (activo) NeutralWhite else NeutralGray600
                )
            }
        }
    }
}

/**
 * Card de beneficio (spec 3.1) — la imagen es el elemento protagonista, no
 * un ícono chico: ocupa el ancho completo, altura considerable (150dp),
 * esquinas redondeadas solo arriba (matchea el clip general de la card).
 * Toda la card es tappable; "Ver detalle" con chevron refuerza la acción
 * esperada sin ser el único blanco de toque.
 */
@Composable
private fun BenefitCard(beneficio: Beneficio, onClick: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(NeutralWhite)
            .border(width = 1.dp, color = NeutralGray200, shape = RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
    ) {
        BeneficioImagen(
            url = beneficio.imagenCard,
            contentDescription = beneficio.titulo,
            modifier = Modifier.fillMaxWidth().height(150.dp)
        )

        Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
            Box(modifier = Modifier.clip(RoundedCornerShape(20.dp)).background(PurpleLight).padding(horizontal = 8.dp, vertical = 3.dp)) {
                Text(beneficio.proveedor.nombre, style = MaterialTheme.typography.labelSmall, color = PurpleAccent, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(8.dp))
            Text(beneficio.titulo, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = NeutralGray900)
            Spacer(Modifier.height(4.dp))
            Text(beneficio.descripcionCorta, style = MaterialTheme.typography.bodySmall, color = NeutralGray600, maxLines = 2)
            Spacer(Modifier.height(12.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Ver detalle", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, color = PurpleAccent, modifier = Modifier.weight(1f))
                Text("›", style = MaterialTheme.typography.titleMedium, color = PurpleAccent, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun BenefitsHubSkeleton() {
    Column(modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Spacer(Modifier.height(20.dp))
        repeat(3) { ShimmerBox(modifier = Modifier.fillMaxWidth(), height = 260.dp, shape = RoundedCornerShape(18.dp)) }
    }
}
