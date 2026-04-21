package com.adt.adtclient.feature.loan.presentation.support

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.adt.adtclient.core.platform.PlatformActions
import com.adt.adtclient.core.ui.theme.Brand400
import com.adt.adtclient.core.ui.theme.Brand800
import com.adt.adtclient.core.ui.theme.NeutralGray300
import com.adt.adtclient.core.ui.theme.NeutralGray500
import com.adt.adtclient.core.ui.theme.NeutralWhite
import com.adt.adtclient.core.ui.theme.SuccessDark
import com.adt.adtclient.domain.model.Contact
import kotlinx.coroutines.delay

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
        Column(modifier = Modifier.fillMaxWidth()) {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Atención al cliente",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = Brand800
                )
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .clickable { onDismiss() },
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = "✕", color = NeutralGray500, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            HorizontalDivider(color = NeutralGray300, thickness = 1.dp)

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
                        color = Brand400.copy(alpha = 0.2f),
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

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .height(80.dp)
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.Center
    ) {
        // Role badge + name
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = SupportHelper.roleLabel(contact.role),
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = badgeText,
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(badgeBg)
                    .padding(horizontal = 8.dp, vertical = 2.dp)
            )
        }

        Spacer(modifier = Modifier.height(4.dp))

        // Phone + action buttons
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = contact.phone,
                style = MaterialTheme.typography.bodyMedium,
                color = NeutralGray500,
                modifier = Modifier.weight(1f)
            )

            // Call button
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .clickable { platformActions.openDialer(contact.phone) },
                contentAlignment = Alignment.Center
            ) {
                Text(text = "📞", color = SuccessDark)
            }

            Spacer(modifier = Modifier.width(8.dp))

            // WhatsApp button
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .clickable {
                        platformActions.openWhatsApp(contact.phone, onWhatsAppNotInstalled)
                    },
                contentAlignment = Alignment.Center
            ) {
                Text(text = "WA", color = WhatsAppGreen, fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.labelSmall)
            }

            Spacer(modifier = Modifier.width(8.dp))

            // Copy button
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .clickable {
                        if (!phoneCopied) {
                            platformActions.copyToClipboard(contact.phone, "phone")
                            phoneCopied = true
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (phoneCopied) "✓" else "📋",
                    color = if (phoneCopied) SuccessDark else Brand400,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
