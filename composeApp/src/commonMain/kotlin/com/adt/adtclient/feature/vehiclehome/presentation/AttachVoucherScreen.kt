package com.adt.adtclient.feature.vehiclehome.presentation

import adtclient.composeapp.generated.resources.Res
import adtclient.composeapp.generated.resources.camera
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import coil3.compose.AsyncImage
import com.adt.adtclient.core.platform.PlatformActions
import com.adt.adtclient.core.ui.components.AppHeader
import com.adt.adtclient.core.ui.theme.NeutralGray200
import com.adt.adtclient.core.ui.theme.NeutralGray300
import com.adt.adtclient.core.ui.theme.NeutralGray600
import com.adt.adtclient.core.ui.theme.NeutralGray900
import com.adt.adtclient.core.ui.theme.NeutralWhite
import com.adt.adtclient.core.ui.theme.PurpleAccent
import com.adt.adtclient.core.ui.theme.PurpleLight
import com.adt.adtclient.domain.model.LateFeeStatus
import com.adt.adtclient.domain.model.PaymentAccount
import com.adt.adtclient.domain.repository.InstallmentRepository
import com.adt.adtclient.domain.repository.RegisterPaymentComprobanteInput
import com.adt.adtclient.domain.repository.RegisterPaymentInput
import com.adt.adtclient.domain.repository.RegisterPaymentInstallmentInput
import com.adt.adtclient.feature.loan.presentation.upload.InstallmentDistribuida
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.painterResource

/**
 * "Adjuntar voucher" (spec 3.6) — pantalla NUEVA. Reusa el ÚNICO mecanismo
 * ya existente en el backend para reportar un pago (`InstallmentRepository`
 * `.registerPayment` y sus tipos de entrada, ya usados por
 * `UploadDocumentViewModel` para el mismo propósito) — no se reusa esa
 * pantalla ni ese ViewModel, solo la capa de datos.
 */
data class AttachVoucherUiState(
    val numeroOperacion: String = "",
    val errNumeroOperacion: String? = null,
    val imagePath: String? = null,
    val isUploading: Boolean = false,
    val uploadSuccess: Boolean = false,
    val uploadError: String? = null
) {
    val puedeEnviar: Boolean get() = numeroOperacion.isNotBlank() && imagePath != null && !isUploading
}

class AttachVoucherViewModel(
    private val installmentRepository: InstallmentRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(AttachVoucherUiState())
    val uiState: StateFlow<AttachVoucherUiState> = _uiState.asStateFlow()

    fun onNumeroOperacionChanged(value: String) {
        _uiState.value = _uiState.value.copy(numeroOperacion = value, errNumeroOperacion = null)
    }

    fun onImagePicked(path: String?) {
        if (path == null) return
        _uiState.value = _uiState.value.copy(imagePath = path)
    }

    fun dismissError() {
        _uiState.value = _uiState.value.copy(uploadError = null)
    }

    fun enviarVoucher(
        creditoId: String,
        montoTotal: Double,
        cuotas: List<InstallmentDistribuida>,
        base64Image: String,
        onSuccess: () -> Unit
    ) {
        val state = _uiState.value
        if (state.numeroOperacion.isBlank()) {
            _uiState.value = state.copy(errNumeroOperacion = "Ingresa el número de operación")
            return
        }
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isUploading = true, uploadError = null)
            val cuotasInput = cuotas.map { item ->
                val mora = if (item.installment.lateFeeStatus == LateFeeStatus.PENDING) item.installment.lateFee else 0.0
                RegisterPaymentInstallmentInput(
                    cuotaId = item.installment.number.toString(),
                    montoCuota = item.installment.amount,
                    montoMora = mora,
                    montoPagado = item.montoPagado,
                    estadoPago = item.estadoPago.name,
                    numeroOperacionCuota = state.numeroOperacion
                )
            }
            installmentRepository.registerPayment(
                RegisterPaymentInput(
                    creditoId = creditoId,
                    comprobante = listOf(RegisterPaymentComprobanteInput(numeroOperacion = state.numeroOperacion, image = base64Image)),
                    montoTotal = montoTotal,
                    comentario = null,
                    cuotas = cuotasInput
                )
            )
                .onSuccess {
                    _uiState.value = _uiState.value.copy(isUploading = false, uploadSuccess = true)
                    onSuccess()
                }
                .onFailure { err ->
                    _uiState.value = _uiState.value.copy(isUploading = false, uploadError = err.message ?: "Error al enviar el voucher")
                }
        }
    }
}

private fun formatearMonto(monto: Double): String {
    val entero = monto.toLong()
    val decimales = ((monto - entero) * 100).toLong().let { if (it < 0) -it else it }
    val conMiles = buildString {
        val s = entero.toString()
        s.forEachIndexed { i, c ->
            if (i > 0 && (s.length - i) % 3 == 0) append(',')
            append(c)
        }
    }
    return "$conMiles.${decimales.toString().padStart(2, '0')}"
}

@Composable
fun AttachVoucherScreen(
    creditoId: String,
    montoTotal: Double,
    currency: String,
    cuotasSeleccionadas: List<InstallmentDistribuida>,
    paymentAccounts: List<PaymentAccount>,
    platformActions: PlatformActions,
    viewModel: AttachVoucherViewModel,
    customerName: String,
    unreadCount: Int,
    onNotificationsClick: () -> Unit,
    onProfileClick: () -> Unit,
    onSuccess: () -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val moneda = currency.ifBlank { "S/" }
    var showPickerDialog by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize()) {
        AppHeader(customerName = customerName, onNotificationsClick = onNotificationsClick, onProfileClick = onProfileClick, isDark = true, unreadCount = unreadCount)

        Column(
            modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Spacer(Modifier.height(4.dp))
            Text("Adjuntar voucher", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = NeutralGray900)

            // Datos de cuenta para transferir (spec 3.6)
            Column(
                modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(PurpleLight).padding(16.dp)
            ) {
                Text("Monto a transferir", style = MaterialTheme.typography.bodySmall, color = NeutralGray600)
                Text("$moneda ${formatearMonto(montoTotal)}", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = NeutralGray900)
                Spacer(Modifier.height(12.dp))
                paymentAccounts.forEach { account ->
                    PaymentAccountRow(account = account, onCopy = { platformActions.copyToClipboard(account.accountNumber, account.name) })
                    Spacer(Modifier.height(8.dp))
                }
                if (paymentAccounts.isEmpty()) {
                    Text("No hay cuentas de pago configuradas.", style = MaterialTheme.typography.bodySmall, color = NeutralGray600)
                }
            }

            OutlinedTextField(
                value = state.numeroOperacion,
                onValueChange = viewModel::onNumeroOperacionChanged,
                label = { Text("N° de operación") },
                placeholder = { Text("Ej. 0089421567") },
                isError = state.errNumeroOperacion != null,
                supportingText = state.errNumeroOperacion?.let { { Text(it) } },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PurpleAccent)
            )

            // Área de carga de imagen — dashed border, cámara
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(160.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(NeutralGray200.copy(alpha = 0.4f))
                    .border(width = 1.5.dp, color = NeutralGray300, shape = RoundedCornerShape(16.dp))
                    .clickable { showPickerDialog = true },
                contentAlignment = Alignment.Center
            ) {
                if (state.imagePath != null) {
                    AsyncImage(
                        model = state.imagePath,
                        contentDescription = "Voucher",
                        modifier = Modifier.fillMaxWidth().height(160.dp).clip(RoundedCornerShape(16.dp)),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Image(
                            painter = painterResource(Res.drawable.camera),
                            contentDescription = null,
                            modifier = Modifier.size(32.dp),
                            colorFilter = ColorFilter.tint(NeutralGray600)
                        )
                        Spacer(Modifier.height(8.dp))
                        Text("Tomar foto o subir imagen", style = MaterialTheme.typography.bodyMedium, color = NeutralGray600)
                        Text("JPG o PNG, máx. 5 MB", style = MaterialTheme.typography.labelSmall, color = NeutralGray600)
                    }
                }
            }

            state.uploadError?.let {
                Text(it, style = MaterialTheme.typography.bodySmall, color = com.adt.adtclient.core.ui.theme.ErrorDark)
            }

            Button(
                onClick = {
                    platformActions.readFileAsBase64(state.imagePath ?: return@Button) { base64 ->
                        if (base64 == null) return@readFileAsBase64
                        viewModel.enviarVoucher(
                            creditoId = creditoId,
                            montoTotal = montoTotal,
                            cuotas = cuotasSeleccionadas,
                            base64Image = base64,
                            onSuccess = onSuccess
                        )
                    }
                },
                enabled = state.puedeEnviar,
                modifier = Modifier.fillMaxWidth().height(48.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = PurpleAccent)
            ) {
                Text(if (state.isUploading) "Enviando…" else "Enviar voucher", fontWeight = FontWeight.SemiBold)
            }
            Spacer(Modifier.height(16.dp))
        }
    }

    if (showPickerDialog) {
        AlertDialog(
            onDismissRequest = { showPickerDialog = false },
            title = { Text("Adjuntar comprobante") },
            text = { Text("Tomá una foto del voucher o elegí una imagen de tu galería.") },
            confirmButton = {
                TextButton(onClick = {
                    showPickerDialog = false
                    platformActions.takePhoto { path -> viewModel.onImagePicked(path) }
                }) { Text("Tomar foto") }
            },
            dismissButton = {
                TextButton(onClick = {
                    showPickerDialog = false
                    platformActions.pickImage { path -> viewModel.onImagePicked(path) }
                }) { Text("Elegir de galería") }
            }
        )
    }
}

@Composable
private fun PaymentAccountRow(account: PaymentAccount, onCopy: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(NeutralWhite).padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(modifier = Modifier.size(32.dp).clip(CircleShape).background(PurpleLight), contentAlignment = Alignment.Center) {
            if (account.iconUrl.isNotBlank()) {
                AsyncImage(model = account.iconUrl, contentDescription = account.name, modifier = Modifier.size(20.dp))
            } else {
                Text("🏦", style = MaterialTheme.typography.bodySmall)
            }
        }
        Spacer(Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(account.name, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold, color = NeutralGray900)
            Text(account.accountNumber, style = MaterialTheme.typography.labelSmall, color = NeutralGray600)
        }
        TextButton(onClick = onCopy) { Text("Copiar", color = PurpleAccent) }
    }
}
