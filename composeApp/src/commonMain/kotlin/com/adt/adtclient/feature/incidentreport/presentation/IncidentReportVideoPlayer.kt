package com.adt.adtclient.feature.incidentreport.presentation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/**
 * Reproductor de video embebido para ver evidencia sin salir de la app (a
 * pedido explícito del usuario — antes `EvidenciaTile` mandaba directo a
 * `platformActions.openUrl`, que abre el navegador). `expect`/`actual`, mismo
 * criterio que [ReportesMapaContent]: no hace falta un objeto inyectable vía
 * Koin para esto, alcanza con una función `@Composable` swappable.
 *
 * Android usa `android.widget.VideoView` (parte del framework, sin sumar
 * media3/ExoPlayer como dependencia nueva — alcanza para reproducir desde una
 * URL http(s) con controles básicos de play/pausa/seek). iOS todavía no tiene
 * reproductor real acá — a diferencia del mapa (que sí necesitaba un SDK de
 * terceros y CocoaPods/SPM), `AVKit` es un framework nativo de iOS sin
 * dependencias externas, así que esto es candidato a implementarse ahí más
 * adelante sin la misma limitación; no se hizo en esta pasada por alcance,
 * no por una limitación técnica real — la `actual` de iOS ofrece
 * `onAbrirExterno` como salida en lugar de reproducir.
 */
@Composable
expect fun VideoPlayerContent(
    url: String,
    onAbrirExterno: () -> Unit,
    modifier: Modifier = Modifier
)
