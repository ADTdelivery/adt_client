package com.adt.adtclient.feature.loan.presentation.support

import adtclient.composeapp.generated.resources.Res
import adtclient.composeapp.generated.resources.call
import adtclient.composeapp.generated.resources.whatsapp
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.adt.adtclient.core.platform.PlatformActions
import com.adt.adtclient.core.ui.theme.NeutralGray200
import com.adt.adtclient.core.ui.theme.NeutralGray300
import com.adt.adtclient.core.ui.theme.NeutralGray500
import com.adt.adtclient.core.ui.theme.NeutralGray600
import com.adt.adtclient.core.ui.theme.NeutralGray900
import com.adt.adtclient.core.ui.theme.NeutralWhite
import com.adt.adtclient.core.ui.theme.PurpleAccent
import com.adt.adtclient.core.ui.theme.PurpleLight
import com.adt.adtclient.core.ui.theme.SuccessDark
import com.adt.adtclient.domain.model.Contact
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.painterResource

/**
 * Rediseñado (2026-08-25) para que "Atención al cliente" se vea consistente
 * con el hub actual de "Mi Vehículo" (`VehicleHomeScreen`/`VehicleGrid`):
 * mismos tokens `PurpleAccent`/`PurpleLight` + `NeutralGray*` (antes usaba
 * `Brand*`/verde de WhatsApp hardcodeado) y badges cuadrados redondeados con
 * íconos de `Res.drawable` (antes emojis "📞"/"WA"/"📋"). Los datos siguen
 * viniendo de `loan.contacts` (mismo service de siempre) — este sheet ya se
 * reusa tal cual desde `VehicleHomeScreen` (`onAtencionClienteClick`, ver
 * App.kt) además de `LoanScreen`, sin cambios de comportamiento.
 */
private val WhatsAppGreen = Color(0xFF25D366)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SupportBottomSheet(
    contacts: List<Contact>,
    platformActions: PlatformActions,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var showWhatsAppDialog by remember { mutableStateOf(false) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        containerColor = NeutralWhite,
        scrimColor = Color.Black.copy(alpha = 0.60f),
        dragHandle = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.height(12.dp))
                Box(
                    modifier = Modifier
                        .width(40.dp)
                        .height(4.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(NeutralGray300)
                )
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    ) {
        Column(modifier = Modifier.fillMaxWidth().navigationBarsPadding()) {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier.size(38.dp).clip(RoundedCornerShape(10.dp)).background(PurpleLight),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = painterResource(Res.drawable.call),
                            contentDescription = null,
                            modifier = Modifier.size(20.dp),
                            colorFilter = ColorFilter.tint(PurpleAccent)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "Atención al cliente",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = NeutralGray900
                    )
                }
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(NeutralGray200)
                        .clickable { onDismiss() },
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = "✕", color = NeutralGray600, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            HorizontalDivider(color = NeutralGray200, thickness = 1.dp)

            // Contact items
            contacts.forEachIndexed { index, contact ->
                ContactItem(
                    contact = contact,
                    platformActions = platformActions,
                    onWhatsAppNotInstalled = { showWhatsAppDialog = true }
                )
                if (index < contacts.lastIndex) {
                    HorizontalDivider(
                        modifier = Modifier.padding(horizontal = 20.dp),
                        color = NeutralGray200,
                        thickness = 1.dp
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }

    // WhatsApp not installed dialog
    if (showWhatsAppDialog) {
        AlertDialog(
            onDismissRequest = { showWhatsAppDialog = false },
            title = { Text("WhatsApp no instalado") },
            text = { Text("No se encontró WhatsApp en tu dispositivo. Instálalo para contactarnos por este medio.") },
            confirmButton = {
                TextButton(onClick = { showWhatsAppDialog = false }) {
                    Text("Aceptar")
                }
            }
        )
    }
}

@Composable
private fun ContactItem(
    contact: Contact,
    platformActions: PlatformActions,
    onWhatsAppNotInstalled: () -> Unit
) {
    var phoneCopied by remember { mutableStateOf(false) }

    LaunchedEffect(phoneCopied) {
        if (phoneCopied) {
            delay(1000L)
            phoneCopied = false
        }
    }

    val (badgeBg, badgeText) = SupportHelper.badgeColors(contact.role)
    val initials = contact.name.trim().split(" ").filter { it.isNotEmpty() }
        .take(2).mapNotNull { it.firstOrNull()?.uppercaseChar() }.joinToString("")

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Avatar con iniciales — mismo lenguaje de badge cuadrado redondeado
        // que los íconos de VehicleGrid.
        Box(
            modifier = Modifier.size(44.dp).clip(RoundedCornerShape(12.dp)).background(PurpleLight),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = initials.ifEmpty { "?" },
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = PurpleAccent
            )
        }

        Spacer(modifier = Modifier.width(14.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = contact.name,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = badgeText,
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(badgeBg)
                    .padding(horizontal = 8.dp, vertical = 2.dp)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = contact.phone,
                style = MaterialTheme.typography.bodyMedium,
                color = NeutralGray600
            )
        }

        Spacer(modifier = Modifier.width(8.dp))

        // Call button
        SupportActionBadge(
            onClick = { platformActions.openDialer(contact.phone) }
        ) {
            Image(
                painter = painterResource(Res.drawable.call),
                contentDescription = "Llamar",
                modifier = Modifier.size(18.dp),
                colorFilter = ColorFilter.tint(PurpleAccent)
            )
        }

        Spacer(modifier = Modifier.width(8.dp))

        // WhatsApp button
        SupportActionBadge(
            onClick = { platformActions.openWhatsApp(contact.phone, onNotInstalled = onWhatsAppNotInstalled) }
        ) {
            Image(
                painter = painterResource(Res.drawable.whatsapp),
                contentDescription = "WhatsApp",
                modifier = Modifier.size(18.dp),
                colorFilter = ColorFilter.tint(WhatsAppGreen)
            )
        }

        Spacer(modifier = Modifier.width(8.dp))

        // Copy button
        SupportActionBadge(
            onClick = {
                if (!phoneCopied) {
                    platformActions.copyToClipboard(contact.phone, "phone")
                    phoneCopied = true
                }
            }
        ) {
            Text(
                text = if (phoneCopied) "✓" else "❐",
                color = if (phoneCopied) SuccessDark else PurpleAccent,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

/** Badge cuadrado redondeado para las acciones de contacto (llamar/WhatsApp/copiar) — mismo tamaño/forma que los íconos de `VehicleGrid`, reemplaza los círculos transparentes con emoji de antes. */
@Composable
private fun SupportActionBadge(onClick: () -> Unit, content: @Composable () -> Unit) {
    Box(
        modifier = Modifier
            .size(36.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(PurpleLight)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        content()
    }
}
