package com.adt.adtclient.feature.auth.presentation.login

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.EaseOutCubic
import androidx.compose.animation.core.EaseOutQuart
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.em
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import coil3.compose.LocalPlatformContext
import coil3.request.CachePolicy
import coil3.request.ImageRequest
import adtclient.composeapp.generated.resources.Res
import adtclient.composeapp.generated.resources.adt_auth
import adtclient.composeapp.generated.resources.adt_auth_v1
import adtclient.composeapp.generated.resources.adt_logo_transparent
import adtclient.composeapp.generated.resources.dashboard
import adtclient.composeapp.generated.resources.guaranteed
import adtclient.composeapp.generated.resources.secure
import com.adt.adtclient.core.ui.components.ErrorDialog
import com.adt.adtclient.core.ui.components.LoadingOverlay
import com.adt.adtclient.core.ui.theme.Brand50
import com.adt.adtclient.core.ui.theme.Brand600
import com.adt.adtclient.core.ui.theme.Brand700
import com.adt.adtclient.core.ui.theme.Brand900
import com.adt.adtclient.core.ui.theme.MototaxiTheme
import com.adt.adtclient.core.ui.theme.NeutralGray500
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource

@Composable
fun LoginScreen(
    viewModel: LoginViewModel,
    onNavigateToHome: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var showGlobalError by remember { mutableStateOf<String?>(null) }

    // Collect global errors
    LaunchedEffect(Unit) {
        viewModel.globalError.collectLatest { message ->
            showGlobalError = message
        }
    }

    // Navigate to Home when login succeeds
    LaunchedEffect(uiState.navigateToHome) {
        if (uiState.navigateToHome) {
            viewModel.onNavigateToHomeConsumed()
            onNavigateToHome()
        }
    }

    LoginContent(
        uiState = uiState,
        showGlobalError = showGlobalError,
        onPlateChanged = viewModel::onPlateChanged,
        onLoginClicked = viewModel::onLoginClicked,
        onGlobalErrorDismiss = { showGlobalError = null },
        onGlobalErrorRetry = {
            showGlobalError = null
            viewModel.onLoginClicked()
        }
    )
}

@Composable
fun LoginContent(
    uiState: LoginViewModel.LoginUiState,
    showGlobalError: String? = null,
    onPlateChanged: (String) -> Unit = {},
    onLoginClicked: () -> Unit = {},
    onGlobalErrorDismiss: () -> Unit = {},
    onGlobalErrorRetry: () -> Unit = {}
) {
    val focusManager = LocalFocusManager.current
    val uriHandler = LocalUriHandler.current
    var isFocused by remember { mutableStateOf(false) }

    // --- Entrance animations ---
    val imageAlpha = remember { Animatable(0f) }
    val imageScale = remember { Animatable(1.08f) }
    val cardOffsetY = remember { Animatable(100f) }
    val cardAlpha = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        launch {
            imageAlpha.animateTo(1f, tween(1000, easing = EaseOutCubic))
        }
        launch {
            imageScale.animateTo(1f, tween(1500, easing = EaseOutQuart))
        }
        delay(400)
        launch {
            cardAlpha.animateTo(1f, tween(800, easing = EaseOutCubic))
        }
        launch {
            cardOffsetY.animateTo(0f, tween(1000, easing = FastOutSlowInEasing))
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(Color.White)) {
        // 1. Hero Image Background (Top half)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.40f)
        ) {
            if (uiState.heroImageUrl != null) {
                val platformContext = LocalPlatformContext.current
                AsyncImage(
                    model = remember(uiState.heroImageUrl) {
                        ImageRequest.Builder(platformContext)
                            .data(uiState.heroImageUrl)
                            .memoryCachePolicy(CachePolicy.DISABLED)
                            .diskCachePolicy(CachePolicy.DISABLED)
                            .build()
                    },
                    contentDescription = null,
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            alpha = imageAlpha.value
                            scaleX = imageScale.value
                            scaleY = imageScale.value
                        },
                    contentScale = ContentScale.Crop
                )
            } else {
                Image(
                    painter = painterResource(Res.drawable.adt_auth),
                    contentDescription = null,
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            alpha = imageAlpha.value
                            scaleX = imageScale.value
                            scaleY = imageScale.value
                        },
                    contentScale = ContentScale.Crop
                )
            }
        }

        // 2. Main Content Card
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.64f)
                .align(Alignment.BottomCenter)
                .graphicsLayer {
                    translationY = cardOffsetY.value
                    alpha = cardAlpha.value
                },
            shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
            color = Color.White,
            shadowElevation = 16.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 32.dp, vertical = 32.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Tu esfuerzo merece\nrespaldo",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = Brand900,
                    textAlign = TextAlign.Center,
                    lineHeight = 34.sp
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "Ingresa la placa de tu mototaxi",
                    style = MaterialTheme.typography.bodyMedium,
                    color = NeutralGray500
                )

                Spacer(modifier = Modifier.height(40.dp))

                // Input Section
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "PLACA DEL VEHÍCULO",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color.Gray,
                        letterSpacing = 0.05.em
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = uiState.plateInput,
                        onValueChange = onPlateChanged,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(60.dp)
                            .onFocusChanged { isFocused = it.isFocused },
                        placeholder = {
                            Text(text = "Ej: ABC123", color = Color.Gray.copy(alpha = 0.5f))
                        },
//                        leadingIcon = {
//                            Surface(
//                                modifier = Modifier.padding(start = 12.dp).size(28.dp),
//                                shape = RoundedCornerShape(6.dp),
//                                color = Brand600
//                            ) {
//                                Box(contentAlignment = Alignment.Center) {
//                                    Text("123", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
//                                }
//                            }
//                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(
                            capitalization = KeyboardCapitalization.Characters,
                            imeAction = ImeAction.Done
                        ),
                        keyboardActions = KeyboardActions(onDone = {
                            focusManager.clearFocus()
                            onLoginClicked()
                        }),
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Brand600,
                            unfocusedBorderColor = Color.Transparent,
                            focusedContainerColor = Brand50,
                            unfocusedContainerColor = Brand50,
                            cursorColor = Brand600
                        )
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Action Button
                val gradient = Brush.horizontalGradient(listOf(Brand600, Brand700))
                Button(
                    onClick = {
                        focusManager.clearFocus()
                        onLoginClicked()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(58.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(gradient),
                    enabled = uiState.isButtonEnabled && !uiState.isLoading,
                    shape = RoundedCornerShape(24.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.Transparent,
                        disabledContainerColor = Brand600.copy(alpha = 0.5f)
                    )
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = if (uiState.isLoading) "CARGANDO..." else "INGRESAR",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            letterSpacing = 1.sp
                        )
                        if (!uiState.isLoading) {
                            Spacer(Modifier.width(8.dp))
                            Text("→", color = Color.White, fontSize = 20.sp)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Footer links
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(text = "¿No estás registrado? ", fontSize = 14.sp, color = Color.Gray)
                    Text(
                        text = "Únete a la flota",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = Brand600,
                        modifier = Modifier.clickable { 
                            uriHandler.openUri("https://www.facebook.com/profile.php?id=61581656594339")
                        }
                    )
                }

                Spacer(modifier = Modifier.weight(1f))

                // Value Props Footer
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    FeatureItem(resource = Res.drawable.secure, label = "SEGURO")
                    FeatureItem(resource = Res.drawable.guaranteed, label = "OFICIAL")
                    FeatureItem(resource = Res.drawable.dashboard, label = "RÁPIDO")
                }
            }
        }

        // Overlays
        LoadingOverlay(
            isVisible = uiState.isLoading,
            message = "VERIFICANDO PLACA"
        )

        // Global error dialog
        if (showGlobalError != null) {
            ErrorDialog(
                title = "Algo salió mal",
                message = showGlobalError,
                confirmText = "Reintentar",
                dismissText = "Cancelar",
                onConfirm = onGlobalErrorRetry,
                onDismiss = onGlobalErrorDismiss
            )
        }
    }
}

@Composable
private fun FeatureItem(resource: DrawableResource, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Surface(
            modifier = Modifier.size(44.dp),
            shape = CircleShape,
            color = Brand50
        ) {
            Box(contentAlignment = Alignment.Center) {
                Image(
                    painter = painterResource(resource),
                    contentDescription = null,
                    modifier = Modifier.size(24.dp),
                    contentScale = ContentScale.FillBounds,
                    colorFilter = androidx.compose.ui.graphics.ColorFilter.tint(Brand600)
                )
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = label,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = Color.Gray
        )
    }
}

@Preview
@Composable
private fun PreviewLoginScreenDefault() {
    MototaxiTheme {
        LoginContent(
            uiState = LoginViewModel.LoginUiState()
        )
    }
}

@Preview
@Composable
private fun PreviewLoginScreenWithPlate() {
    MototaxiTheme {
        LoginContent(
            uiState = LoginViewModel.LoginUiState(
                plateInput = "ABC123",
                isButtonEnabled = true
            )
        )
    }
}

@Preview
@Composable
private fun PreviewLoginScreenLoading() {
    MototaxiTheme {
        LoginContent(
            uiState = LoginViewModel.LoginUiState(
                plateInput = "ABC123",
                isButtonEnabled = true,
                isLoading = true
            )
        )
    }
}
