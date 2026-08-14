package com.adt.adtclient.feature.incidentreport.presentation

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.adt.adtclient.core.ui.UiState
import com.adt.adtclient.core.ui.components.ErrorFullScreen
import com.adt.adtclient.core.ui.components.LoadingOverlay
import com.adt.adtclient.core.ui.theme.Brand100
import com.adt.adtclient.core.ui.theme.Brand900
import com.adt.adtclient.core.ui.theme.NeutralGray500
import com.adt.adtclient.core.ui.theme.NeutralGray900
import com.adt.adtclient.core.ui.theme.NeutralWhite
import com.adt.adtclient.core.ui.theme.WarningLight
import com.adt.adtclient.core.ui.theme.WarningDark
import com.adt.adtclient.domain.model.incidentreport.Categoria
import com.adt.adtclient.domain.model.incidentreport.FlujoCategoria

/** Paso 0 (secc. 3): elegir categoría define si el formulario será RAPIDO o COMPLETO. */
@Composable
fun IncidentCategoriesScreen(
    viewModel: IncidentCategoriesViewModel,
    onBack: () -> Unit,
    onCategoriaSelected: (Categoria) -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Column(modifier = Modifier.fillMaxSize()) {
        IncidentTopBar(
            title = "¿Qué quieres reportar?",
            subtitle = "Elegí la categoría que mejor describe el incidente",
            onBack = onBack
        )

        when (val s = state) {
            is UiState.Loading, UiState.Idle -> LoadingOverlay(isVisible = true, message = "Cargando categorías…")
            is UiState.Error -> ErrorFullScreen(message = s.message, onRetry = { viewModel.load() })
            is UiState.Success -> {
                if (s.data.isEmpty()) {
                    Text(
                        "No hay categorías disponibles en este momento.",
                        modifier = Modifier.padding(24.dp),
                        color = NeutralGray500
                    )
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(s.data, key = { it.id }) { categoria ->
                            CategoriaCard(categoria = categoria, onClick = { onCategoriaSelected(categoria) })
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CategoriaCard(categoria: Categoria, onClick: () -> Unit) {
    val esRapido = categoria.flujo == FlujoCategoria.RAPIDO
    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = NeutralWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(categoria.nombre, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = NeutralGray900)
                Spacer(Modifier.height(6.dp))
                StatusPill(
                    text = if (esRapido) "Rápido" else "Completo",
                    background = if (esRapido) WarningLight else Brand100,
                    foreground = if (esRapido) WarningDark else Brand900
                )
            }
            Text("›", style = MaterialTheme.typography.headlineSmall, color = NeutralGray500)
        }
    }
}
