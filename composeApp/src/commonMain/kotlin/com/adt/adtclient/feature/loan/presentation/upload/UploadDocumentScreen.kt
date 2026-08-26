package com.adt.adtclient.feature.loan.presentation.upload

import adtclient.composeapp.generated.resources.Res
import adtclient.composeapp.generated.resources.camera
import adtclient.composeapp.generated.resources.gallery
import adtclient.composeapp.generated.resources.left_arrow
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.Surface
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.adt.adtclient.core.platform.PlatformActions
import com.adt.adtclient.core.ui.components.LoadingOverlay
import com.adt.adtclient.core.ui.theme.NeutralGray300
import com.adt.adtclient.core.ui.theme.NeutralWhite
import com.adt.adtclient.core.ui.theme.PurpleDark
import com.adt.adtclient.domain.model.Installment
import com.adt.adtclient.domain.model.InstallmentStatus
import com.adt.adtclient.domain.model.LateFeeStatus
import kotlinx.coroutines.launch
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.em
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.border
import org.jetbrains.compose.resources.painterResource
import androidx.compose.ui.text.style.TextOverflow
import kotlin.math.round
import androidx.compose.material3.AlertDialog as M3AlertDialog

private val PremiumPurple = Color(0xFF6D3BD9)
private val PremiumPurpleDark = Color(0xFF2B145A)
private val PremiumLilacSoft = Color(0xFFF4EEFF)
private val PremiumSuccess = Color(0xFF10B15A)
private val PremiumWarning = Color(0xFFFF9800)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UploadDocumentScreen(
    installments: List<Installment>,
    creditoId: String,
    onBack: () -> Unit,
    platformActions: PlatformActions,
    onUpload: (photoPath: String, comment: String) -> Unit,
    uploadViewModel: UploadDocumentViewModel? = null,
    selectedPhoto: String? = null,
    onPhotoSelected: ((String?) -> Unit)? = null
) {
    val scope = rememberCoroutineScope()
    val focusManager = LocalFocusManager.current

    LaunchedEffect(installments) {
        uploadViewModel?.setInstallments(installments)
    }

    val vmState = uploadViewModel?.uiState?.collectAsStateWithLifecycle()?.value

    val localComprobantesState = remember { mutableStateOf<List<ComprobanteItem>>(emptyList()) }
    val editingComprobanteIndex = remember { mutableStateOf<Int?>(null) }

    fun updateLocalComprobantes(updated: List<ComprobanteItem>) {
        localComprobantesState.value = updated
        onPhotoSelected?.invoke(updated.firstOrNull()?.imagePath ?: selectedPhoto)
    }

    val montoIngresado = vmState?.montoIngresado ?: ""
    val comentario = vmState?.comentario ?: ""
    val comprobantes = vmState?.comprobantes ?: localComprobantesState.value
    val primaryPhoto = comprobantes.firstOrNull()?.imagePath ?: selectedPhoto
    val distribucion = vmState?.distribucion ?: emptyList()
    val errMonto = vmState?.errMontoIngresado
    val puedeConfirmar = vmState?.puedeConfirmar ?: comprobantes.isNotEmpty()
    val isUploading = vmState?.isUploading ?: false
    val showSuccess = vmState?.uploadSuccess == true
    val uploadError = vmState?.uploadError
    val showEvidenceSheet = remember { mutableStateOf(false) }
    val showProofAndComment = montoIngresado.isNotBlank()

    if (showSuccess) {
        PagoExitosoScreen(
            monto = montoIngresado.toDoubleOrNull() ?: 0.0,
            fecha = "Hoy",
            referencia = comprobantes.firstOrNull()?.numeroOperacion ?: "-",
            metodoPago = "Transferencia Bancaria",
            onRegresar = onBack,
            onCompartir = {
                platformActions.showToast("Compartir recibo no disponible")
            }
        )
    } else {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(NeutralWhite)
        ) {
            Column(
                modifier = Modifier.fillMaxSize().padding(top = 32.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier
                        .padding(horizontal = 20.dp)
                        .padding(top = 20.dp, bottom = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Image(
                        painter = painterResource(Res.drawable.left_arrow),
                        contentDescription = "Back",
                        modifier = Modifier
                            .size(18.dp)
                            .clickable { onBack() }
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "Registrar pago",
                        style = MaterialTheme.typography.titleLarge,
                        color = PremiumPurpleDark,
                        fontWeight = FontWeight.Bold
                    )
                }

                // Scrollable content
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 24.dp, vertical = 16.dp),
                    verticalArrangement = Arrangement.Top,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    OutlinedTextField(
                        value = montoIngresado,
                        onValueChange = { newValue ->
                            uploadViewModel?.onMontoChanged(newValue)
                        },
                        label = { Text("Monto a pagar") },
                        prefix = { Text("S/") },

                        isError = errMonto != null,
                        supportingText = {
                            if (errMonto != null) {
                                Text(text = errMonto)
                            }
                        },
                        keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                            keyboardType = KeyboardType.Decimal,
                            imeAction = ImeAction.Next
                        ),
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = PremiumPurple,
                            unfocusedBorderColor = PremiumPurple,
                            focusedContainerColor = Color.White,
                            unfocusedContainerColor = Color.White
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    if (distribucion.isNotEmpty()) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            distribucion.forEach { item ->
                                InstallmentDistribuidaItem(item)
                            }
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                    }

                    AnimatedVisibility(
                        visible = showProofAndComment,
                        enter = fadeIn() + expandVertically(),
                        exit = fadeOut() + shrinkVertically()
                    ) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            HorizontalDivider()
                            Spacer(modifier = Modifier.height(12.dp))

                            OperationComprobanteSection(
                                comprobantes = comprobantes,
                                onAdd = {
                                    editingComprobanteIndex.value = null
                                    showEvidenceSheet.value = true
                                },
                                onEdit = { index ->
                                    editingComprobanteIndex.value = index
                                    showEvidenceSheet.value = true
                                },
                                onDelete = { index ->
                                    if (uploadViewModel != null) {
                                        uploadViewModel.removeComprobante(index)
                                    } else {
                                        updateLocalComprobantes(
                                            localComprobantesState.value.filterIndexed { currentIndex, _ -> currentIndex != index }
                                        )
                                    }
                                }
                            )

                            Spacer(modifier = Modifier.height(16.dp))

                            CommentSectionCard(
                                comment = comentario,
                                onCommentChange = { newValue ->
                                    if (uploadViewModel != null) {
                                        uploadViewModel.onComentarioChanged(newValue.take(200))
                                    }
                                }
                            )

                            Spacer(modifier = Modifier.height(120.dp))
                        }
                    }
                }
            }

            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .background(Color.White)
                    .navigationBarsPadding()
                    .padding(horizontal = 24.dp, vertical = 14.dp)
            ) {
                val gradient = if (puedeConfirmar) {
                    Brush.horizontalGradient(listOf(PremiumPurple, PremiumPurpleDark))
                } else {
                    Brush.horizontalGradient(
                        listOf(PremiumPurple.copy(alpha = 0.45f), PremiumPurpleDark.copy(alpha = 0.45f))
                    )
                }

                Button(
                    onClick = {
                        if (primaryPhoto == null) {
                            platformActions.showToast("Necesitas seleccionar una foto antes de subir")
                            return@Button
                        }
                        if (uploadViewModel != null) {
                            if (comprobantes.isEmpty()) {
                                platformActions.showToast("Debes agregar al menos un comprobante")
                                return@Button
                            }

                            val comprobantesBase64 = mutableListOf<ComprobanteBase64Item>()

                            fun encodeComprobanteAt(index: Int) {
                                if (index >= comprobantes.size) {
                                    uploadViewModel.confirmPayment(
                                        creditoId = creditoId,
                                        comprobantesBase64 = comprobantesBase64
                                    )
                                    return
                                }

                                val comprobante = comprobantes[index]
                                platformActions.readFileAsBase64(comprobante.imagePath) { base64 ->
                                    if (base64 == null) {
                                        platformActions.showToast("No se pudo leer una de las imagenes del comprobante")
                                        return@readFileAsBase64
                                    }

                                    comprobantesBase64.add(
                                        ComprobanteBase64Item(
                                            numeroOperacion = comprobante.numeroOperacion,
                                            base64Image = base64
                                        )
                                    )
                                    encodeComprobanteAt(index + 1)
                                }
                            }

                            encodeComprobanteAt(0)
                        } else {
                            scope.launch {
                                onUpload(primaryPhoto, comentario)
                            }
                        }
                        focusManager.clearFocus()
                    },
                    enabled = puedeConfirmar,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(58.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(gradient),
                    shape = RoundedCornerShape(24.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.Transparent,
                        disabledContainerColor = Color.Transparent
                    )
                ) {
                    Text(text = "Confirmar pago", color = Color.White, fontWeight = FontWeight.SemiBold)
                }
            }
        }

        if (isUploading) {
            LoadingOverlay(isVisible = true, message = "Subiendo documento...")
        }

        if (uploadError != null) {
            M3AlertDialog(
                onDismissRequest = { uploadViewModel?.dismissError() },
                confirmButton = {
                    TextButton(onClick = { uploadViewModel?.dismissError() }) {
                        Text("Cerrar")
                    }
                },
                title = { Text("Error") },
                text = { Text(uploadError) }
            )
        }

        if (showEvidenceSheet.value) {
            val editingItem = editingComprobanteIndex.value?.let { comprobantes.getOrNull(it) }
            EvidenceBottomSheet(
                title = if (editingComprobanteIndex.value == null) "Agregar comprobante" else "Editar comprobante",
                initialNumeroOperacion = editingItem?.numeroOperacion ?: "",
                initialPhoto = editingItem?.imagePath,
                platformActions = platformActions,
                onDismiss = {
                    editingComprobanteIndex.value = null
                    showEvidenceSheet.value = false
                },
                onSave = { numero, imagePath ->
                    if (uploadViewModel != null) {
                        uploadViewModel.addOrUpdateComprobante(
                            numeroOperacion = numero,
                            imagePath = imagePath,
                            index = editingComprobanteIndex.value
                        )
                    } else {
                        val current = localComprobantesState.value.toMutableList()
                        val item = ComprobanteItem(numeroOperacion = numero, imagePath = imagePath)
                        val editingIndex = editingComprobanteIndex.value
                        if (editingIndex != null && editingIndex in current.indices) {
                            current[editingIndex] = item
                        } else {
                            current.add(item)
                        }
                        updateLocalComprobantes(current)
                    }
                    editingComprobanteIndex.value = null
                    showEvidenceSheet.value = false
                }
            )
        }
    }
}

@Composable
fun PagoExitosoScreen(
    monto: Double,
    fecha: String,
    referencia: String,
    metodoPago: String,
    onRegresar: () -> Unit,
    onCompartir: () -> Unit
) {
    val Purple = Color(0xFF6D3BD9)
    val clipboardManager = LocalClipboardManager.current

    Scaffold(containerColor = Color.White) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(padding)
                .padding(horizontal = 24.dp, vertical = 48.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .clip(CircleShape)
                    .background(Purple.copy(alpha = 0.10f))
                    .border(1.5.dp, Purple.copy(alpha = 0.25f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text("✓", fontSize = 36.sp, fontWeight = FontWeight.Bold, color = Purple)
            }

            Spacer(Modifier.height(24.dp))

            Text("¡Pago Exitoso!", fontSize = 26.sp, fontWeight = FontWeight.Medium, color = Color(0xFF111827))
            Spacer(Modifier.height(8.dp))
            Text("Su transacción ha sido procesada con éxito.", fontSize = 14.sp, color = Color.Gray, textAlign = TextAlign.Center)

            Spacer(Modifier.height(36.dp))

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = Color.White,
                border = BorderStroke(0.5.dp, Color(0xFF111827).copy(alpha = 0.12f))
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("MONTO PAGADO", fontSize = 11.sp, color = Color.Gray, letterSpacing = 0.06.em)
                            Spacer(Modifier.height(4.dp))
                            Text("S/ ${formatAmount2(monto)}", fontSize = 32.sp, fontWeight = FontWeight.Medium, color = Purple, letterSpacing = (-0.5).sp)
                        }
                        Box(
                            modifier = Modifier.size(44.dp).clip(RoundedCornerShape(10.dp)).background(Purple.copy(alpha = 0.10f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("🏦", fontSize = 22.sp)
                        }
                    }

                    HorizontalDivider(modifier = Modifier.padding(vertical = 16.dp), thickness = 0.5.dp, color = Color(0xFF111827).copy(alpha = 0.10f))

                    DetalleRow("Fecha", fecha)
                    Spacer(Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Número de Referencia", fontSize = 14.sp, color = Color.Gray)
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(referencia, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                            IconButton(onClick = { clipboardManager.setText(AnnotatedString(referencia)) }, modifier = Modifier.size(20.dp)) {
                                Text("📋", fontSize = 14.sp)
                            }
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    DetalleRow("Método de Pago", metodoPago)

                    HorizontalDivider(modifier = Modifier.padding(vertical = 16.dp), thickness = 0.5.dp, color = Color(0xFF111827).copy(alpha = 0.10f))

                    Row(
                        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).background(Color(0xFFF5F5F5)).padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier.size(36.dp).clip(RoundedCornerShape(8.dp)).background(Purple.copy(alpha = 0.10f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("🛡️", fontSize = 18.sp)
                        }
                        Column {
                            Text("ESTADO DE RED", fontSize = 11.sp, color = Color.Gray, letterSpacing = 0.06.em)
                            Text("Confirmación Inmediata", fontSize = 13.sp, fontWeight = FontWeight.Medium)
                        }
                    }
                }
            }

            Spacer(Modifier.height(28.dp))

            Button(
                onClick = onRegresar,
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(containerColor = Purple)
            ) {
                Text("Regresar al Dashboard", fontSize = 15.sp, fontWeight = FontWeight.Medium)
                Spacer(Modifier.width(8.dp))
                Text("→", fontSize = 16.sp, color = Color.White)
            }

            Spacer(Modifier.height(10.dp))

            OutlinedButton(
                onClick = onCompartir,
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = CircleShape,
                border = BorderStroke(0.5.dp, Color(0xFF111827).copy(alpha = 0.25f)),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFF111827))
            ) {
                Text("🔗", fontSize = 16.sp)
                Spacer(Modifier.width(8.dp))
                Text("Compartir Recibo", fontSize = 15.sp, fontWeight = FontWeight.Medium)
            }
        }
    }
}

@Composable
fun DetalleRow(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, fontSize = 14.sp, color = Color.Gray)
        Text(value, fontSize = 14.sp, fontWeight = FontWeight.Medium)
    }
}

@Composable
private fun OperationComprobanteSection(
    comprobantes: List<ComprobanteItem>,
    onAdd: () -> Unit,
    onEdit: (Int) -> Unit,
    onDelete: (Int) -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        color = Color.White,
        border = BorderStroke(1.dp, PremiumPurple.copy(alpha = 0.22f)),
        shadowElevation = 0.dp
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(28.dp))
                        .background(PremiumLilacSoft),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(modifier = Modifier.size(width = 16.dp, height = 3.dp).clip(RoundedCornerShape(3.dp)).background(PremiumPurple))
                        Box(modifier = Modifier.size(width = 10.dp, height = 3.dp).clip(RoundedCornerShape(3.dp)).background(PremiumPurple))
                        Box(modifier = Modifier.size(width = 14.dp, height = 3.dp).clip(RoundedCornerShape(3.dp)).background(PremiumPurple))
                    }
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Comprobantes registrados",
                        style = MaterialTheme.typography.titleMedium,
                        color = PremiumPurpleDark,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            if (comprobantes.isNotEmpty()) {
                Spacer(modifier = Modifier.height(20.dp))
                comprobantes.forEachIndexed { index, comprobante ->
                    ComprobanteRecordedCard(
                        comprobante = comprobante,
                        isPrimary = index == 0,
                        onEdit = { onEdit(index) },
                        onDelete = { onDelete(index) }
                    )

                    if (index < comprobantes.lastIndex) {
                        Spacer(modifier = Modifier.height(16.dp))
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))
            } else {
                Spacer(modifier = Modifier.height(18.dp))
                Text(
                    text = "No hay datos de operacion/comprobante registrados.",
                    color = Color.Gray,
                    style = MaterialTheme.typography.bodySmall
                )
                Spacer(modifier = Modifier.height(14.dp))
            }

            AddComprobanteCta(onClick = onAdd)
        }
    }
}

@Composable
private fun ComprobanteRecordedCard(
    comprobante: ComprobanteItem,
    isPrimary: Boolean,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = Color.White,
        border = BorderStroke(1.dp, Color(0xFFF1EEF9)),
        shadowElevation = 0.dp
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalAlignment = Alignment.Top
            ) {
                Box(
                    modifier = Modifier.size(80.dp),
                    contentAlignment = Alignment.BottomEnd
                ) {
                    AsyncImage(
                        model = comprobante.imagePath,
                        contentDescription = "Comprobante",
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(RoundedCornerShape(18.dp)),
                        contentScale = ContentScale.Crop
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "N° ${comprobante.numeroOperacion}",
                                style = MaterialTheme.typography.titleMedium,
                                color = PremiumPurpleDark,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            if (isPrimary) {
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "Comprobante principal",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = PremiumPurple,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(22.dp))
                }

                TextButton(onClick = onDelete) {
                    Text("🗑", color = PremiumWarning, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@Composable
private fun AddComprobanteCta(onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .drawBehind {
                val strokeWidth = 2.dp.toPx()
                drawRoundRect(
                    color = PremiumPurple.copy(alpha = 0.55f),
                    size = size,
                    cornerRadius = CornerRadius(22.dp.toPx(), 22.dp.toPx()),
                    style = Stroke(
                        width = strokeWidth,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 10f), 0f)
                    )
                )
            }
            .clickable { onClick() }
            .background(PremiumLilacSoft.copy(alpha = 0.45f))
            .padding(horizontal = 18.dp, vertical = 16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(30.dp))
                    .background(Color.White),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "+",
                    color = PremiumPurple,
                    fontSize = 30.sp,
                    fontWeight = FontWeight.Light
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Agregar otro comprobante",
                    style = MaterialTheme.typography.titleMedium,
                    color = PremiumPurple,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun CommentSectionCard(
    comment: String,
    onCommentChange: (String) -> Unit
) {
    val currentLength = comment.take(200).length

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        color = Color.White,
        border = BorderStroke(1.dp, PremiumPurple.copy(alpha = 0.18f)),
        shadowElevation = 0.dp
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Text(
                text = "Agregar comentario (opcional)",
                style = MaterialTheme.typography.titleMedium,
                color = PremiumPurpleDark,
                fontWeight = FontWeight.SemiBold
            )

            Spacer(modifier = Modifier.height(12.dp))

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                color = Color.White,
                border = BorderStroke(1.dp, NeutralGray300.copy(alpha = 0.55f)),
                shadowElevation = 0.dp
            ) {
                OutlinedTextField(
                    value = comment,
                    onValueChange = onCommentChange,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(108.dp)
                        .padding(horizontal = 4.dp),
                    placeholder = { Text(text = "Escribe un comentario...") },
                    singleLine = false,
                    maxLines = 4,
                    shape = RoundedCornerShape(20.dp),
                    keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(imeAction = ImeAction.Next),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color.Transparent,
                        unfocusedBorderColor = Color.Transparent,
                        focusedContainerColor = Color.Transparent,
                        unfocusedContainerColor = Color.Transparent
                    )
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = "", color = Color.Transparent)
                Text(
                    text = "$currentLength/200",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFF8B8FA1)
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun EvidenceBottomSheet(
    title: String,
    initialNumeroOperacion: String,
    initialPhoto: String?,
    platformActions: PlatformActions,
    onDismiss: () -> Unit,
    onSave: (numeroOperacion: String, photoPath: String) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var numeroOperacion by remember(initialNumeroOperacion) { mutableStateOf(initialNumeroOperacion) }
    var localPhoto by remember(initialPhoto) { mutableStateOf(initialPhoto) }
    var showNumeroError by remember { mutableStateOf(false) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        containerColor = Color.White
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 8.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = PremiumPurpleDark
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = numeroOperacion,
                onValueChange = {
                    numeroOperacion = it
                    if (showNumeroError && it.isNotBlank()) showNumeroError = false
                },
                label = { Text("Numero de operacion") },
                placeholder = { Text("Ingresa el numero de operacion") },
                isError = showNumeroError,
                supportingText = {
                    if (showNumeroError) {
                        Text("Ingresa el numero de operacion")
                    }
                },
                keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                    keyboardType = KeyboardType.Text,
                    imeAction = ImeAction.Next
                ),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = PremiumPurple.copy(alpha = 0.65f),
                    unfocusedBorderColor = NeutralGray300,
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White
                )
            )

            Spacer(modifier = Modifier.height(10.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(PremiumLilacSoft)
                    .drawBehind {
                        val strokeWidth = 2.dp.toPx()
                        drawRoundRect(
                            color = PremiumPurple.copy(alpha = 0.35f),
                            size = size,
                            cornerRadius = CornerRadius(24.dp.toPx(), 24.dp.toPx()),
                            style = Stroke(
                                width = strokeWidth,
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(18f, 12f), 0f)
                            )
                        )
                    }
                    .clickable {
                        platformActions.pickImage { path ->
                            if (path != null) {
                                localPhoto = path
                            }
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                if (localPhoto == null) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(160.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(text = "Selecciona una imagen", color = PremiumPurpleDark, fontWeight = FontWeight.SemiBold)
                        Text(text = "Sube el comprobante de pago", color = Color.Gray)
                    }
                } else {
                    AsyncImage(
                        model = localPhoto,
                        contentDescription = "Selected",
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(160.dp),
                        contentScale = ContentScale.Crop
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        platformActions.pickImage { path ->
                            if (path != null) localPhoto = path
                        }
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                ) {
                    Image(
                        painter = painterResource(Res.drawable.gallery),
                        contentDescription = "Galeria",
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Galeria", color = PurpleDark)
                }

                OutlinedButton(
                    onClick = {
                        platformActions.takePhoto { path ->
                            if (path != null) localPhoto = path
                        }
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                ) {
                    Image(
                        painter = painterResource(Res.drawable.camera),
                        contentDescription = "Camara",
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Abrir camara", color = PurpleDark)
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Button(
                onClick = {
                    val numero = numeroOperacion.trim()
                    if (numero.isBlank()) {
                        showNumeroError = true
                        return@Button
                    }
                    val photoPath = localPhoto
                    if (photoPath.isNullOrBlank()) {
                        platformActions.showToast("Debes seleccionar una imagen")
                        return@Button
                    }
                    onSave(numero, photoPath)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .clip(RoundedCornerShape(18.dp)),
                colors = ButtonDefaults.buttonColors(containerColor = PremiumPurple)
            ) {
                Text("Guardar comprobante", color = Color.White, fontWeight = FontWeight.SemiBold)
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

private fun formatAmount2(value: Double): String {
    val rounded = round(value * 100.0) / 100.0
    val sign = if (rounded < 0) "-" else ""
    val abs = kotlin.math.abs(rounded)
    val whole = abs.toInt()
    val decimals = ((abs - whole) * 100).toInt()
    val decimalsText = if (decimals < 10) "0$decimals" else decimals.toString()
    return "$sign$whole.$decimalsText"
}

@Composable
fun InstallmentDistribuidaItem(item: InstallmentDistribuida) {
    val mora = if (item.installment.lateFeeStatus == LateFeeStatus.PENDING)
        item.installment.lateFee else 0.0
    val tieneMora = mora > 0.0
    val isPaid = item.estadoPago == EstadoPago.PAGADO

    val badgeColor = when {
        isPaid -> Color(0xFF16A34A)
        tieneMora -> Color(0xFFB91C1C)
        else -> Color(0xFFA16207)
    }
    val badgeText = when {
        isPaid -> "Pagado"
        tieneMora -> "Con mora"
        else -> "Parcial"
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = Color.White,
        shadowElevation = 16.dp
    ) {
        Column(modifier = Modifier.padding(horizontal = 18.dp, vertical = 14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = item.installment.name,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFF111827)
                    )
                    Text(
                        text = "· ${item.installment.dueDate}",
                        fontSize = 12.sp,
                        color = Color.Gray
                    )
                }

                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = badgeColor.copy(alpha = 0.12f)
                ) {
                    Text(
                        text = badgeText,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 2.dp),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = badgeColor
                    )
                }
            }

            Spacer(Modifier.height(4.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "S/ ${formatAmount2(item.installment.amount)}",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF111827),
                    letterSpacing = (-0.3).sp
                )
                if (tieneMora) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = Color(0xFFB91C1C).copy(alpha = 0.10f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = "+S/ ${formatAmount2(mora)}",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color(0xFFB91C1C)
                            )
                            Text(
                                text = "mora",
                                fontSize = 11.sp,
                                color = Color(0xFFB91C1C).copy(alpha = 0.8f)
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(2.dp))

            if (isPaid) {
                Text(
                    text = "Pagado: S/ ${formatAmount2(item.montoPagado)}",
                    fontSize = 12.sp,
                    color = Color.Gray
                )
            } else {
                Text(
                    text = "Pendiente: S/ ${formatAmount2(item.saldoPendiente)}",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = badgeColor
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun PreviewUploadDocumentScreen() {
    val sampleSelected = "file://preview/sample.jpg"
    val sampleInstallment = Installment(
        number = 1,
        name = "Cuota 001",
        dueDate = "2025-10-15",
        amount = 364.0,
        status = InstallmentStatus.PENDING,
        paidAt = null,
        lateFee = 20.0,
        lateFeeStatus = LateFeeStatus.PENDING
    )

    val mockPlatform = object : PlatformActions {
        override fun copyToClipboard(text: String, label: String) {}
        override fun openDialer(phone: String) {}
        override fun openWhatsApp(phone: String, message: String?, onNotInstalled: () -> Unit) {}
        override fun pickImage(onResult: (String?) -> Unit) { onResult(null) }
        override fun takePhoto(onResult: (String?) -> Unit) { onResult(null) }
        override fun pickVideo(onResult: (String?) -> Unit) { onResult(null) }
        override fun takeVideo(onResult: (String?) -> Unit) { onResult(null) }
        override fun recordAudio(onResult: (String?) -> Unit) { onResult(null) }
        override fun pickAudio(onResult: (String?) -> Unit) { onResult(null) }
        override fun getMediaDurationSeconds(pathOrUri: String, onResult: (Int?) -> Unit) { onResult(null) }
        override fun generateVideoThumbnail(pathOrUri: String, onResult: (String?) -> Unit) { onResult(null) }
        override fun downloadFile(url: String, fileName: String?) {}
        override fun showToast(message: String) {}
        override fun readFileAsBase64(pathOrUri: String, onResult: (String?) -> Unit) { onResult("/9j/") }
        override fun getFcmToken(onResult: (String?) -> Unit) { onResult(null) }
        override fun openUrl(url: String) {
            TODO("Not yet implemented")
        }
    }

    MaterialTheme {
        UploadDocumentScreen(
            installments = listOf(sampleInstallment),
            creditoId = "loan-preview-1",
            onBack = {},
            platformActions = mockPlatform,
            onUpload = { _, _ -> },
            selectedPhoto = sampleSelected,
            onPhotoSelected = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun PreviewInstallmentDistribuidaItems() {
    val cuota1 = Installment(
        number = 1,
        name = "Cuota 001",
        dueDate = "2024-05-15",
        amount = 100.0,
        status = InstallmentStatus.PENDING,
        paidAt = null,
        lateFee = 0.0,
        lateFeeStatus = LateFeeStatus.NONE
    )
    val cuota2 = Installment(
        number = 2,
        name = "Cuota 002",
        dueDate = "2024-06-15",
        amount = 100.0,
        status = InstallmentStatus.PENDING,
        paidAt = null,
        lateFee = 15.0,
        lateFeeStatus = LateFeeStatus.PENDING
    )

    MaterialTheme {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text("Caso 1: Pagado Completo", style = MaterialTheme.typography.titleMedium)
            InstallmentDistribuidaItem(
                item = InstallmentDistribuida(
                    installment = cuota1,
                    montoPagado = 100.0,
                    saldoPendiente = 0.0,
                    estadoPago = EstadoPago.PAGADO
                )
            )

            Text("Caso 2: Pago Parcial", style = MaterialTheme.typography.titleMedium)
            InstallmentDistribuidaItem(
                item = InstallmentDistribuida(
                    installment = cuota1,
                    montoPagado = 40.0,
                    saldoPendiente = 60.0,
                    estadoPago = EstadoPago.PARCIAL
                )
            )

            Text("Caso 3: Pago Parcial con Mora", style = MaterialTheme.typography.titleMedium)
            InstallmentDistribuidaItem(
                item = InstallmentDistribuida(
                    installment = cuota2,
                    montoPagado = 50.0,
                    saldoPendiente = 65.0,
                    estadoPago = EstadoPago.PARCIAL
                )
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun PreviewComprobanteRecordedCard() {
    val sampleComprobante = ComprobanteItem(
        numeroOperacion = "123456789",
        imagePath = "https://example.com/image.jpg"
    )

    MaterialTheme {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text("Comprobante Principal", style = MaterialTheme.typography.titleMedium)
            ComprobanteRecordedCard(
                comprobante = sampleComprobante,
                isPrimary = true,
                onEdit = {},
                onDelete = {}
            )

            Text("Comprobante Secundario", style = MaterialTheme.typography.titleMedium)
            ComprobanteRecordedCard(
                comprobante = sampleComprobante.copy(numeroOperacion = "987654321"),
                isPrimary = false,
                onEdit = {},
                onDelete = {}
            )
        }
    }
}
