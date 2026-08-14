package com.adt.adtclient.feature.incidentreport.presentation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.adt.adtclient.domain.model.incidentreport.ReporteResumen

/**
 * Vista "Mapa" del feed de reportes (a pedido explícito del usuario, junto a
 * "Todos"/"Cerca de mí" en `IncidentReportListScreen`): un pin por reporte,
 * tocar uno dispara `onReporteClick` (que en la pantalla lo abre en un
 * bottom sheet expandible, no en la navegación de pantalla completa que ya
 * usa la tarjeta de la lista — mismo reporte, presentación distinta).
 *
 * `expect`/`actual` en vez del patrón de interfaz+Koin que usa el resto de
 * abstracciones por plataforma de este proyecto (`PlatformActions`,
 * `LocationProvider`): acá alcanza con una función `@Composable`, no hace
 * falta un objeto inyectable. Es el primer uso de este patrón en el
 * proyecto — si te resulta raro comparado con el resto, es a propósito, no
 * un descuido de consistencia.
 *
 * Solo Android tiene una implementación real (Google Maps Compose — el
 * proyecto no tiene ningún SDK de mapas para iOS, y iOS no tiene CocoaPods/
 * SPM configurado para meter uno, más los bugs de compilación preexistentes
 * de ese target que ya están documentados aparte). La `actual` de iOS es un
 * placeholder informativo, no un mapa real — decisión explícita del usuario
 * tras preguntarle, no algo pendiente de "completar después" sin más.
 */
@Composable
expect fun ReportesMapaContent(
    reportes: List<ReporteResumen>,
    categoriasPorId: Map<Int, String>,
    onReporteClick: (ReporteResumen, categoriaNombre: String?) -> Unit,
    modifier: Modifier = Modifier
)
