package com.adt.adtclient.feature.incidentreport.presentation

import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import com.adt.adtclient.core.platform.PlatformActions

/**
 * Sin viewfinder en vivo real en iOS todavía — decisión explícita del usuario
 * (ver `IncidentReportCameraContent.kt`), mismo motivo/precedente que
 * `ReportesMapaContent`. El botón de captura de la pantalla sigue
 * funcionando delegando a `platformActions.takePhoto`/`takeVideo` (los mismos
 * stubs ya existentes en el resto del módulo para iOS, no una regresión).
 *
 * Sin contenido visual propio — el fondo oscuro, el hint "Apunta y captura" y
 * el resto del chrome ya los pone `CapturarEvidenciaScreen` como overlay
 * común a las dos plataformas (rediseño a pantalla completa,
 * `context/screen_security2.png`), así que acá alcanza con reenviar la
 * captura pedida.
 */
@Composable
actual fun CamaraEnVivoContent(
    modoVideo: Boolean,
    flashOn: Boolean,
    triggerCapture: Int,
    platformActions: PlatformActions,
    onFotoCapturada: (String) -> Unit,
    onVideoIniciado: () -> Unit,
    onVideoCapturado: (String) -> Unit,
    onError: (String) -> Unit,
    modifier: Modifier
) {
    LaunchedEffect(triggerCapture) {
        if (triggerCapture <= 0) return@LaunchedEffect
        if (modoVideo) {
            onVideoIniciado()
            platformActions.takeVideo { path ->
                if (path != null) onVideoCapturado(path) else onError("No se pudo grabar el video")
            }
        } else {
            platformActions.takePhoto { path ->
                if (path != null) onFotoCapturada(path) else onError("No se pudo tomar la foto")
            }
        }
    }

    Box(modifier = modifier)
}
