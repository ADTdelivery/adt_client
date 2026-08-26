package com.adt.adtclient.feature.vehiclehome.presentation

import adtclient.composeapp.generated.resources.Res
import adtclient.composeapp.generated.resources.limited_offer
import adtclient.composeapp.generated.resources.money_bag
import adtclient.composeapp.generated.resources.secure
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.adt.adtclient.core.platform.PlatformActions
import com.adt.adtclient.core.ui.theme.Brand50
import com.adt.adtclient.core.ui.theme.Brand600
import com.adt.adtclient.core.ui.theme.Brand700
import com.adt.adtclient.core.ui.theme.Brand900
import com.adt.adtclient.core.ui.theme.NeutralGray500
import com.adt.adtclient.core.ui.theme.NeutralGray900
import org.jetbrains.compose.resources.painterResource

// Placeholder de contacto de afiliación — mismo patrón de número mock
// ("51999xxxxxx") que ya usa el resto del proyecto para contenido que en
// producción vendría del backend/CMS (ver ServiciosRepositoryImpl,
// BeneficiosRepositoryImpl, ProductDetailScreen). Reemplazar cuando exista
// un contacto real de afiliación/ventas.
private const val AFILIACION_WHATSAPP = "51999444555"

/**
 * Pantalla full-screen que ve un usuario "invitado" (registrado sin
 * placa/vehículo todavía, ver [[register_client_flow]]) al tocar la tarjeta
 * "Mi Vehículo" del nuevo Home (`QuickAccessGrid.onMiVehiculoClick`,
 * HomeDashboardScreen) — en vez del hub normal de "Mi Vehículo", pedido
 * explícito del usuario: invitarlo a afiliarse a ADT Corporación sacando un
 * vehículo, en vez de mostrarle un crédito/vehículo que todavía no tiene.
 * Sustituye a `VehicleHomeScreen` completo (no solo la tarjeta de cuota) en
 * `NavRoutes.VEHICLE_HOME` — único punto de entrada a ese hub sea cual sea
 * el origen (tarjeta del Home, pill tab inferior, retorno de pago), así que
 * gatear ahí cubre los tres casos con un solo `if`. Un usuario con placa
 * real (no invitado) sigue viendo "Mi Vehículo" completo y sin cambios,
 * tanto en el Home como en este hub — el resto de los tabs de la app
 * (Beneficios, Reportes, Notificaciones, Perfil, etc.) siguen accesibles
 * normalmente para ambos, sin ningún gateo.
 *
 * INALCANZABLE desde 2026-08-25: pedido explícito del usuario, un invitado
 * que toca "Mi Vehículo" ahora se redirige directo a una página de Facebook
 * (ver `GUEST_VEHICLE_FACEBOOK_URL` en App.kt) en vez de ver esta pantalla.
 * Se deja el archivo intacto, mismo criterio que el resto del código
 * "inalcanzable" de este proyecto, por si se vuelve a necesitar.
 */
@Composable
fun GuestVehiclePromoScreen(
    platformActions: PlatformActions,
    onBack: () -> Unit
) {
    Column(modifier = Modifier.fillMaxSize().background(Color.White)) {
        BackHeader(onBack = onBack)

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(8.dp))

            Box(
                modifier = Modifier
                    .size(96.dp)
                    .clip(CircleShape)
                    .background(Brand50),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(Res.drawable.money_bag),
                    contentDescription = null,
                    modifier = Modifier.size(48.dp),
                    colorFilter = ColorFilter.tint(Brand600)
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "No pierdas más tiempo",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.ExtraBold,
                color = Brand900,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Afíliate a ADT Corporación sacando un vehículo y sé parte de la flota",
                style = MaterialTheme.typography.bodyMedium,
                color = NeutralGray500,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(32.dp))

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                BenefitRow(
                    icon = Res.drawable.secure,
                    title = "Afiliación segura y confiable",
                    description = "Toda tu información protegida en cada paso"
                )
                BenefitRow(
                    icon = Res.drawable.limited_offer,
                    title = "Condiciones preferenciales",
                    description = "Beneficios especiales para socios nuevos de la flota"
                )
                BenefitRow(
                    icon = Res.drawable.money_bag,
                    title = "Cuotas a tu medida",
                    description = "Planes de pago accesibles para sacar tu vehículo"
                )
            }

            Spacer(modifier = Modifier.height(32.dp))
        }

        Column(modifier = Modifier.fillMaxWidth().navigationBarsPadding().padding(horizontal = 24.dp, vertical = 16.dp)) {
            val gradient = Brush.horizontalGradient(listOf(Brand600, Brand700))
            Button(
                onClick = {
                    platformActions.openWhatsApp(
                        phone = AFILIACION_WHATSAPP,
                        message = "Hola, quiero afiliarme a ADT Corporación sacando un vehículo",
                        onNotInstalled = { platformActions.showToast("Instala WhatsApp para continuar") }
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(58.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(gradient),
                shape = RoundedCornerShape(24.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent)
            ) {
                Text(
                    text = "QUIERO AFILIARME",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    letterSpacing = 1.sp
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Te contactamos por WhatsApp, sin compromiso",
                style = MaterialTheme.typography.bodySmall,
                color = NeutralGray500,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun BenefitRow(icon: org.jetbrains.compose.resources.DrawableResource, title: String, description: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier.size(44.dp).clip(CircleShape).background(Brand50),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(icon),
                contentDescription = null,
                modifier = Modifier.size(22.dp),
                colorFilter = ColorFilter.tint(Brand600)
            )
        }
        Spacer(modifier = Modifier.width(14.dp))
        Column {
            Text(text = title, fontWeight = FontWeight.SemiBold, color = NeutralGray900)
            Text(text = description, style = MaterialTheme.typography.bodySmall, color = NeutralGray500)
        }
    }
}
