package com.adt.adtclient.feature.auth.presentation.splash

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import adtclient.composeapp.generated.resources.Res
import adtclient.composeapp.generated.resources.adt_logo_transparent
import androidx.compose.foundation.layout.padding
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.painterResource

private val splashPhrases = listOf(
    "Tu esfuerzo de hoy construye el éxito de mañana",
    "Confía en el proceso, los resultados llegarán",
    "El futuro pertenece a quienes luchan por él",
    "Cada paso cuenta, sigue adelante con fuerza"
)

@Composable
fun SplashScreen(
    viewModel: SplashViewModel,
    onNavigateToHome: () -> Unit,
    onNavigateToLogin: () -> Unit,
    onForceUpdate: (String) -> Unit,
    onMaintenance: (String) -> Unit
) {
    val destination by viewModel.destination.collectAsStateWithLifecycle()
    val showError = destination is SplashViewModel.SplashDestination.NetworkError

    Box(modifier = Modifier.fillMaxSize()) {
        SplashContent(isLoading = destination == null)

        // Connection error banner — slides up from bottom
        AnimatedVisibility(
            visible = showError,
            enter = slideInVertically(
                initialOffsetY = { it },
                animationSpec = tween(durationMillis = 400)
            ) + fadeIn(tween(300)),
            exit = slideOutVertically(
                targetOffsetY = { it },
                animationSpec = tween(durationMillis = 300)
            ) + fadeOut(tween(200)),
            modifier = Modifier.align(Alignment.BottomCenter)
        ) {
            ConnectionErrorBanner(
                onRetry = { viewModel.checkVersionAndSession() }
            )
        }
    }

    // Reactive navigation based on destination
    LaunchedEffect(destination) {
        when (val dest = destination) {
            is SplashViewModel.SplashDestination.Home -> onNavigateToHome()
            is SplashViewModel.SplashDestination.Login -> onNavigateToLogin()
            is SplashViewModel.SplashDestination.ForceUpdate -> onForceUpdate(dest.storeUrl)
            is SplashViewModel.SplashDestination.Maintenance -> onMaintenance(dest.message)
            is SplashViewModel.SplashDestination.SoftUpdate -> {
                // TODO: Show soft update banner then continue
                onNavigateToLogin()
            }
            is SplashViewModel.SplashDestination.NetworkError -> {
                // Handled by the banner above
            }
            null -> { /* Loading — show splash animation */ }
        }
    }
}

@Composable
private fun ConnectionErrorBanner(onRetry: () -> Unit) {
    val accentGreen = Color(0xFF6D3BD9)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 32.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Tenemos un problema de conexión",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFF212121),
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Conéctate a una red y vuelve a intentarlo.",
                style = MaterialTheme.typography.bodyMedium,
                color = Color(0xFF757575),
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(20.dp))
            OutlinedButton(
                onClick = onRetry,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.5.dp, accentGreen),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = accentGreen
                )
            ) {
                Text(
                    text = "Reintentar",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(vertical = 4.dp)
                )
            }
        }
    }
}

@Composable
private fun SplashContent(isLoading: Boolean) {
    // Phrase rotation
    var phraseIndex by remember { mutableIntStateOf(0) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(3000L)
            phraseIndex = (phraseIndex + 1) % splashPhrases.size
        }
    }

    // Logo pulse animation
    val infiniteTransition = rememberInfiniteTransition(label = "logoPulse")
    val logoScale by infiniteTransition.animateFloat(
        initialValue = 0.92f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1500),
            repeatMode = RepeatMode.Reverse
        ),
        label = "logoScale"
    )
    val logoAlpha by infiniteTransition.animateFloat(
        initialValue = 0.85f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1500),
            repeatMode = RepeatMode.Reverse
        ),
        label = "logoAlpha"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.linearGradient(
                    colors = listOf(Color(0xFF6D3BD9), Color(0xFF6D3BD9)),
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier.size(200.dp),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(Res.drawable.adt_logo_transparent),
                    contentDescription = "ADT Logo",
                    modifier = Modifier
                        .size(260.dp)
                        .scale(logoScale)
                        .graphicsLayer { alpha = logoAlpha }
                )
            }
            Spacer(modifier = Modifier.height(24.dp))

//            AnimatedContent(
//                modifier = Modifier.padding(horizontal = 24.dp),
//                targetState = phraseIndex,
//                transitionSpec = {
//                    (slideInVertically { it } + fadeIn(tween(500)))
//                        .togetherWith(slideOutVertically { -it } + fadeOut(tween(300)))
//                },
//                label = "phraseAnimation"
//            ) { index ->
//                Text(
//                    text = splashPhrases[index],
//                    style = MaterialTheme.typography.bodyLarge,
//                    color = Color.White.copy(alpha = 0.8f),
//                    textAlign = TextAlign.Center,
//                )
//            }

//            Spacer(modifier = Modifier.height(32.dp))
            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(24.dp),
                    color = Color.White.copy(alpha = 0.6f),
                    strokeWidth = 2.dp
                )
            }
        }
    }
}

@Preview
@Composable
private fun PreViewSplashScreen() {
    SplashContent(isLoading = true)
}