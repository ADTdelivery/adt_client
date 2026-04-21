package com.adt.adtclient

import com.adt.adtclient.core.network.ApiErrorCodes
import com.adt.adtclient.core.network.ApiException
import com.adt.adtclient.core.network.Pagination
import com.adt.adtclient.core.storage.SessionManager
import com.adt.adtclient.core.ui.UiState
import com.adt.adtclient.domain.model.LinkType
import com.adt.adtclient.domain.model.Notification
import com.adt.adtclient.domain.model.NotificationType
import com.adt.adtclient.domain.repository.NotificationRepository
import com.adt.adtclient.domain.repository.NotificationsResult
import com.adt.adtclient.feature.notifications.presentation.NotificationsViewModel
import com.russhwolf.settings.MapSettings
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class NotificationsViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    @BeforeTest
    fun setup() { Dispatchers.setMain(testDispatcher) }

    @AfterTest
    fun tearDown() { Dispatchers.resetMain() }

    private fun makeNotif(
        id: String = "n1", read: Boolean = false,
        linkType: LinkType = LinkType.NONE, deepLink: String? = null
    ) = Notification(
        id = id, title = "Cuota", body = "Vence pronto",
        type = NotificationType.PAYMENT_DUE,
        deepLink = deepLink, externalUrl = null,
        linkType = linkType, read = read, createdAt = "2025-04-10T08:00:00Z"
    )

    private fun session(): SessionManager {
        val sm = SessionManager(MapSettings()); sm.saveToken("jwt"); return sm
    }

    private fun fakeRepo(
        result: Result<NotificationsResult>,
        markResult: Result<Unit> = Result.success(Unit)
    ): NotificationRepository = object : NotificationRepository {
        override suspend fun getNotifications(page: Int, pageSize: Int) = result
        override suspend fun markAsRead(notificationId: String) = markResult
    }

    @Test
    fun unreadCount_matches_api_response() = runTest {
        val result = NotificationsResult(
            notifications = listOf(makeNotif("n1", false), makeNotif("n2", true)),
            unreadCount = 1, pagination = null
        )
        val vm = NotificationsViewModel(fakeRepo(Result.success(result)), session())
        advanceUntilIdle()
        val state = vm.uiState.value as UiState.Success<NotificationsResult>
        assertEquals(1, state.data.unreadCount)
    }

    @Test
    fun markAsRead_updates_state_optimistically() = runTest {
        val result = NotificationsResult(
            notifications = listOf(makeNotif("n1", false)),
            unreadCount = 1, pagination = null
        )
        val vm = NotificationsViewModel(fakeRepo(Result.success(result)), session())
        advanceUntilIdle()

        vm.markAsRead("n1")
        advanceUntilIdle()

        val state = vm.uiState.value as UiState.Success<NotificationsResult>
        assertTrue(state.data.notifications.first().read)
    }

    @Test
    fun markAsRead_rollback_on_API_failure() = runTest {
        val result = NotificationsResult(
            notifications = listOf(makeNotif("n1", false)),
            unreadCount = 1, pagination = null
        )
        val repo = fakeRepo(
            Result.success(result),
            markResult = Result.failure(ApiException(ApiErrorCodes.INTERNAL_ERROR, "fail"))
        )
        val vm = NotificationsViewModel(repo, session())
        advanceUntilIdle()

        vm.markAsRead("n1")
        advanceUntilIdle()

        // Should rollback to unread
        val state = vm.uiState.value as UiState.Success<NotificationsResult>
        assertEquals(false, state.data.notifications.first().read)
        assertEquals(1, state.data.unreadCount)
    }

    @Test
    fun unreadCount_decrements_on_markAsRead() = runTest {
        val result = NotificationsResult(
            notifications = listOf(makeNotif("n1", false), makeNotif("n2", false)),
            unreadCount = 2, pagination = null
        )
        val vm = NotificationsViewModel(fakeRepo(Result.success(result)), session())
        advanceUntilIdle()

        vm.markAsRead("n1")
        advanceUntilIdle()

        val state = vm.uiState.value as UiState.Success<NotificationsResult>
        assertEquals(1, state.data.unreadCount)
    }

    @Test
    fun formatBadgeCount_returns_99plus_when_count_is_100() {
        assertEquals("99+", NotificationsViewModel.formatBadgeCount(100))
    }

    @Test
    fun formatBadgeCount_returns_exact_number_when_99_or_less() {
        assertEquals("99", NotificationsViewModel.formatBadgeCount(99))
        assertEquals("0", NotificationsViewModel.formatBadgeCount(0))
        assertEquals("42", NotificationsViewModel.formatBadgeCount(42))
    }

    @Test
    fun DEEP_LINK_notification_triggers_navigation() = runTest {
        val result = NotificationsResult(
            notifications = listOf(makeNotif("n1", false, LinkType.DEEP_LINK, "tuapp://loan")),
            unreadCount = 1, pagination = null
        )
        val vm = NotificationsViewModel(fakeRepo(Result.success(result)), session())
        advanceUntilIdle()

        var deepLink: String? = null
        val job = launch(UnconfinedTestDispatcher(testScheduler)) {
            vm.navigateDeepLink.collect { deepLink = it }
        }
        vm.onNotificationClicked("n1", LinkType.DEEP_LINK, "tuapp://loan")
        advanceUntilIdle()

        assertEquals("tuapp://loan", deepLink)
        job.cancel()
    }

    @Test
    fun NONE_linkType_only_marks_as_read() = runTest {
        val result = NotificationsResult(
            notifications = listOf(makeNotif("n1", false, LinkType.NONE)),
            unreadCount = 1, pagination = null
        )
        val vm = NotificationsViewModel(fakeRepo(Result.success(result)), session())
        advanceUntilIdle()

        var deepLinkEmitted = false
        val job = launch(UnconfinedTestDispatcher(testScheduler)) {
            vm.navigateDeepLink.collect { deepLinkEmitted = true }
        }
        vm.onNotificationClicked("n1", LinkType.NONE, null)
        advanceUntilIdle()

        assertEquals(false, deepLinkEmitted)
        val state = vm.uiState.value as UiState.Success<NotificationsResult>
        assertTrue(state.data.notifications.first().read)
        job.cancel()
    }
}
