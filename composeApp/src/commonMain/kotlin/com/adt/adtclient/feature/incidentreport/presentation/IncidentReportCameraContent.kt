package com.adt.adtclient.feature.incidentreport.presentation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.adt.adtclient.core.platform.PlatformActions

/**
 * Viewfinder en vivo de "Capturar evidencia" (`CapturarEvidenciaScreen`).
 *
 * `expect`/`actual` en vez del patrón de interfaz+Koin que usa el resto de
 * abstracciones por plataforma (`PlatformActions`, `LocationProvider`) —
 * mismo motivo y mismo precedente que `ReportesMapaContent`
 * (`IncidentReportMapContent.kt`): acá alcanza con una función `@Composable`,
 * no hace falta un objeto inyectable.
 *
 * Solo Android tiene cámara en vivo real (CameraX) — iOS no tiene CocoaPods/
 * SPM configurado para meter ese SDK nativo, mismo motivo documentado para
 * `ReportesMapaContent`. La `actual` de iOS es un placeholder que igual deja
 * el botón de captura funcional delegando a `platformActions.takePhoto`/
 * `takeVideo` (los mismos stubs que ya usa el resto del módulo en iOS) — no
 * es una regresión, es el mismo nivel de soporte que ya existía.
 *
 * [triggerCapture] es el mecanismo cross-platform para pedir una captura: la
 * pantalla lo incrementa al tocar el botón blanco; cada `actual` decide cómo
 * cumplirlo internamente (`LaunchedEffect(triggerCapture)`, ignorando el
 * valor inicial). En modo video, el primer incremento inicia la grabación
 * (dispara [onVideoIniciado]) y el siguiente la detiene (dispara
 * [onVideoCapturado]) — el estado de "grabando o no" lo lleva cada `actual`
 * puertas adentro, la pantalla solo reacciona a esos dos callbacks para
 * cambiar el ícono del botón.
 */
@Composable
expect fun CamaraEnVivoContent(
    modoVideo: Boolean,
    flashOn: Boolean,
    triggerCapture: Int,
    platformActions: PlatformActions,
    onFotoCapturada: (String) -> Unit,
    onVideoIniciado: () -> Unit,
    onVideoCapturado: (String) -> Unit,
    onError: (String) -> Unit,
    modifier: Modifier = Modifier
)
