package com.adt.adtclient.feature.vehiclehome.presentation

import adtclient.composeapp.generated.resources.Res
import adtclient.composeapp.generated.resources.abogado
import adtclient.composeapp.generated.resources.call
import adtclient.composeapp.generated.resources.guaranteed
import adtclient.composeapp.generated.resources.transport
import adtclient.composeapp.generated.resources.whatsapp
import adtclient.composeapp.generated.resources.wrench
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.adt.adtclient.core.platform.PlatformActions
import com.adt.adtclient.core.ui.UiState
import com.adt.adtclient.core.ui.components.ErrorFullScreen
import com.adt.adtclient.core.ui.components.ShimmerBox
import com.adt.adtclient.core.ui.theme.GradientEnd
import com.adt.adtclient.core.ui.theme.GradientStart
import com.adt.adtclient.core.ui.theme.NeutralGray200
import com.adt.adtclient.core.ui.theme.NeutralGray600
import com.adt.adtclient.core.ui.theme.NeutralGray900
import com.adt.adtclient.core.ui.theme.NeutralWhite
import com.adt.adtclient.core.ui.theme.PurpleAccent
import com.adt.adtclient.core.ui.theme.PurpleLight
import com.adt.adtclient.core.ui.theme.WhatsAppGreen
import com.adt.adtclient.domain.model.CasoReal
import com.adt.adtclient.domain.model.Recomendacion
import com.adt.adtclient.domain.model.Servicio
import com.adt.adtclient.domain.model.TipoServicio
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource

/**
 * Módulo "Beneficios" (spec 3.13) — pantallas NUEVAS (feature/vehiclehome).
 * Header propio (`BackHeader`, solo flecha de volver — pedido explícito del
 * usuario, 2026-08-23: estas son pantallas de detalle a las que se entra
 * desde "Mi Vehículo", que ya tiene su propio `AppHeader`, así que no
 * repiten avatar/nombre/notificaciones). Reusa `ServiciosRepository`
 * (`domain/repository/ServiciosRepository.kt` — implementación local con
 * los 3 servicios fijos, TODO backend real) y `PlatformActions.openWhatsApp`
 * (extendido con mensaje prellenado para este módulo).
 */
private fun iconoParaTipo(tipo: TipoServicio): DrawableResource = when (tipo) {
    TipoServicio.ABOGADOS -> Res.drawable.guaranteed
    TipoServicio.GRUA -> Res.drawable.transport
    TipoServicio.AUXILIO_MECANICO -> Res.drawable.wrench
}

// Aspect ratio real de abogado.png (1822×863) — imagen ya terminada (título,
// texto y gráfico incluidos), mismo criterio que las otras imágenes
// "horneadas" de este proyecto (home_mi_vehiculo.png, etc.): se muestra tal
// cual, sin superponer texto real encima.
private const val SERVICIO_IMAGEN_ASPECT = 1822f / 863f

/**
 * Imagen local ya lista para cada servicio (spec 2026-08-24: las cards de
 * "Beneficios" ahora tienen la capacidad de recibir una imagen propia en vez
 * de ícono+nombre+descripción). Solo "Abogados" tiene una imagen real por
 * ahora (`abogado.png`, provista directamente); Grúa/Auxilio mecánico caen a
 * un degradado de marca sin ícono hasta que tengan la suya — no se inventa
 * contenido para rellenar el espacio.
 */
private fun imagenLocalParaServicio(servicio: Servicio): DrawableResource? = when (servicio.id) {
    "abogados" -> Res.drawable.abogado
    else -> null
}

@Composable
fun ServicesListScreen(
    uiState: UiState<List<Servicio>>,
    platformActions: PlatformActions,
    onBack: () -> Unit,
    onServicioClick: (Servicio) -> Unit,
    onRetry: () -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        BackHeader(onBack = onBack)

        when (uiState) {
            is UiState.Error -> ErrorFullScreen(message = uiState.message, onRetry = onRetry)
            is UiState.Loading, is UiState.Idle -> ServiciosSkeleton()
            is UiState.Success -> {
                Column(
                    modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text("Beneficios", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = NeutralGray900)
                    Text(
                        "Servicios de terceros para ayudarte cuando los necesites.",
                        style = MaterialTheme.typography.bodySmall,
                        color = NeutralGray600
                    )

                    uiState.data.forEach { servicio ->
                        ServicioCard(
                            servicio = servicio,
                            onClick = { onServicioClick(servicio) },
                            onWhatsAppClick = {
                                platformActions.openWhatsApp(servicio.whatsappNumero, servicio.whatsappMensaje) {
                                    platformActions.openDialer(servicio.telefonoEmergencia)
                                }
                            }
                        )
                    }

                    Column(modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(PurpleLight).padding(16.dp)) {
                        Text("¿WhatsApp no es viable?", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, color = NeutralGray900)
                        Text("Llama directo a cualquiera de estos servicios:", style = MaterialTheme.typography.bodySmall, color = NeutralGray600)
                        Spacer(Modifier.height(8.dp))
                        uiState.data.forEach { servicio ->
                            Row(
                                modifier = Modifier.fillMaxWidth().clickable { platformActions.openDialer(servicio.telefonoEmergencia) }.padding(vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Image(painter = painterResource(Res.drawable.call), contentDescription = null, modifier = Modifier.size(18.dp), colorFilter = ColorFilter.tint(PurpleAccent))
                                Spacer(Modifier.width(8.dp))
                                Text("${servicio.nombre}: ${servicio.telefonoEmergencia}", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold, color = PurpleAccent, modifier = Modifier.weight(1f))
                            }
                        }
                    }
                    Spacer(Modifier.height(16.dp))
                }
            }
        }
    }
}

/**
 * Card de servicio (rediseñada 2026-08-24): más grande, pensada para mostrar
 * una imagen propia del servicio — se quitó el ícono, el nombre y la
 * descripción, solo queda la imagen (o un degradado de marca si el servicio
 * todavía no tiene una) y el botón de WhatsApp.
 */
@Composable
private fun ServicioCard(servicio: Servicio, onClick: () -> Unit, onWhatsAppClick: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(NeutralWhite)
            .border(width = 1.dp, color = NeutralGray200, shape = RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
    ) {
        val imagenLocal = imagenLocalParaServicio(servicio)
        if (imagenLocal != null) {
            Image(
                painter = painterResource(imagenLocal),
                contentDescription = servicio.nombre,
                modifier = Modifier.fillMaxWidth().aspectRatio(SERVICIO_IMAGEN_ASPECT),
                contentScale = ContentScale.Crop
            )
        } else {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(SERVICIO_IMAGEN_ASPECT)
                    .background(Brush.linearGradient(listOf(GradientStart, GradientEnd)))
            )
        }

        // Botón de WhatsApp — clickable propio, independiente del clickable de
        // la card (mismo patrón ya usado en CreditCard: el toque en un hijo
        // interactivo no dispara también el click del contenedor).
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(bottomStart = 18.dp, bottomEnd = 18.dp))
                .background(WhatsAppGreen)
                .clickable(onClick = onWhatsAppClick)
                .padding(vertical = 14.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(painter = painterResource(Res.drawable.whatsapp), contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text("Escribir por WhatsApp", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, color = NeutralWhite)
        }
    }
}

@Composable
private fun ServiciosSkeleton() {
    Column(modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Spacer(Modifier.height(20.dp))
        repeat(3) { ShimmerBox(modifier = Modifier.fillMaxWidth(), height = 120.dp, shape = RoundedCornerShape(18.dp)) }
    }
}

@Composable
fun ServiceDetailScreen(
    servicio: Servicio,
    platformActions: PlatformActions,
    onBack: () -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        BackHeader(onBack = onBack)

        Column(
            modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            if (servicio.imagenes.isNotEmpty()) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(servicio.imagenes) { url ->
                        AsyncImage(
                            model = url,
                            contentDescription = servicio.nombre,
                            modifier = Modifier.width(260.dp).height(170.dp).clip(RoundedCornerShape(18.dp)),
                            contentScale = ContentScale.Crop
                        )
                    }
                }
            } else {
                // Sin `imagenes` reales todavía (no hay backend, ver
                // ServiciosRepositoryImpl) — ícono grande como placeholder en
                // vez de inventar URLs de imagen falsas.
                Box(
                    modifier = Modifier.fillMaxWidth().height(170.dp).clip(RoundedCornerShape(18.dp)).background(PurpleLight),
                    contentAlignment = Alignment.Center
                ) {
                    Image(painter = painterResource(iconoParaTipo(servicio.tipo)), contentDescription = null, modifier = Modifier.size(56.dp), colorFilter = ColorFilter.tint(PurpleAccent))
                }
            }

            Column {
                Text(servicio.nombre, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = NeutralGray900)
                Spacer(Modifier.height(6.dp))
                Text(servicio.descripcionLarga, style = MaterialTheme.typography.bodyMedium, color = NeutralGray600)
            }

            Button(
                onClick = {
                    platformActions.openWhatsApp(servicio.whatsappNumero, servicio.whatsappMensaje) {
                        platformActions.openDialer(servicio.telefonoEmergencia)
                    }
                },
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = WhatsAppGreen)
            ) {
                Image(painter = painterResource(Res.drawable.whatsapp), contentDescription = null, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(8.dp))
                Text("Solicitar por WhatsApp", fontWeight = FontWeight.Bold, color = NeutralWhite)
            }

            if (servicio.recomendaciones.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("¿Qué hacer si...?", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = NeutralGray900)
                    servicio.recomendaciones.forEach { rec -> RecomendacionRow(rec) }
                }
            }

            if (servicio.casosReales.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Casos reales", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = NeutralGray900)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(servicio.casosReales) { caso -> CasoRealCard(caso) }
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun RecomendacionRow(recomendacion: Recomendacion) {
    Row(
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(NeutralWhite).border(1.dp, NeutralGray200, RoundedCornerShape(14.dp)).padding(14.dp)
    ) {
        Text(recomendacion.icono, style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.width(12.dp))
        Column {
            Text(recomendacion.titulo, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, color = NeutralGray900)
            Spacer(Modifier.height(2.dp))
            Text(recomendacion.texto, style = MaterialTheme.typography.bodySmall, color = NeutralGray600)
        }
    }
}

@Composable
private fun CasoRealCard(caso: CasoReal) {
    Column(
        modifier = Modifier
            .width(220.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(NeutralWhite)
            .border(1.dp, NeutralGray200, RoundedCornerShape(16.dp))
            .padding(14.dp)
    ) {
        if (caso.imagenUrl != null) {
            AsyncImage(
                model = caso.imagenUrl,
                contentDescription = null,
                modifier = Modifier.fillMaxWidth().height(100.dp).clip(RoundedCornerShape(12.dp)),
                contentScale = ContentScale.Crop
            )
            Spacer(Modifier.height(10.dp))
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(modifier = Modifier.size(30.dp).clip(CircleShape).background(PurpleLight), contentAlignment = Alignment.Center) {
                Text(caso.nombre.take(1).uppercase(), style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = PurpleAccent)
            }
            Spacer(Modifier.width(8.dp))
            Column {
                Text(caso.nombre, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold, color = NeutralGray900)
                Text(caso.distrito, style = MaterialTheme.typography.labelSmall, color = NeutralGray600)
            }
        }
        Spacer(Modifier.height(8.dp))
        Text("\"${caso.texto}\"", style = MaterialTheme.typography.bodySmall, fontStyle = FontStyle.Italic, color = NeutralGray600)
    }
}
