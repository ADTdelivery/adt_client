package com.adt.adtclient.core.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.adt.adtclient.core.ui.theme.NeutralGray500

/**
 * No-connection dialog that auto-dismisses when connectivity is restored.
 * Cannot be dismissed manually — only by code when [isConnected] becomes true.
 *
 * @param isConnected current connectivity state from NetworkMonitor
 * @param onReconnected callback when connectivity is restored
 */
@Composable
fun NoConnectionDialog(
    isConnected: Boolean,
    onReconnected: () -> Unit
) {
    // Auto-dismiss on reconnect
    LaunchedEffect(isConnected) {
        if (isConnected) {
            onReconnected()
        }
    }

    if (!isConnected) {
        Dialog(
            onDismissRequest = { /* Cannot dismiss manually */ },
            properties = DialogProperties(dismissOnBackPress = false, dismissOnClickOutside = false)
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "📡",
                        style = MaterialTheme.typography.displayMedium
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = "Sin conexión a internet",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "Verifica tu conexión WiFi o datos móviles.\nEste mensaje se cerrará automáticamente al reconectar.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = NeutralGray500,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }
    }
}
