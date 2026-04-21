package com.adt.adtclient

import com.adt.adtclient.core.network.ApiErrorCodes
import com.adt.adtclient.core.network.ApiException
import com.adt.adtclient.core.storage.SessionManager
import com.adt.adtclient.core.ui.UiState
import com.adt.adtclient.domain.model.LinkType
import com.adt.adtclient.domain.model.Promotion
import com.adt.adtclient.domain.repository.PromotionRepository
import com.adt.adtclient.feature.promotions.presentation.PromotionsViewModel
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
class PromotionsViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    @BeforeTest
    fun setup() { Dispatchers.setMain(testDispatcher) }

    @AfterTest
    fun tearDown() { Dispatchers.resetMain() }

    private fun makePromo(
        id: String = "p1", linkType: LinkType = LinkType.NONE,
        deepLink: String? = null, externalUrl: String? = null, priority: Int = 1
    ) = Promotion(
        id = id, title = "Promo", body = "Desc", imageUrl = "https://cdn/img.jpg",
        deepLink = deepLink, externalUrl = externalUrl, linkType = linkType,
        activeFrom = "2025-04-01", activeTo = "2025-04-30", priority = priority
    )

    private fun session(): SessionManager {
        val sm = SessionManager(MapSettings()); sm.saveToken("jwt"); return sm
    }

    private fun fakeRepo(result: Result<List<Promotion>>): PromotionRepository = object : PromotionRepository {
        override suspend fun getPromotions(page: Int, pageSize: Int) = result
    }

    @Test
    fun promotions_loaded_successfully() = runTest {
        val promos = listOf(makePromo("p1", priority = 2), makePromo("p2", priority = 1))
        val vm = PromotionsViewModel(fakeRepo(Result.success(promos)), session())
        advanceUntilIdle()
        assertIs<UiState.Success<List<Promotion>>>(vm.uiState.value)
        assertEquals(2, (vm.uiState.value as UiState.Success<List<Promotion>>).data.size)
    }

    @Test
    fun DEEP_LINK_triggers_internal_navigation() = runTest {
        val promos = listOf(makePromo("p1", LinkType.DEEP_LINK, deepLink = "tuapp://refinancing"))
        val vm = PromotionsViewModel(fakeRepo(Result.success(promos)), session())
        advanceUntilIdle()

        var capturedLink: String? = null
        val job = launch(UnconfinedTestDispatcher(testScheduler)) {
            vm.navigateDeepLink.collect { capturedLink = it }
        }
        vm.onPromotionCtaClicked(promos.first())
        advanceUntilIdle()

        assertEquals("tuapp://refinancing", capturedLink)
        job.cancel()
    }

    @Test
    fun EXTERNAL_opens_WebView() = runTest {
        val promos = listOf(makePromo("p1", LinkType.EXTERNAL, externalUrl = "https://promo.com"))
        val vm = PromotionsViewModel(fakeRepo(Result.success(promos)), session())
        advanceUntilIdle()

        var capturedUrl: String? = null
        val job = launch(UnconfinedTestDispatcher(testScheduler)) {
            vm.openWebView.collect { capturedUrl = it }
        }
        vm.onPromotionCtaClicked(promos.first())
        advanceUntilIdle()

        assertEquals("https://promo.com", capturedUrl)
        job.cancel()
    }

    @Test
    fun NONE_type_does_not_emit_any_navigation() = runTest {
        val promos = listOf(makePromo("p1", LinkType.NONE))
        val vm = PromotionsViewModel(fakeRepo(Result.success(promos)), session())
        advanceUntilIdle()

        var anyEmitted = false
        val job1 = launch(UnconfinedTestDispatcher(testScheduler)) {
            vm.navigateDeepLink.collect { anyEmitted = true }
        }
        val job2 = launch(UnconfinedTestDispatcher(testScheduler)) {
            vm.openWebView.collect { anyEmitted = true }
        }
        vm.onPromotionCtaClicked(promos.first())
        advanceUntilIdle()

        assertEquals(false, anyEmitted)
        job1.cancel(); job2.cancel()
    }

    @Test
    fun empty_promotions_shows_empty_state_not_error() = runTest {
        val vm = PromotionsViewModel(fakeRepo(Result.success(emptyList())), session())
        advanceUntilIdle()
        assertIs<UiState.Success<List<Promotion>>>(vm.uiState.value)
        assertTrue((vm.uiState.value as UiState.Success<List<Promotion>>).data.isEmpty())
    }

    @Test
    fun pageSize_never_exceeds_50_in_request() = runTest {
        var capturedPageSize: Int? = null
        val repo = object : PromotionRepository {
            override suspend fun getPromotions(page: Int, pageSize: Int): Result<List<Promotion>> {
                capturedPageSize = pageSize
                return Result.success(emptyList())
            }
        }
        val vm = PromotionsViewModel(repo, session())
        advanceUntilIdle()
        assertTrue((capturedPageSize ?: 0) <= 50, "pageSize should not exceed 50")
    }
}
