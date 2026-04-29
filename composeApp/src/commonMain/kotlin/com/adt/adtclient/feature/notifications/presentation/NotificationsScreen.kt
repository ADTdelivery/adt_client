package com.adt.adtclient.feature.notifications.presentation

import adtclient.composeapp.generated.resources.Res
import adtclient.composeapp.generated.resources.left_arrow
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.adt.adtclient.core.ui.UiState
import com.adt.adtclient.core.ui.components.ErrorFullScreen
import com.adt.adtclient.core.ui.components.LoadingOverlay
import com.adt.adtclient.core.ui.theme.Brand200
import com.adt.adtclient.core.ui.theme.Brand800
import com.adt.adtclient.core.ui.theme.InfoBg
import com.adt.adtclient.core.ui.theme.InfoDark
import com.adt.adtclient.core.ui.theme.NeutralGray300
import com.adt.adtclient.core.ui.theme.NeutralGray500
import com.adt.adtclient.core.ui.theme.NeutralWhite
import com.adt.adtclient.domain.model.Notification
import com.adt.adtclient.domain.model.NotificationType
import com.adt.adtclient.domain.repository.NotificationsResult
import kotlinx.coroutines.flow.collectLatest
import org.jetbrains.compose.resources.painterResource

@Composable
fun NotificationsScreen(
    viewModel: NotificationsViewModel,
    onNavigateToLogin: () -> Unit,
    onBack: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit){
        viewModel.loadNotifications()
    }

    LaunchedEffect(Unit) {
        viewModel.navigateToLogin.collectLatest { onNavigateToLogin() }
    }

    when (val state = uiState) {
        is UiState.Loading -> LoadingOverlay(isVisible = true, message = "CARGANDO NOTIFICACIONES")
        is UiState.Error -> ErrorFullScreen(
            title = "Error",
            message = state.message,
            onRetry = { viewModel.loadNotifications() }
        )
        is UiState.Success -> {
            // Top back row similar to UploadDocumentScreen
            Column(modifier = Modifier.fillMaxSize().background(NeutralWhite)) {
                Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    // back icon
                    androidx.compose.foundation.Image(
                        painter = painterResource(Res.drawable.left_arrow),
                        contentDescription = "Back",
                        modifier = Modifier.size(18.dp).clickable { onBack() }
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(text = "Notificaciones", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                }

                if (state.data.notifications.isEmpty()) {
                    NotificationsEmptyState()
                } else {
                    NotificationsList(
                        result = state.data,
                        onNotificationClicked = { notif ->
                            viewModel.onNotificationClicked(notif.id, notif.linkType, notif.deepLink)
                        }
                    )
                }
            }
        }
        is UiState.Idle -> {}
    }
}

@Composable
private fun NotificationsList(
    result: NotificationsResult,
    onNotificationClicked: (Notification) -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(NeutralWhite)
    ) {
        items(result.notifications, key = { it.id }) { notif ->
            NotificationItem(
                notification = notif,
                onClick = { onNotificationClicked(notif) }
            )
            HorizontalDivider(color = NeutralGray300, thickness = 0.5.dp)
        }
    }
}

@Composable
private fun NotificationItem(
    notification: Notification,
    onClick: () -> Unit
) {
    val bgColor = if (!notification.read) InfoBg else NeutralWhite

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(bgColor)
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.Top
    ) {
        // Unread dot
        if (!notification.read) {
            Box(
                modifier = Modifier
                    .padding(top = 6.dp)
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(InfoDark)
            )
            Spacer(modifier = Modifier.width(10.dp))
        }

        // Type icon
        Text(
            text = when (notification.type) {
                NotificationType.PAYMENT_DUE -> "⚠️"
                NotificationType.PROMOTION -> "🏷️"
                NotificationType.SYSTEM -> "ℹ️"
                NotificationType.INFO -> "🔔"
            },
            modifier = Modifier.padding(top = 2.dp)
        )
        Spacer(modifier = Modifier.width(10.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = notification.title,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = if (!notification.read) FontWeight.Bold else FontWeight.Normal,
                color = Brand800
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = notification.body,
                style = MaterialTheme.typography.bodySmall,
                color = NeutralGray500,
                maxLines = 2
            )
        }

        // Timestamp
        Text(
            text = formatTimestamp(notification.createdAt),
            style = MaterialTheme.typography.labelSmall,
            color = NeutralGray500
        )
    }
}

@Composable
private fun NotificationsEmptyState() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(text = "🔔", style = MaterialTheme.typography.displayMedium)
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "Sin notificaciones aún",
                style = MaterialTheme.typography.bodyMedium,
                color = Brand200,
                textAlign = TextAlign.Center
            )
        }
    }
}

/**
 * Formats ISO timestamp to short display: "2025-04-10T08:00:00Z" → "10 abr"
 */
private fun formatTimestamp(iso: String): String {
    if (iso.length < 10) return iso
    val months = listOf("ene", "feb", "mar", "abr", "may", "jun", "jul", "ago", "sep", "oct", "nov", "dic")
    return try {
        val day = iso.substring(8, 10).trimStart('0')
        val monthIdx = iso.substring(5, 7).toInt() - 1
        "$day ${months.getOrElse(monthIdx) { "???" }}"
    } catch (_: Exception) {
        iso.take(10)
    }
}
