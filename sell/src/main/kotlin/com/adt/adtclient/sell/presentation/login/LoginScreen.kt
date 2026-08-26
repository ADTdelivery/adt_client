package com.adt.adtclient.sell.presentation.login

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import com.adt.adtclient.sell.domain.model.LoginResult
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.adt.adtclient.sell.R
import com.adt.adtclient.sell.ui.theme.AdtcorporationTheme

private val AdtPrimary = Color(0xFF1A237E)
private val AdtBackground = Color(0xFFF8F9FE)
private val TextSecondary = Color(0xFF757575)

@Composable
fun LoginScreen(viewModel: LoginViewModel, onLoginSuccess: (LoginResult) -> Unit = {}) {
    val state = viewModel.uiState.collectAsState()
    val ui = state.value

    if (ui.success != null) {
        onLoginSuccess(ui.success)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AdtBackground)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(60.dp))

        // App Icon Card
        Card(
            modifier = Modifier.size(100.dp),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Image(
                    painter = painterResource(R.drawable.logadt),
                    contentDescription = "Logo",
                    modifier = Modifier.size(70.dp)
                )
            }
        }

        Spacer(Modifier.height(32.dp))

        // Main Title
        Text(
            text = "Corporación ADT",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = AdtPrimary,
            textAlign = TextAlign.Center
        )

        Spacer(Modifier.height(8.dp))

        // Subtitle
        Text(
            text = "Gestión de Préstamos",
            fontSize = 20.sp,
            fontWeight = FontWeight.Medium,
            color = Color(0xFF424242),
            textAlign = TextAlign.Center
        )

        Spacer(Modifier.height(60.dp))

        // Email Label
        Text(
            text = "CORREO ELECTRÓNICO",
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.fillMaxWidth(),
            color = TextSecondary
        )

        Spacer(Modifier.height(8.dp))

        // Email Field
        OutlinedTextField(
            value = ui.username,
            onValueChange = { viewModel.onUsernameChanged(it) },
            placeholder = {
                Text(
                    text = "nombre@ejemplo.com",
                    color = Color(0xFFBDBDBD),
                    fontSize = 15.sp
                )
            },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Filled.MailOutline,
                    contentDescription = null,
                    tint = Color(0xFF9E9E9E)
                )
            },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = AdtPrimary,
                unfocusedBorderColor = Color(0xFFE0E0E0),
                focusedContainerColor = Color.White,
                unfocusedContainerColor = Color.White
            )
        )

        Spacer(Modifier.height(24.dp))

        // Password Label and Forgot
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "CONTRASEÑA",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = TextSecondary
            )
        }

        Spacer(Modifier.height(8.dp))

        // Password Field
        OutlinedTextField(
            value = ui.password,
            onValueChange = { viewModel.onPasswordChanged(it) },
            placeholder = {
                Text(
                    text = "••••••••",
                    color = Color(0xFFBDBDBD)
                )
            },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Filled.LockOpen,
                    contentDescription = null,
                    tint = Color(0xFF9E9E9E)
                )
            },
            trailingIcon = {
                IconButton(onClick = { viewModel.togglePasswordVisibility() }) {
                    Icon(
                        imageVector = if (ui.isPasswordVisible) Icons.Filled.Visibility else Icons.Filled.VisibilityOff,
                        contentDescription = null,
                        tint = Color(0xFFBDBDBD)
                    )
                }
            },
            visualTransformation = if (ui.isPasswordVisible)
                VisualTransformation.None
            else
                PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = AdtPrimary,
                unfocusedBorderColor = Color(0xFFE0E0E0),
                focusedContainerColor = Color.White,
                unfocusedContainerColor = Color.White
            )
        )

        Spacer(Modifier.height(40.dp))

        // Login Button
        Button(
            onClick = { viewModel.onLoginClicked(db = "odoov15") },
            enabled = ui.isValid && !ui.isLoading,
            modifier = Modifier
                .fillMaxWidth()
                .height(60.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = AdtPrimary,
                contentColor = Color.White,
                disabledContainerColor = AdtPrimary.copy(alpha = 0.6f),
                disabledContentColor = Color.White
            ),
            elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp)
        ) {
            if (ui.isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(24.dp),
                    strokeWidth = 2.dp,
                    color = Color.White
                )
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Entrar al Sistema",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.weight(1f))
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }

        // Error Message
        ui.errorMessage?.let { msg ->
            Spacer(Modifier.height(16.dp))
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFFEBEE)),
                shape = RoundedCornerShape(12.dp)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Filled.Warning, null, tint = Color.Red)
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(text = msg, color = Color.Red, fontSize = 14.sp)
                }
            }
        }

        Spacer(Modifier.weight(1f))

        // Security Badge Footer
        Row(
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(bottom = 32.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.Shield,
                contentDescription = null,
                tint = Color(0xFFBDBDBD),
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "CONEXIÓN SEGURA",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFFBDBDBD),
                letterSpacing = 1.sp
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun LoginScreenPreview() {
    AdtcorporationTheme {
        // Since we can't easily mock the ViewModel here without more setup,
        // this is just a placeholder to show the layout would work.
    }
}
