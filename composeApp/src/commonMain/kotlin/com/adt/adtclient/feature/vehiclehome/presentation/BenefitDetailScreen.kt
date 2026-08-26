package com.adt.adtclient.feature.vehiclehome.presentation

import adtclient.composeapp.generated.resources.Res
import adtclient.composeapp.generated.resources.left_arrow
import adtclient.composeapp.generated.resources.whatsapp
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.adt.adtclient.core.platform.PlatformActions
import com.adt.adtclient.core.ui.theme.NeutralBlack
import com.adt.adtclient.core.ui.theme.NeutralGray200
import com.adt.adtclient.core.ui.theme.NeutralGray600
import com.adt.adtclient.core.ui.theme.NeutralGray900
import com.adt.adtclient.core.ui.theme.NeutralWhite
import com.adt.adtclient.core.ui.theme.PurpleAccent
import com.adt.adtclient.core.ui.theme.PurpleLight
import com.adt.adtclient.core.ui.theme.WhatsAppGreen
import com.adt.adtclient.domain.model.Beneficio
import com.adt.adtclient.domain.model.CoberturaBeneficio
import com.adt.adtclient.domain.model.MediaBeneficio
import com.adt.adtclient.domain.model.RecomendacionBeneficio
import com.adt.adtclient.domain.model.StaffBeneficio
import com.adt.adtclient.domain.model.TipoMediaBeneficio
import org.jetbrains.compose.resources.painterResource

/**
 * Detalle de un beneficio (spec 3.2) — orden de secciones intencional:
 * header → [MediaGallery] (lo más esencial, va primero) → tag+descripción →
 * [StaffContactList] (si tiene) → [BenefitCoverageList] → [BenefitRecommendationsList].
 */
@Composable
fun BenefitDetailScreen(
    beneficio: Beneficio,
    platformActions: PlatformActions,
    onBack: () -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        DetailHeader(
            titulo = beneficio.titulo,
            onBack = onBack,
            onShare = {
                platformActions.shareText("${beneficio.titulo} — ${beneficio.descripcionCorta}")
            }
        )

        Column(
            modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            MediaGallery(multimedia = beneficio.multimedia)

            Column {
                Box(modifier = Modifier.clip(RoundedCornerShape(20.dp)).background(PurpleLight).padding(horizontal = 8.dp, vertical = 3.dp)) {
                    Text(beneficio.proveedor.nombre, style = MaterialTheme.typography.labelSmall, color = PurpleAccent, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.height(8.dp))
                Text(beneficio.descripcionCorta, style = MaterialTheme.typography.bodyMedium, color = NeutralGray600)
            }

            if (beneficio.staff.isNotEmpty()) {
                StaffContactList(staff = beneficio.staff, categoria = beneficio.categoria, tituloBeneficio = beneficio.titulo, platformActions = platformActions)
            }

            if (beneficio.cubre.isNotEmpty()) {
                BenefitCoverageList(items = beneficio.cubre)
            }

            if (beneficio.recomendaciones.isNotEmpty()) {
                BenefitRecommendationsList(items = beneficio.recomendaciones)
            }

            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun DetailHeader(titulo: String, onBack: () -> Unit, onShare: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().statusBarsPadding().padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier.size(40.dp).clip(CircleShape).background(NeutralGray200).clickable(onClick = onBack),
            contentAlignment = Alignment.Center
        ) {
            Image(painter = painterResource(Res.drawable.left_arrow), contentDescription = "Volver", modifier = Modifier.size(20.dp))
        }
        Spacer(Modifier.width(10.dp))
        Text(
            titulo,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = NeutralGray900,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        Spacer(Modifier.width(10.dp))
        Box(
            modifier = Modifier.size(40.dp).clip(CircleShape).background(NeutralGray200).clickable(onClick = onShare),
            contentAlignment = Alignment.Center
        ) {
            // Sin asset de "compartir" en el proyecto — glyph de texto, mismo
            // criterio ya usado en el resto de la app cuando falta un ícono.
            Text("↗", style = MaterialTheme.typography.titleMedium, color = NeutralGray900, fontWeight = FontWeight.Bold)
        }
    }
}

/**
 * Galería multimedia (spec 3.2, sección más esencial — va primero). Hero
 * grande swipeable con `HorizontalPager` (mismo patrón que `PromoCarousel`),
 * ícono de play superpuesto si el ítem es video, indicador de progreso tipo
 * "stories" (barras finas, no dots).
 */
@Composable
private fun MediaGallery(multimedia: List<MediaBeneficio>) {
    if (multimedia.isEmpty()) return
    val pagerState = rememberPagerState(pageCount = { multimedia.size })

    Column {
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxWidth().height(190.dp).clip(RoundedCornerShape(18.dp))
        ) { page ->
            val item = multimedia[page]
            Box(modifier = Modifier.fillMaxSize()) {
                BeneficioImagen(url = item.url, contentDescription = null, modifier = Modifier.fillMaxSize())
                if (item.tipo == TipoMediaBeneficio.VIDEO) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Box(
                            modifier = Modifier.size(56.dp).clip(CircleShape).background(NeutralBlack.copy(alpha = 0.5f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("▶", color = NeutralWhite, fontSize = 22.sp)
                        }
                    }
                }
            }
        }

        if (multimedia.size > 1) {
            Spacer(Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                multimedia.indices.forEach { index ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(3.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(if (index <= pagerState.currentPage) PurpleAccent else NeutralGray200)
                    )
                }
            }
        }
    }
}

private fun palabraContactoParaCategoria(categoria: String): String = when (categoria) {
    "legal" -> "abogado"
    "vial" -> "técnico"
    else -> "proveedor"
}

/** "Elige un [abogado/proveedor/técnico]" — lista de contactos, cada uno con su propio WhatsApp (spec 3.2). */
@Composable
private fun StaffContactList(staff: List<StaffBeneficio>, categoria: String, tituloBeneficio: String, platformActions: PlatformActions) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("Elige un ${palabraContactoParaCategoria(categoria)}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = NeutralGray900)
        staff.forEach { persona -> StaffRow(persona = persona, tituloBeneficio = tituloBeneficio, platformActions = platformActions) }
    }
}

@Composable
private fun StaffRow(persona: StaffBeneficio, tituloBeneficio: String, platformActions: PlatformActions) {
    Row(
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(NeutralWhite).border(1.dp, NeutralGray200, RoundedCornerShape(14.dp)).padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(modifier = Modifier.size(44.dp).clip(CircleShape).background(PurpleLight), contentAlignment = Alignment.Center) {
            if (persona.avatarUrl != null) {
                AsyncImage(model = persona.avatarUrl, contentDescription = persona.nombre, modifier = Modifier.fillMaxSize().clip(CircleShape))
            } else {
                Text(persona.nombre.take(1).uppercase(), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = PurpleAccent)
            }
        }
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(persona.nombre, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, color = NeutralGray900)
            Text(persona.especialidad, style = MaterialTheme.typography.labelSmall, color = NeutralGray600)
        }
        Box(
            modifier = Modifier
                .size(42.dp)
                .clip(CircleShape)
                .background(WhatsAppGreen)
                .clickable {
                    platformActions.openWhatsApp(persona.whatsapp, "Hola ${persona.nombre}, te contacto por el beneficio \"$tituloBeneficio\".") {
                        platformActions.openDialer(persona.whatsapp)
                    }
                },
            contentAlignment = Alignment.Center
        ) {
            Image(painter = painterResource(Res.drawable.whatsapp), contentDescription = "WhatsApp con ${persona.nombre}", modifier = Modifier.size(20.dp))
        }
    }

}

/** "Cubre" — spec 3.2. */
@Composable
private fun BenefitCoverageList(items: List<CoberturaBeneficio>) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("Cubre", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = NeutralGray900)
        items.forEach { item ->
            Row(
                modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(NeutralWhite).border(1.dp, NeutralGray200, RoundedCornerShape(14.dp)).padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(item.icono, style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.width(12.dp))
                Text(item.texto, style = MaterialTheme.typography.bodyMedium, color = NeutralGray900)
            }
        }
    }
}

/** "¿Qué hacer si...?" — spec 3.2. */
@Composable
private fun BenefitRecommendationsList(items: List<RecomendacionBeneficio>) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("¿Qué hacer si...?", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = NeutralGray900)
        items.forEach { rec ->
            Row(
                modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(NeutralWhite).border(1.dp, NeutralGray200, RoundedCornerShape(14.dp)).padding(14.dp)
            ) {
                Text(rec.icono, style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.width(12.dp))
                Column {
                    Text(rec.titulo, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, color = NeutralGray900)
                    Spacer(Modifier.height(2.dp))
                    Text(rec.texto, style = MaterialTheme.typography.bodySmall, color = NeutralGray600)
                }
            }
        }
    }
}
