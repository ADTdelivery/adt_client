package com.adt.adtclient.feature.auth.presentation.splash

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.adt.adtclient.core.storage.SessionManager
import com.adt.adtclient.domain.model.AppVersion
import com.adt.adtclient.domain.repository.AppVersionRepository
import kotlinx.coroutines.async
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class SplashViewModel(
    private val appVersionRepository: AppVersionRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    sealed class SplashDestination {
        object Home : SplashDestination()
        object Login : SplashDestination()
        data class ForceUpdate(val storeUrl: String) : SplashDestination()
        data class Maintenance(val message: String) : SplashDestination()
        data class SoftUpdate(val message: String) : SplashDestination()
        object NetworkError : SplashDestination()
    }

    private val _destination = MutableStateFlow<SplashDestination?>(null)
    val destination: StateFlow<SplashDestination?> = _destination.asStateFlow()

    init {
        checkVersionAndSession()
    }

    fun checkVersionAndSession() {
        _destination.value = null
        viewModelScope.launch {
            // Splash animation lasts minimum 1500ms — run in parallel
            val splashDelay = async { delay(1500L) }
            val versionResult = async { appVersionRepository.checkVersion() }

            splashDelay.await()
            versionResult.await()
                .onSuccess { version -> resolveDestination(version) }
                .onFailure { _destination.value = SplashDestination.NetworkError }
        }
    }

    private fun resolveDestination(version: AppVersion) {
        _destination.value = when {
            version.maintenanceMode ->
                SplashDestination.Maintenance(version.maintenanceMessage ?: "")
            version.updateRequired ->
                SplashDestination.ForceUpdate(version.androidStoreUrl ?: "")
            else -> {
                val hasToken = sessionManager.hasToken()
                if (version.updateAvailable)
                    SplashDestination.SoftUpdate(version.updateMessage ?: "")
                else if (hasToken)
                    SplashDestination.Home
                else
                    SplashDestination.Login
            }
        }
    }
}
