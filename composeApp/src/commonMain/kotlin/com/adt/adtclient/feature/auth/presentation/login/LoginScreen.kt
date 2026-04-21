package com.adt.adtclient.feature.auth.presentation.login

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.EaseOutCubic
import androidx.compose.animation.core.EaseOutQuart
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import adtclient.composeapp.generated.resources.Res
import adtclient.composeapp.generated.resources.adt_auth
import adtclient.composeapp.generated.resources.license_plate
import androidx.compose.foundation.clickable
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.adt.adtclient.core.ui.components.ErrorDialog
import com.adt.adtclient.core.ui.components.LoadingOverlay
import com.adt.adtclient.core.ui.theme.Brand400
import com.adt.adtclient.core.ui.theme.Brand50
import com.adt.adtclient.core.ui.theme.Brand900
import com.adt.adtclient.core.ui.theme.ErrorDark
import com.adt.adtclient.core.ui.theme.GradientEnd
import com.adt.adtclient.core.ui.theme.GradientStart
import com.adt.adtclient.core.ui.theme.NeutralGray500
import com.adt.adtclient.core.ui.theme.NeutralGray300
import com.adt.adtclient.core.ui.theme.NeutralGray100
import com.adt.adtclient.core.ui.theme.MototaxiTheme
import com.adt.adtclient.core.ui.theme.SuccessDark
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.sp
import com.adt.adtclient.core.ui.theme.Brand500
import com.adt.adtclient.core.ui.theme.Brand600
import com.adt.adtclient.core.ui.theme.Brand700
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
    var isFocused by remember { mutableStateOf(false) }

    // --- Entrance animations ---
    val imageAlpha = remember { Animatable(0f) }
    val imageScale = remember { Animatable(1.08f) }
    val formOffsetY = remember { Animatable(60f) }
    val formAlpha = remember { Animatable(0f) }
    val buttonScale = remember { Animatable(0.92f) }
    val buttonAlpha = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        // 1) Hero image: fade in + subtle zoom-out (Ken Burns style)
        launch {
            imageAlpha.animateTo(1f, tween(800, easing = EaseOutCubic))
        }
        launch {
            imageScale.animateTo(1f, tween(1200, easing = EaseOutQuart))
        }
        // 2) Form section: slide up + fade in (staggered 300ms)
        delay(300)
        launch {
            formAlpha.animateTo(1f, tween(600, easing = EaseOutCubic))
        }
        launch {
            formOffsetY.animateTo(0f, tween(700, easing = FastOutSlowInEasing))
        }
        // 3) Button: scale up + fade in (staggered 600ms from start)
        delay(300)
        launch {
            buttonAlpha.animateTo(1f, tween(500, easing = EaseOutCubic))
        }
        launch {
            buttonScale.animateTo(1f, tween(500, easing = FastOutSlowInEasing))
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Hero image section (40% height) with gradient
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(0.7f)
                    .background(
                        Brush.linearGradient(
                            colors = listOf(GradientStart, GradientEnd),
                            start = Offset(0f, 0f),
                            end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY)
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(Res.drawable.adt_auth),
                    contentDescription = "ADT Auth",
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            alpha = imageAlpha.value
                            scaleX = imageScale.value
                            scaleY = imageScale.value
                        },
                    contentScale = ContentScale.FillBounds
                )
            }

            // White form section overlapping the hero
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(0.3f)
                    .graphicsLayer {
                        alpha = formAlpha.value
                        translationY = formOffsetY.value
                    }
                    .background(
                        Color.White,
                        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
                    )
                    .padding(horizontal = 32.dp, vertical = 28.dp),
                horizontalAlignment = Alignment.Start
            ) {
                Text(
                    text = "Ingresar placa",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = Brand900,
                    textAlign = TextAlign.Start
                )
                Spacer(modifier = Modifier.height(16.dp))
//                Text(
//                    text = "Ingresa la placa de tu mototaxi",
//                    style = MaterialTheme.typography.bodyMedium,
//                    color = NeutralGray500,
//                    textAlign = TextAlign.Center
//                )
//                Spacer(modifier = Modifier.height(32.dp))

                // Plate input field
                val isValid = uiState.isButtonEnabled && uiState.fieldError == null
                val isError = uiState.fieldError != null
                val borderColor = when {
                    isError -> ErrorDark
                    isValid -> SuccessDark
                    isFocused -> Brand400
                    else -> NeutralGray300
                }
                val borderWidth = if (isFocused || isValid || isError) 2.dp else 1.5.dp

                OutlinedTextField(
                    value = uiState.plateInput,
                    onValueChange = onPlateChanged,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .onFocusChanged { isFocused = it.isFocused },
                    placeholder = {
                        Text(
                            text = "ABC123",
                            color = NeutralGray500
                        )
                    },
                    leadingIcon = {
                        Image(
                            painter = painterResource(Res.drawable.license_plate),
                            contentDescription = "License plate icon",
                            modifier = Modifier.size(24.dp)
                        )
                    },
                    trailingIcon = {
                        if (isValid) {
                            Text(
                                text = "✓",
                                color = SuccessDark,
                                fontWeight = FontWeight.Bold
                            )
                        } else if (isError) {
                            Text(
                                text = "✗",
                                color = ErrorDark,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    },
                    isError = isError,
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Characters,
                        imeAction = ImeAction.Done
                    ),
                    keyboardActions = KeyboardActions(
                        onDone = {
                            focusManager.clearFocus()
                            onLoginClicked()
                        }
                    ),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = borderColor,
                        unfocusedBorderColor = borderColor,
                        errorBorderColor = ErrorDark,
                        focusedContainerColor = if (isFocused) Brand50 else NeutralGray100,
                        unfocusedContainerColor = NeutralGray100,
                        errorContainerColor = Color(0xFFFFF5F5)
                    )
                )

                // Field error message
                if (uiState.fieldError != null) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = uiState.fieldError,
                        style = MaterialTheme.typography.labelSmall,
                        color = ErrorDark,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Login button
                Button(
                    onClick = {
                        focusManager.clearFocus()
                        onLoginClicked()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .graphicsLayer {
                            alpha = buttonAlpha.value
                            scaleX = buttonScale.value
                            scaleY = buttonScale.value
                        },
                    enabled = uiState.isButtonEnabled && !uiState.isLoading,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Brand600,
                    )
                ) {
                    Text(
                        text = if (uiState.isLoading) "CARGANDO..." else "Ingresar",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }

            }
        }

        // Loading overlay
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
private fun PreviewLoginScreenError() {
    MototaxiTheme {
        LoginContent(
            uiState = LoginViewModel.LoginUiState(
                plateInput = "AB",
                fieldError = "Formato de placa inválido"
            ),
            showGlobalError = null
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

@Preview
@Composable
private fun PreviewLoginScreenGlobalError() {
    MototaxiTheme {
        LoginContent(
            uiState = LoginViewModel.LoginUiState(
                plateInput = "ABC123",
                isButtonEnabled = true
            ),
            showGlobalError = "No se pudo conectar al servidor"
        )
    }
}
