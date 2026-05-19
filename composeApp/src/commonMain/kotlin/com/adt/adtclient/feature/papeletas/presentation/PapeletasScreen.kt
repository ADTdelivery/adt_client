package com.adt.adtclient.feature.papeletas.presentation

import adtclient.composeapp.generated.resources.Res
import adtclient.composeapp.generated.resources.left_arrow
import adtclient.composeapp.generated.resources.license_plate
import adtclient.composeapp.generated.resources.transport
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.adt.adtclient.core.platform.PlatformActions
import com.adt.adtclient.core.ui.UiState
import com.adt.adtclient.core.ui.components.AppHeader
import com.adt.adtclient.core.ui.components.ErrorFullScreen
import com.adt.adtclient.core.ui.components.LoadingOverlay
import com.adt.adtclient.core.ui.theme.Brand800
import com.adt.adtclient.core.ui.theme.Brand400
import com.adt.adtclient.core.ui.theme.MototaxiTheme
import com.adt.adtclient.core.ui.theme.NeutralWhite
import com.adt.adtclient.core.ui.theme.PurpleDark
import com.adt.adtclient.core.ui.theme.SuccessDark
import com.adt.adtclient.domain.model.Papeleta
import kotlinx.coroutines.flow.collectLatest
import org.jetbrains.compose.resources.painterResource

@Composable
fun PapeletasScreen(
	viewModel: PapeletasViewModel,
	onNavigateToLogin: () -> Unit,
	customerName: String,
	onBack: () -> Unit,
	onNavigateToCreate: () -> Unit,
	unreadCount: Int = 0
) {
	val uiState by viewModel.uiState.collectAsStateWithLifecycle()

	LaunchedEffect(Unit) { viewModel.loadPapeletas() }
	LaunchedEffect(Unit) { viewModel.navigateToLogin.collectLatest { onNavigateToLogin() } }

	Column(modifier = Modifier.fillMaxSize().background(NeutralWhite).padding(top = 48.dp)) {
		// Title Bar
		Row(
			modifier = Modifier
				.fillMaxWidth()
				.padding(horizontal = 16.dp, vertical = 8.dp),
			verticalAlignment = Alignment.CenterVertically
		) {
			Image(
				painter = painterResource(Res.drawable.left_arrow),
				contentDescription = "Regresar",
				modifier = Modifier
					.size(24.dp)
					.clickable { onBack() }
					.padding(4.dp)
			)
			Spacer(modifier = Modifier.width(8.dp))
			Text(
				text = "Papeletas",
				style = MaterialTheme.typography.titleLarge,
				fontWeight = FontWeight.Bold,
				color = Brand800,
				modifier = Modifier.weight(1f)
			)
		}

		when (val state = uiState) {
			is UiState.Loading -> LoadingOverlay(isVisible = true, message = "CARGANDO PAPELETAS")
			is UiState.Error -> ErrorFullScreen(
				title = "Error",
				message = state.message ?: "",
				onRetry = { viewModel.loadPapeletas() }
			)
			is UiState.Success -> {
				PapeletasList(
					papeletas = state.data,
					onNavigateToCreate = onNavigateToCreate
				)
			}
			is UiState.Idle -> {}
		}
	}
}

@Composable
private fun PapeletasList(
	papeletas: List<Papeleta>,
	onNavigateToCreate: () -> Unit
) {
	LazyColumn(
		modifier = Modifier.fillMaxSize().padding(16.dp),
		verticalArrangement = Arrangement.spacedBy(12.dp)
	) {
		item {
			Column(
				modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
				horizontalAlignment = Alignment.CenterHorizontally
			) {
				// Banner Image (Simulating the maintenance banner)
				Card(
					modifier = Modifier.fillMaxWidth().height(200.dp),
					shape = RoundedCornerShape(16.dp)
				) {
					Box(modifier = Modifier.fillMaxSize()) {
//						Image(
//							painter = painterResource(Res.drawable.transport), // Using transport as placeholder
//							contentDescription = null,
//							modifier = Modifier.fillMaxSize().alpha(0.1f),
//							contentScale = androidx.compose.ui.layout.ContentScale.Crop
//						)
						// Centered text or emoji to simulate banner content if no real banner image
						Text(
							text = "📑",
							fontSize = 80.sp,
							modifier = Modifier.align(Alignment.Center)
						)
						Text(
							text = "Mantén tus papeletas al día",
							modifier = Modifier.align(Alignment.BottomCenter).padding(16.dp),
							style = MaterialTheme.typography.titleMedium,
							fontWeight = FontWeight.Bold,
							color = Brand800
						)
					}
				}

				Spacer(modifier = Modifier.height(16.dp))

				Button(
					onClick = onNavigateToCreate,
					modifier = Modifier
						.fillMaxWidth()
						.padding(horizontal = 16.dp),
					shape = RoundedCornerShape(28.dp),
					colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6D3BD9))
				) {
					Text(
						text = "+ Registrar Papeleta",
						fontSize = 16.sp,
						fontWeight = FontWeight.SemiBold,
						color = Color.White
					)
				}

				Spacer(modifier = Modifier.height(24.dp))

				Text(
					text = "Historial (${papeletas.size} registros)",
					style = MaterialTheme.typography.titleMedium,
					fontWeight = FontWeight.Bold,
					color = Brand800,
					modifier = Modifier.fillMaxWidth()
				)
			}
		}

		items(papeletas, key = { it.id }) { p ->
			PapeletaCard(p)
		}
	}
}

@Composable
private fun PapeletaCard(p: Papeleta) {
	Card(
		modifier = Modifier
			.fillMaxWidth()
			.padding(horizontal = 4.dp),
		colors = CardDefaults.cardColors(containerColor = Color.White),
		elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
		shape = RoundedCornerShape(12.dp)
	) {
		Row(
			modifier = Modifier
				.fillMaxWidth()
				.padding(16.dp),
			verticalAlignment = Alignment.CenterVertically,
			horizontalArrangement = Arrangement.SpaceBetween
		) {
			Row(verticalAlignment = Alignment.CenterVertically) {
				Box(
					modifier = Modifier
						.size(44.dp)
						.clip(CircleShape)
						.background(PurpleDark.copy(alpha = 0.1f)),
					contentAlignment = Alignment.Center
				) {
					Image(
						painter = painterResource(Res.drawable.license_plate),
						contentDescription = null,
						modifier = Modifier.size(24.dp),
						colorFilter = ColorFilter.tint(PurpleDark)
					)
				}

				Spacer(modifier = Modifier.width(16.dp))

				Column {
					Text(
						text = "N° ${p.numero}",
						style = MaterialTheme.typography.bodyLarge,
						fontWeight = FontWeight.Bold,
						color = Brand800
					)
					Text(
						text = p.fecha,
						style = MaterialTheme.typography.bodySmall,
						color = Color.Gray
					)
				}
			}

			Box(
				modifier = Modifier
					.size(24.dp)
					.clip(CircleShape)
					.background(SuccessDark.copy(alpha = 0.12f)),
				contentAlignment = Alignment.Center
			) {
				Text(
					text = "✓",
					fontSize = 14.sp,
					fontWeight = FontWeight.Bold,
					color = SuccessDark
				)
			}
		}
	}
}

@Preview(showBackground = true)
@Composable
fun PreviewPapeletasScreenSuccess() {
	val samplePapeletas = listOf(
		Papeleta(1L, "P-12345", "2024-05-01", 150.0, 10L, 1, listOf("https://example.com/foto1.jpg")),
		Papeleta(2L, "P-67890", "2024-05-10", 80.0, 10L, 0, emptyList())
	)

	MototaxiTheme {
		Column(modifier = Modifier.fillMaxSize().background(NeutralWhite).padding(top = 48.dp)) {
			PapeletasList(
				papeletas = samplePapeletas,
				onNavigateToCreate = {}
			)
		}
	}
}

@Preview(showBackground = true)
@Composable
fun PreviewPapeletasScreenEmpty() {
	MototaxiTheme {
		Column(modifier = Modifier.fillMaxSize().background(NeutralWhite).padding(top = 48.dp)) {
			PapeletasList(
				papeletas = emptyList(),
				onNavigateToCreate = {}
			)
		}
	}
}
