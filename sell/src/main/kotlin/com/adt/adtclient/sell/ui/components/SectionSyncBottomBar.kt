package com.adt.adtclient.sell.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

private val AdtPrimary = Color(0xFF1A237E)
private val AdtStatusMuted = Color(0xFF6B7280)

@Composable
fun SectionSyncBottomBar(
    isVisible: Boolean,
    isSaving: Boolean,
    onSync: () -> Unit,
    readyLabel: String = "Listo para Sincronizar",
    buttonLabel: String = "Sincronizar"
) {
    if (!isVisible) return

    Surface(
        shadowElevation = 8.dp,
        color = Color.White
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 32.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Estado actual",
                    style = MaterialTheme.typography.labelSmall,
                    color = AdtStatusMuted
                )
                Text(
                    text = readyLabel,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    color = AdtPrimary
                )
            }

            Button(
                onClick = onSync,
                enabled = !isSaving,
                shape = MaterialTheme.shapes.medium,
                colors = ButtonDefaults.buttonColors(containerColor = AdtPrimary),
                modifier = Modifier.height(44.dp)
            ) {
                if (isSaving) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        color = Color.White,
                        strokeWidth = 2.dp
                    )
                } else {
                    Icon(Icons.Default.Sync, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(buttonLabel)
                }
            }
        }
    }
}

