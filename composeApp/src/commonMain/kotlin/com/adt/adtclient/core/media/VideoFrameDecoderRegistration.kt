package com.adt.adtclient.core.media

import coil3.ComponentRegistry

/**
 * Registra el decoder de frames de video en el `ImageLoader` global de Coil
 * (ver `setSingletonImageLoaderFactory` en `App.kt`) para que `AsyncImage`
 * pueda mostrar una miniatura real de un video igual que si fuera una foto
 * — usado por `EvidenciaTile` en `ReporteDetalleScreen` para la evidencia de
 * reportes de incidentes (a pedido explícito del usuario: "en video no
 * tenemos preview").
 *
 * `expect`/`actual` porque el decoder (`coil3.video.VideoFrameDecoder`) solo
 * existe para Android — envuelve `android.media.MediaMetadataRetriever`, no
 * hay equivalente cross-platform en Coil3. La `actual` de iOS es un no-op
 * (`AsyncImage` con una URL de video ahí simplemente no muestra nada, mismo
 * fallback silencioso que ya usa el resto de este proyecto para imágenes que
 * no cargan).
 */
expect fun ComponentRegistry.Builder.addVideoFrameDecoder(): ComponentRegistry.Builder
