package com.adt.adtclient.feature.notifications.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.adt.adtclient.core.network.ApiErrorCodes
import com.adt.adtclient.core.network.ApiException
import com.adt.adtclient.core.storage.SessionManager
import com.adt.adtclient.core.ui.UiState
import com.adt.adtclient.domain.model.LinkType
import com.adt.adtclient.domain.repository.NotificationRepository
import com.adt.adtclient.domain.repository.NotificationsResult
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class NotificationsViewModel(
    private val notificationRepository: NotificationRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _uiState = MutableStateFlow<UiState<NotificationsResult>>(UiState.Loading)
    val uiState: StateFlow<UiState<NotificationsResult>> = _uiState.asStateFlow()

    private val _navigateToLogin = MutableSharedFlow<Unit>()
    val navigateToLogin = _navigateToLogin.asSharedFlow()

    private val _navigateDeepLink = MutableSharedFlow<String>()
    val navigateDeepLink = _navigateDeepLink.asSharedFlow()

    init {
        loadNotifications()
    }

    fun loadNotifications() {
        viewModelScope.launch {
            _uiState.value = UiState.Loading
            notificationRepository.getNotifications()
                .onSuccess { result -> _uiState.value = UiState.Success(result) }
                .onFailure { error ->
                    val code = (error as? ApiException)?.code
                    when (code) {
                        ApiErrorCodes.TOKEN_EXPIRED, ApiErrorCodes.TOKEN_INVALID -> {
                            sessionManager.clearSession()
                            _navigateToLogin.emit(Unit)
                        }

                        else -> {
                            _uiState.value = UiState.Error(
                                code = code ?: "UNKNOWN",
                                message = error.message ?: "Error inesperado"
                            )
                        }
                    }
                }
        }
    }

    fun markAsRead(notificationId: String) {
        viewModelScope.launch {
            // 1. Save previous state for rollback
            val previous = _uiState.value

            // 2. Optimistic update
            _uiState.update { state ->
                if (state is UiState.Success) {
                    val updated = state.data.notifications.map {
                        if (it.id == notificationId) it.copy(read = true) else it
                    }
                    UiState.Success(
                        state.data.copy(
                            notifications = updated,
                            unreadCount = (state.data.unreadCount - 1).coerceAtLeast(0)
                        )
                    )
                } else state
            }

            // 3. API call — rollback on failure
            notificationRepository.markAsRead(notificationId)
                .onFailure { _uiState.value = previous }
        }
    }

    fun onNotificationClicked(
        notificationId: String,
        linkType: LinkType,
        deepLink: String?,
        externalUrl: String? = null
    ) {
        com.adt.adtclient.core.platform.MaintLog.d(
            "NotificationsViewModel",
            "onNotificationClicked: id=$notificationId linkType=$linkType deepLink=$deepLink externalUrl=$externalUrl"
        )
        markAsRead(
            notificationId.replace(
                "notif-",
                ""
            )
        ) // Assuming notificationId has a prefix "notif_"
        viewModelScope.launch {
            when (linkType) {
                LinkType.DEEP_LINK -> deepLink?.let { _navigateDeepLink.emit(it) }
                LinkType.EXTERNAL -> {
                    externalUrl?.let { _navigateDeepLink.emit(it) }
                }

                LinkType.WHATSAPP -> {
                    val raw = deepLink?.takeIf { it.isNotBlank() } ?: externalUrl
                    raw?.let { phoneOrUrl ->
                        val waUrl = if (phoneOrUrl.startsWith("http")) phoneOrUrl
                        else {
                            val clean =
                                phoneOrUrl.replace("+", "").replace(" ", "").replace("-", "")
                            "https://wa.me/$clean"
                        }
                        _navigateDeepLink.emit(waUrl)
                    }
                }

                LinkType.NONE -> { /* only mark as read */
                }
            }
        }
    }

    companion object {
        fun formatBadgeCount(count: Int): String = if (count > 99) "99+" else count.toString()
    }
}
