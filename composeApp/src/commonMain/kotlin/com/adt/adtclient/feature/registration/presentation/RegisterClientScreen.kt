package com.adt.adtclient.feature.registration.presentation

import adtclient.composeapp.generated.resources.Res
import adtclient.composeapp.generated.resources.camera
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.adt.adtclient.core.platform.PlatformActions
import com.adt.adtclient.core.ui.components.ErrorDialog
import com.adt.adtclient.core.ui.components.LoadingOverlay
import com.adt.adtclient.core.ui.theme.Brand50
import com.adt.adtclient.core.ui.theme.Brand600
import com.adt.adtclient.core.ui.theme.Brand700
import com.adt.adtclient.core.ui.theme.Brand900
import com.adt.adtclient.core.ui.theme.ErrorDark
import com.adt.adtclient.core.ui.theme.NeutralGray300
import com.adt.adtclient.core.ui.theme.NeutralGray500
import com.adt.adtclient.core.ui.theme.SuccessDark
import com.adt.adtclient.core.ui.theme.SuccessLight
import com.adt.adtclient.util.formatDateDisplay
import com.adt.adtclient.util.nowEpochMillis
import org.jetbrains.compose.resources.painterResource

private const val TOTAL_STEPS = 4

/**
 * Flujo de registro de cliente, alcanzable desde el login ("¿No estás
 * registrado? Únete a la flota" — reemplaza al link de Facebook que tenía
 * antes). Orquestado como un wizard de 4 secciones en vez de un formulario
 * largo de un solo scroll — pedido explícito del usuario: primero todos los
 * datos (personales, cuenta, ubicación), la foto de identificación al
 * final. La sección "Crea tu cuenta" (correo + contraseña) es la que
 * realmente habilita el login — sin ella el registro no crea nada usable.
 *
 * Backend real desde 2026-08-25 (`RegisterClienteRepository` →
 * `POST /v1/customers/register`, ver
 * `context/registrar-cliente-servicios-implementados.md`) — el registro deja
 * al usuario logueado de una (token guardado en `SessionManager`, sesión de
 * "invitado" real, no simulada). Al terminar (`onRegistered`) navega directo
 * a Home, pedido explícito del usuario. Home puede seguir viéndose sin datos
 * de préstamo/vehículo para un invitado — eso es esperado (no tiene
 * vehículo todavía), no un bug de esta pantalla.
 */
@Composable
fun RegisterClientScreen(
    viewModel: RegisterClientViewModel,
    platformActions: PlatformActions,
    onExit: () -> Unit,
    onRegistered: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    if (uiState.submitSuccess) {
        // Distinto de `onExit` (cancelar/volver al login): un registro
        // exitoso lleva directo a Home, pedido explícito del usuario. Ver
        // doc comment de arriba — sin backend real todavía no hay
        // token/sesión genuina detrás de esto.
        RegisterSuccessScreen(onDone = onRegistered)
        return
    }

    Box(modifier = Modifier.fillMaxSize().background(Color.White)) {
        Column(modifier = Modifier.fillMaxSize()) {
            RegisterStepHeader(
                stepIndex = uiState.step.ordinal + 1,
                totalSteps = TOTAL_STEPS,
                title = when (uiState.step) {
                    RegisterStep.DATOS_PERSONALES -> "Tus datos"
                    RegisterStep.CUENTA -> "Crea tu cuenta"
                    RegisterStep.UBICACION -> "¿Dónde vives?"
                    RegisterStep.FOTO -> "Tu selfie"
                },
                subtitle = when (uiState.step) {
                    RegisterStep.DATOS_PERSONALES -> "Cuéntanos quién eres"
                    RegisterStep.CUENTA -> "Con esto vas a iniciar sesión"
                    RegisterStep.UBICACION -> "Provincia y distrito de residencia"
                    RegisterStep.FOTO -> "Tómate una selfie para verificar tu identidad"
                },
                onBack = {
                    if (!viewModel.goBack()) onExit()
                }
            )

            AnimatedContent(
                modifier = Modifier.weight(1f),
                targetState = uiState.step,
                transitionSpec = {
                    val forward = targetState.ordinal >= initialState.ordinal
                    val enter = androidx.compose.animation.slideInHorizontally(
                        animationSpec = tween(280)
                    ) { width -> if (forward) width else -width } + fadeIn(tween(280))
                    val exit = androidx.compose.animation.slideOutHorizontally(
                        animationSpec = tween(280)
                    ) { width -> if (forward) -width else width } + fadeOut(tween(280))
                    enter.togetherWith(exit)
                },
                label = "register-step"
            ) { step ->
                when (step) {
                    RegisterStep.DATOS_PERSONALES -> DatosPersonalesStep(uiState = uiState, viewModel = viewModel)
                    RegisterStep.CUENTA -> CuentaStep(uiState = uiState, viewModel = viewModel)
                    RegisterStep.UBICACION -> UbicacionStep(uiState = uiState, viewModel = viewModel)
                    RegisterStep.FOTO -> FotoStep(uiState = uiState, viewModel = viewModel, platformActions = platformActions)
                }
            }

            RegisterBottomBar(
                ctaLabel = if (uiState.step == RegisterStep.FOTO) "REGISTRARME" else "CONTINUAR",
                enabled = uiState.isCurrentStepValid,
                onClick = viewModel::goNext
            )
        }

        LoadingOverlay(isVisible = uiState.isSubmitting, message = "ENVIANDO REGISTRO")

        val submitError = uiState.submitError
        if (submitError != null) {
            ErrorDialog(
                title = "No se pudo registrar",
                message = submitError,
                confirmText = "Entendido",
                dismissText = null,
                onConfirm = viewModel::consumeSubmitError,
                onDismiss = viewModel::consumeSubmitError
            )
        }
    }
}

/**
 * Habilitado en color y funcionalidad solo cuando el paso actual ya está
 * completo (`uiState.isCurrentStepValid`, recalculado en vivo mientras se
 * llena el form) — deshabilitado se ve gris y el `onClick` de `Button` deja
 * de dispararse, no es solo un cambio visual.
 */
@Composable
private fun RegisterBottomBar(ctaLabel: String, enabled: Boolean, onClick: () -> Unit) {
    Surface(color = Color.White, shadowElevation = 12.dp) {
        Box(modifier = Modifier.fillMaxWidth().navigationBarsPadding().padding(horizontal = 24.dp, vertical = 16.dp)) {
            val background = if (enabled) {
                Brush.horizontalGradient(listOf(Brand600, Brand700))
            } else {
                SolidColor(NeutralGray300)
            }
            Button(
                onClick = onClick,
                enabled = enabled,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(58.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(background),
                shape = RoundedCornerShape(24.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.Transparent,
                    disabledContainerColor = Color.Transparent
                )
            ) {
                Text(
                    text = ctaLabel,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = if (enabled) Color.White else NeutralGray500,
                    letterSpacing = 1.sp
                )
            }
        }
    }
}

// --- Paso 1: datos personales ---

@Composable
private fun DatosPersonalesStep(uiState: RegisterClientUiState, viewModel: RegisterClientViewModel) {
    var showDatePicker by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 8.dp)
    ) {
        RegisterTextField(
            label = "Nombres",
            value = uiState.nombres,
            onValueChange = viewModel::onNombresChanged,
            placeholder = "Ej: Juan Carlos",
            errorText = uiState.fieldErrors["nombres"]
        )
        Spacer(modifier = Modifier.height(18.dp))
        RegisterTextField(
            label = "Apellido paterno",
            value = uiState.apellidoPaterno,
            onValueChange = viewModel::onApellidoPaternoChanged,
            placeholder = "Ej: Pérez",
            errorText = uiState.fieldErrors["apellidoPaterno"]
        )
        Spacer(modifier = Modifier.height(18.dp))
        RegisterTextField(
            label = "Apellido materno",
            value = uiState.apellidoMaterno,
            onValueChange = viewModel::onApellidoMaternoChanged,
            placeholder = "Ej: Gómez",
            errorText = uiState.fieldErrors["apellidoMaterno"]
        )
        Spacer(modifier = Modifier.height(18.dp))
        RegisterSelectorField(
            label = "Fecha de nacimiento",
            value = uiState.fechaNacimientoMillis?.let { formatDateDisplay(it) },
            placeholder = "DD/MM/AAAA",
            errorText = uiState.fieldErrors["fechaNacimiento"],
            onClick = { showDatePicker = true }
        )
        Spacer(modifier = Modifier.height(24.dp))
    }

    if (showDatePicker) {
        BirthDatePickerDialog(
            initialMillis = uiState.fechaNacimientoMillis,
            onConfirm = { millis ->
                viewModel.onFechaNacimientoSelected(millis)
                showDatePicker = false
            },
            onDismiss = { showDatePicker = false }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BirthDatePickerDialog(
    initialMillis: Long?,
    onConfirm: (Long) -> Unit,
    onDismiss: () -> Unit
) {
    val today = nowEpochMillis()
    val twentyFiveYearsMillis = 25L * 365L * 24L * 60L * 60L * 1000L
    val state = rememberDatePickerState(
        initialSelectedDateMillis = initialMillis ?: (today - twentyFiveYearsMillis),
        initialDisplayedMonthMillis = initialMillis ?: (today - twentyFiveYearsMillis),
        selectableDates = object : SelectableDates {
            override fun isSelectableDate(utcTimeMillis: Long): Boolean = utcTimeMillis <= today
            override fun isSelectableYear(year: Int): Boolean = true
        }
    )
    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(onClick = { state.selectedDateMillis?.let(onConfirm) }) {
                Text("Aceptar", color = Brand600, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar", color = NeutralGray500) }
        }
    ) {
        DatePicker(state = state)
    }
}

// --- Paso 2: cuenta (correo + contraseña) ---

@Composable
private fun CuentaStep(uiState: RegisterClientUiState, viewModel: RegisterClientViewModel) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 8.dp)
    ) {
        RegisterTextField(
            label = "Correo electrónico",
            value = uiState.email,
            onValueChange = viewModel::onEmailChanged,
            placeholder = "tucorreo@ejemplo.com",
            errorText = uiState.fieldErrors["email"],
            capitalization = KeyboardCapitalization.None,
            keyboardType = KeyboardType.Email
        )
        Spacer(modifier = Modifier.height(18.dp))
        RegisterPasswordField(
            label = "Contraseña",
            value = uiState.password,
            onValueChange = viewModel::onPasswordChanged,
            placeholder = "Mínimo 8 caracteres",
            errorText = uiState.fieldErrors["password"]
        )
        Spacer(modifier = Modifier.height(18.dp))
        RegisterPasswordField(
            label = "Confirmar contraseña",
            value = uiState.confirmPassword,
            onValueChange = viewModel::onConfirmPasswordChanged,
            placeholder = "Repite tu contraseña",
            errorText = uiState.fieldErrors["confirmPassword"]
        )
        Spacer(modifier = Modifier.height(24.dp))
    }
}

// --- Paso 3: ubicación ---

@Composable
private fun UbicacionStep(uiState: RegisterClientUiState, viewModel: RegisterClientViewModel) {
    var showProvinciaSheet by remember { mutableStateOf(false) }
    var showDistritoSheet by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 8.dp)
    ) {
        RegisterSelectorField(
            label = "Provincia",
            value = uiState.provincia,
            placeholder = if (uiState.isLoadingProvincias) "Cargando..." else "Selecciona tu provincia",
            errorText = uiState.fieldErrors["provincia"],
            enabled = !uiState.isLoadingProvincias,
            onClick = { showProvinciaSheet = true }
        )
        Spacer(modifier = Modifier.height(18.dp))
        RegisterSelectorField(
            label = "Distrito",
            value = uiState.distrito,
            placeholder = if (uiState.provincia == null) "Primero elige una provincia" else "Selecciona tu distrito",
            errorText = uiState.fieldErrors["distrito"],
            enabled = uiState.provincia != null,
            onClick = { showDistritoSheet = true }
        )
        Spacer(modifier = Modifier.height(24.dp))
    }

    if (showProvinciaSheet) {
        SearchableSelectSheet(
            title = "Selecciona tu provincia",
            options = uiState.provincias.map { it.provincia },
            selected = uiState.provincia,
            onSelect = viewModel::onProvinciaSelected,
            onDismiss = { showProvinciaSheet = false }
        )
    }
    if (showDistritoSheet) {
        SearchableSelectSheet(
            title = "Selecciona tu distrito",
            options = uiState.distritosDisponibles,
            selected = uiState.distrito,
            onSelect = viewModel::onDistritoSelected,
            onDismiss = { showDistritoSheet = false }
        )
    }
}

// --- Paso 3: selfie ---

/**
 * Restringido a selfie por pedido explícito del usuario — a diferencia de
 * otras pantallas del proyecto (`UploadDocumentScreen`, evidencia de
 * incidentes) que ofrecen Galería + Cámara, acá solo hay botón de cámara: no
 * se puede subir una foto de la galería. No hay forma 100% confiable de
 * forzar la cámara frontal en Android (los extras tipo
 * `CAMERA_FACING`/`USE_FRONT_CAMERA` no son estándar y varían por
 * fabricante — decisión explícita del usuario, ver [[register_client_flow]]:
 * NO se intentó), así que el usuario puede necesitar voltear la cámara
 * manualmente si su app de cámara abre en trasera por defecto — el copy y el
 * marco circular guían hacia una selfie, pero no lo garantizan a nivel SO.
 */
@Composable
private fun FotoStep(
    uiState: RegisterClientUiState,
    viewModel: RegisterClientViewModel,
    platformActions: PlatformActions
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(220.dp)
                .clip(CircleShape)
                .background(Brand50)
                .then(
                    if (uiState.fotoPath == null) {
                        Modifier.drawBehind {
                            drawCircle(
                                color = Brand600.copy(alpha = 0.4f),
                                style = Stroke(
                                    width = 2.dp.toPx(),
                                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(16f, 10f), 0f)
                                )
                            )
                        }
                    } else Modifier
                ),
            contentAlignment = Alignment.Center
        ) {
            if (uiState.fotoPath == null) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("🤳", style = MaterialTheme.typography.displayMedium)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Tu selfie",
                        color = Brand900,
                        fontWeight = FontWeight.SemiBold,
                        textAlign = TextAlign.Center
                    )
                }
            } else {
                AsyncImage(
                    model = uiState.fotoPath,
                    contentDescription = "Selfie",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = "Rostro visible, con buena luz y sin lentes oscuros",
            color = NeutralGray500,
            style = MaterialTheme.typography.bodySmall,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(20.dp))

        if (uiState.fotoPath == null) {
            OutlinedButton(
                onClick = { platformActions.takePhoto { path -> path?.let(viewModel::onFotoCapturada) } },
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Image(painter = painterResource(Res.drawable.camera), contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Tomar selfie", color = Brand700)
            }
        } else {
            OutlinedButton(
                onClick = viewModel::onFotoDescartada,
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text("Tomar otra selfie", color = Brand700)
            }
        }

        if (uiState.fieldErrors["foto"] != null) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = uiState.fieldErrors["foto"] ?: "",
                color = ErrorDark,
                style = MaterialTheme.typography.bodySmall
            )
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

// --- Éxito ---

@Composable
private fun RegisterSuccessScreen(onDone: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().background(Color.White).padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier.size(96.dp).clip(CircleShape).background(SuccessLight),
            contentAlignment = Alignment.Center
        ) {
            Text("✓", color = SuccessDark, style = MaterialTheme.typography.displayMedium, fontWeight = FontWeight.Bold)
        }
        Spacer(modifier = Modifier.height(24.dp))
        Text(
            text = "¡Registro enviado!",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.ExtraBold,
            color = Brand900,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Nuestro equipo revisará tus datos y se pondrá en contacto contigo pronto.",
            style = MaterialTheme.typography.bodyMedium,
            color = NeutralGray500,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(40.dp))
        val gradient = Brush.horizontalGradient(listOf(Brand600, Brand700))
        Button(
            onClick = onDone,
            modifier = Modifier
                .fillMaxWidth()
                .height(58.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(gradient),
            shape = RoundedCornerShape(24.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent)
        ) {
            Text("IR AL INICIO DE SESIÓN", color = Color.White, fontWeight = FontWeight.Bold)
        }
    }
}
