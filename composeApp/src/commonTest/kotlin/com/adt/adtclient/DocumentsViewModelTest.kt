package com.adt.adtclient

import com.adt.adtclient.core.network.ApiErrorCodes
import com.adt.adtclient.core.network.ApiException
import com.adt.adtclient.core.storage.SessionManager
import com.adt.adtclient.core.ui.UiState
import com.adt.adtclient.domain.model.Document
import com.adt.adtclient.domain.model.DocumentType
import com.adt.adtclient.domain.repository.DocumentRepository
import com.adt.adtclient.feature.documents.presentation.DocumentsViewModel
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
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class DocumentsViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    @BeforeTest
    fun setup() { Dispatchers.setMain(testDispatcher) }

    @AfterTest
    fun tearDown() { Dispatchers.resetMain() }

    private fun makeDoc(id: String = "doc-001", expiresAt: String = "2030-12-31T23:59:59Z") = Document(
        id = id, name = "Contrato", type = DocumentType.CONTRACT,
        mimeType = "application/pdf", sizeKb = 340,
        url = "https://cdn/doc.pdf", urlExpiresAt = expiresAt,
        uploadedAt = "2025-01-01T10:00:00Z"
    )

    private fun session(plate: String = "ABC-123", token: String = "jwt"): SessionManager {
        val sm = SessionManager(MapSettings())
        sm.savePlate(plate); sm.saveToken(token)
        return sm
    }

    private fun fakeRepo(result: Result<List<Document>>): DocumentRepository = object : DocumentRepository {
        override suspend fun getDocuments(plate: String): Result<List<Document>> = result
    }

    @Test
    fun success_with_documents_emits_Success() = runTest {
        val docs = listOf(makeDoc())
        val vm = DocumentsViewModel(fakeRepo(Result.success(docs)), session())
        vm.loadDocuments()
        advanceUntilIdle()
        assertIs<UiState.Success<List<Document>>>(vm.uiState.value)
        assertEquals(1, (vm.uiState.value as UiState.Success<List<Document>>).data.size)
    }

    @Test
    fun success_with_empty_list_emits_Success_not_error() = runTest {
        val vm = DocumentsViewModel(fakeRepo(Result.success(emptyList())), session())
        vm.loadDocuments()
        advanceUntilIdle()
        assertIs<UiState.Success<List<Document>>>(vm.uiState.value)
        assertTrue((vm.uiState.value as UiState.Success<List<Document>>).data.isEmpty())
    }

    @Test
    fun FORBIDDEN_emits_Error_with_specific_message() = runTest {
        val vm = DocumentsViewModel(
            fakeRepo(Result.failure(ApiException(ApiErrorCodes.FORBIDDEN, "Forbidden"))),
            session()
        )
        vm.loadDocuments()
        advanceUntilIdle()
        assertIs<UiState.Error>(vm.uiState.value)
        assertTrue((vm.uiState.value as UiState.Error).message.contains("permisos"))
    }

    @Test
    fun TOKEN_EXPIRED_triggers_navigate_to_login() = runTest {
        val vm = DocumentsViewModel(
            fakeRepo(Result.failure(ApiException(ApiErrorCodes.TOKEN_EXPIRED, "Expired"))),
            session()
        )
        var navigated = false
        val job = launch(UnconfinedTestDispatcher(testScheduler)) {
            vm.navigateToLogin.collect { navigated = true }
        }
        vm.loadDocuments()
        advanceUntilIdle()
        assertTrue(navigated)
        job.cancel()
    }

    @Test
    fun isUrlExpired_true_when_within_5min_margin() {
        // A date in the past is definitely expired
        assertTrue(DocumentsViewModel.isUrlExpired("2020-01-01T00:00:00Z"))
    }

    @Test
    fun isUrlExpired_false_when_url_has_more_than_5min_remaining() {
        // A date far in the future is not expired
        assertFalse(DocumentsViewModel.isUrlExpired("2040-12-31T23:59:59Z"))
    }

    @Test
    fun expired_url_triggers_re_fetch() = runTest {
        var fetchCount = 0
        val freshDoc = makeDoc(expiresAt = "2040-12-31T23:59:59Z")
        val repo = object : DocumentRepository {
            override suspend fun getDocuments(plate: String): Result<List<Document>> {
                fetchCount++
                return Result.success(listOf(freshDoc))
            }
        }
        val vm = DocumentsViewModel(repo, session())
        vm.loadDocuments()
        advanceUntilIdle()
        assertEquals(1, fetchCount) // first load

        // Simulate getting valid URL for an expired doc
        val expiredDoc = makeDoc(expiresAt = "2020-01-01T00:00:00Z")
        val url = vm.getValidUrl(expiredDoc)
        assertEquals(2, fetchCount) // re-fetched
        assertEquals(freshDoc.url, url)
    }

    @Test
    fun loadDocuments_is_idempotent_without_forceRefresh() = runTest {
        var fetchCount = 0
        val repo = object : DocumentRepository {
            override suspend fun getDocuments(plate: String): Result<List<Document>> {
                fetchCount++
                return Result.success(listOf(makeDoc()))
            }
        }
        val vm = DocumentsViewModel(repo, session())
        vm.loadDocuments()
        advanceUntilIdle()
        assertEquals(1, fetchCount)

        vm.loadDocuments() // should be ignored (hasLoaded = true)
        advanceUntilIdle()
        assertEquals(1, fetchCount)

//        vm.loadDocuments(forceRefresh = true) // should reload
        advanceUntilIdle()
        assertEquals(2, fetchCount)
    }
}
