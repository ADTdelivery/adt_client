package com.adt.adtclient.sell.presentation.expedientedetails

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import com.adt.adtclient.sell.domain.model.Asesor
import com.adt.adtclient.sell.domain.model.Cliente
import com.adt.adtclient.sell.domain.model.Expediente
import com.adt.adtclient.sell.domain.model.ExpedienteState
import com.adt.adtclient.sell.domain.usecase.ExpedientePdfDownload
import java.io.File

// Design System Tokens
private val AdtPrimary = Color(0xFF1A237E)
private val AdtBackground = Color(0xFFF8F9FE)
private val AdtTextSecondary = Color(0xFF49454F)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExpedienteDetailsScreen(
    expedienteId: Int,
    asesoraId: Int,
    onBack: () -> Unit = {},
    onEditClient: (com.adt.adtclient.sell.domain.model.PartnerSearchResult) -> Unit = {},
    onEditExpediente: (Int, Int, String, Int, String?, String?) -> Unit = { _, _, _, _, _, _ -> },
    onIdentityDocument: (Int) -> Unit = {},
    onDrivingLicense: (Int) -> Unit = {},
    onRecibo: (Int) -> Unit = {},
    onSentinel: (Int) -> Unit = {},
    onIncomeOccupation: (Int) -> Unit = {},
    onDomicilioVivienda: (Int) -> Unit = {},
    onReferencias: (Int) -> Unit = {},
    onFinalDelivery: (Int) -> Unit = {}
) {
    val viewModel = remember {
        com.adt.adtclient.sell.di.ServiceLocator.provideExpedienteDetailsViewModel(
            expedienteId, asesoraId
        )
    }
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.pdfToOpen) {
        val payload = uiState.pdfToOpen ?: return@LaunchedEffect
        try {
            val opened = saveAndOpenPdf(context, payload)
            if (opened) {
                viewModel.onPdfHandled("Resumen PDF listo")
            } else {
                viewModel.onPdfHandled("No se pudo abrir el PDF", isError = true)
            }
        } catch (e: Exception) {
            viewModel.onPdfHandled("Error al procesar PDF: ${e.message}", isError = true)
        }
    }

    // Mostrar mensaje de error o éxito
    LaunchedEffect(uiState.errorMessage, uiState.successMessage) {
        val message = uiState.errorMessage ?: uiState.successMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(message)
        viewModel.clearMessages()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Registro de Solicitud",
                        fontWeight = FontWeight.Bold,
                        color = AdtPrimary
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = AdtPrimary)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = AdtBackground
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            when {
                uiState.isLoading -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = AdtPrimary)
                    }
                }
                uiState.expediente != null -> {
                    ExpedienteDetailsContent(
                        uiState = uiState,
                        isDownloadingPdf = uiState.isDownloadingPdf,
                        onDownloadPdf = { viewModel.onDownloadPdf() },
                        onSectionClick = { section ->
                            val expediente = uiState.expediente!!
                            val normalizedSection = section.substringAfter(". ", section).trim()

                            if (normalizedSection == "Datos Generales") {
                                onEditClient(
                                    com.adt.adtclient.sell.domain.model.PartnerSearchResult(
                                        id = expediente.clienteId.id,
                                        name = expediente.clienteName,
                                        documentNumber = expediente.clienteId.documentNumber ?: "",
                                        nationality = expediente.clienteId.nationality ?: "",
                                        nationalityLabel = expediente.clienteId.nationalityLabel ?: "",
                                        occupation = expediente.clienteId.occupation ?: "",
                                        occupationLabel = expediente.clienteId.occupationLabel ?: "",
                                        mobile = expediente.clienteId.mobile ?: "",
                                        phone = expediente.clienteId.phone ?: "",
                                        email = expediente.clienteId.email ?: "",
                                        street = expediente.clienteId.street ?: "",
                                        city = expediente.clienteId.city ?: "",
                                        maritalStatus = expediente.clienteId.maritalStatus ?: "",
                                        childrenCount = expediente.clienteId.childrenCount ?: "",
                                        countryId = "PE",
                                        countryName = "Perú",
                                        stateId = expediente.clienteId.stateId ?: "",
                                        stateName = ""
                                    )
                                )
                            } else if (normalizedSection == "Documento de Identidad") {
                                onIdentityDocument(expediente.id)
                            } else if (normalizedSection == "Licencia de Conducir") {
                                onDrivingLicense(expediente.id)
                            } else if (normalizedSection == "Recibo de luz o agua") {
                                onRecibo(expediente.id)
                            } else if (normalizedSection == "Sentinel") {
                                onSentinel(expediente.id)
                            } else if (normalizedSection == "Ingresos y Ocupación") {
                                onIncomeOccupation(expediente.id)
                            } else if (normalizedSection == "Domicilio y Vivienda") {
                                onDomicilioVivienda(expediente.id)
                            } else if (normalizedSection == "Referencias") {
                                onReferencias(expediente.id)
                            } else {
                                // Navegar a edición según la sección o estado
                                if (expediente.state == ExpedienteState.INCOMPLETO_FASE_FINAL) {
                                    onFinalDelivery(expediente.id)
                                } else {
                                    onEditExpediente(
                                        expediente.clienteId.id,
                                        expediente.clienteId.id,
                                        expediente.clienteName,
                                        0,
                                        expediente.clienteNationality,
                                        expediente.clienteOccupation
                                    )
                                }
                            }
                        }
                    )
                }
                else -> {
                    ErrorState(uiState.errorMessage ?: "Expediente no encontrado")
                }
            }
        }
    }
}

@Composable
fun ExpedienteDetailsContent(
    uiState: ExpedienteDetailsUiState,
    isDownloadingPdf: Boolean,
    onDownloadPdf: () -> Unit,
    onSectionClick: (String) -> Unit
) {
    val expediente = uiState.expediente ?: return

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        // Header Blue Card
        item {
            RegistrationHeaderCard(expediente = expediente)
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }

        item {
            OutlinedButton(
                onClick = onDownloadPdf,
                enabled = !isDownloadingPdf,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .height(44.dp),
                border = ButtonDefaults.outlinedButtonBorder.copy(width = 1.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = AdtPrimary)
            ) {
                if (isDownloadingPdf) {
                    CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = AdtPrimary)
                    Spacer(modifier = Modifier.width(8.dp))
                } else {
                    Icon(Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                }
                Text("Descargar Resumen PDF", fontWeight = FontWeight.SemiBold)
            }
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }

        // Mapear secciones dinámicamente basadas en el estado del expediente
        val sections = getSectionsForExpediente(expediente)
        
        items(sections) { section ->
            RegistrationSectionItem(
                title = section.title,
                subtitle = section.subtitle,
                icon = section.icon,
                status = section.status,
                onClick = { onSectionClick(section.title) }
            )
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
fun RegistrationHeaderCard(expediente: Expediente) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 16.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = AdtPrimary),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Person, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "ASESOR: ${expediente.asesoraId.name.uppercase()}",
                    color = Color.White.copy(alpha = 0.7f),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.weight(1f))

            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = expediente.clienteName,
                style = MaterialTheme.typography.headlineSmall,
                color = Color.White,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.fillMaxWidth()
            )

            Text(
                text = "ID: ${expediente.odooId} • ${expediente.vehiculoFormatted}",
                color = Color.White.copy(alpha = 0.7f),
                fontSize = 14.sp,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Circular Progress
            Box(contentAlignment = Alignment.Center) {
                CircularProgressIndicator(
                    progress = { expediente.completionPercentage / 100f },
                    modifier = Modifier.size(100.dp),
                    color = Color.White,
                    strokeWidth = 8.dp,
                    trackColor = Color.White.copy(alpha = 0.2f),
                    strokeCap = StrokeCap.Round
                )
                Text(
                    text = "${expediente.completionPercentage}%",
                    color = Color.White,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "Progreso del expediente",
                color = Color.White.copy(alpha = 0.6f),
                fontSize = 12.sp
            )

            Spacer(modifier = Modifier.height(12.dp))
            // Badge Aprobado/Estado
            Surface(
                color = if (expediente.state == ExpedienteState.COMPLETO || expediente.state == ExpedienteState.APROBADO_SIN_DESEMBOLSO)
                    Color(0xFF4CAF50) else Color.White.copy(alpha = 0.2f),
                shape = RoundedCornerShape(20.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        if (expediente.state.isHistory()) Icons.Default.CheckCircle else Icons.Default.Info,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(12.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = expediente.state.displayName.uppercase(),
                        color = Color.White,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
fun RegistrationSectionItem(
    title: String,
    subtitle: String,
    icon: ImageVector,
    status: SectionStatus,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                modifier = Modifier.size(48.dp),
                color = Color(0xFFF5F6F9),
                shape = RoundedCornerShape(12.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = status.color,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(text = title, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold)
                Text(text = subtitle, style = MaterialTheme.typography.bodySmall, color = AdtTextSecondary)
            }

            Surface(
                color = status.bgColor,
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(
                    text = status.label,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = status.color
                )
            }

            Spacer(modifier = Modifier.width(8.dp))
            Icon(Icons.Default.ChevronRight, contentDescription = null, tint = Color.LightGray)
        }
    }
}

// Logic to map Expediente data to the visual sections
private fun getSectionsForExpediente(expediente: Expediente): List<SectionData> {
    val isPeruvian = expediente.clienteNationality?.lowercase()?.contains("peru") == true
    val isMototaxista = expediente.clienteOccupation?.lowercase()?.contains("mototaxi") == true
    val isAlquilada = expediente.tipoVivienda?.lowercase() == "alquilada"

    val identityStatus = if (isPeruvian) {
        if (expediente.fotoDniFrentePresent && expediente.fotoDniReversoPresent) SectionStatus.COMPLETO else SectionStatus.INCOMPLETO
    } else {
        val ceComplete = expediente.fotoCeFrentePresent && expediente.fotoCeReversoPresent
        val passportComplete = expediente.fotoPasaporteFrentePresent && expediente.fotoPasaporteReversoPresent
        if (ceComplete && passportComplete) SectionStatus.COMPLETO else SectionStatus.INCOMPLETO
    }

    val incomeOccupationStatus = if (isMototaxista) {
        val mototaxiDocsComplete =
            expediente.fotoMotoPresent &&
            expediente.fotoSoatPresent &&
            expediente.fotoTarjetaPropiedadFrentePresent &&
            expediente.fotoTarjetaPropiedadReversoPresent

        // fotoIngresosPresent se mantiene como flag agregado de backend para la sección.
        if (mototaxiDocsComplete) SectionStatus.COMPLETO else SectionStatus.INCOMPLETO
    } else {
        val nonMototaxiDocsComplete =
            expediente.fotoLugarTrabajoPresent &&
            expediente.fotoLugarNegocioPresent &&
            expediente.fotoBoletasPresent &&
            expediente.fotoEstadoCuentaPresent && expediente.fotoIngresosPresent

        if (nonMototaxiDocsComplete) SectionStatus.COMPLETO else SectionStatus.INCOMPLETO
    }

    val viviendaStatus = run {
        val baseDocsComplete =
            expediente.fotoUbicacionActualPresent &&
            expediente.fotoFachadaDomicilioPresent

        val baseFieldsComplete =
            !expediente.tipoVivienda.isNullOrBlank() &&
            !expediente.tiempoViviendo.isNullOrBlank()

        val rentalFieldsComplete =
            !isAlquilada || (
                expediente.fotoContratoAlquilerPresent &&
                    !expediente.propietarioContacto.isNullOrBlank()
                )

        if (baseDocsComplete && baseFieldsComplete && rentalFieldsComplete) {
            SectionStatus.COMPLETO
        } else {
            SectionStatus.INCOMPLETO
        }
    }

    val referencesCompletedCount = listOf(
        expediente.ref1Name,
        expediente.ref2Name,
        expediente.ref3Name,
        expediente.ref4Name
    ).count { !it.isNullOrBlank() }

    val referencesStatus = when (referencesCompletedCount) {
        4 -> SectionStatus.COMPLETO
        0 -> SectionStatus.PENDIENTE
        else -> SectionStatus.INCOMPLETO
    }

    return listOf(
        SectionData(
            "1. Datos Generales",
            "Información personal básica", 
            Icons.Default.Description,
            SectionStatus.COMPLETO
        ),
        SectionData(
            "2. Documento de Identidad",
            if (isPeruvian) "Captura de DNI frontal/reverso" else "CE o Pasaporte vigente", 
            Icons.Default.Badge,
            identityStatus
        ),
        SectionData(
            "3. Licencia de Conducir",
            "Licencia vigente",
            Icons.Default.ContentPasteGo,
            if (expediente.fotoLicenciaPresent) SectionStatus.COMPLETO else SectionStatus.INCOMPLETO
        ),
        SectionData(
            "4. Recibo de luz o agua",
            "Últimos 2 meses",
            Icons.Default.ContentPasteGo,
            if (expediente.fotoReciboPresent) SectionStatus.COMPLETO else SectionStatus.INCOMPLETO
        ),
        SectionData(
            "5. Sentinel",
            "Score Deudas",
            Icons.Default.ContentPasteGo,
            if (expediente.fotoSentinel1Present && expediente.fotoSentinel2Present) SectionStatus.COMPLETO else SectionStatus.INCOMPLETO
        ),
        SectionData(
            "6. Ingresos y Ocupación",
            "Boletas y sustento laboral",
            Icons.Default.Work,
            incomeOccupationStatus
        ),
        SectionData(
            "7. Domicilio y Vivienda",
            "Geolocalización y servicios", 
            Icons.Default.Home,
            viviendaStatus
        ),

        SectionData(
            "8. Referencias",
            "Familiares y comerciales", 
            Icons.Default.Groups,
            referencesStatus
        )
    )
}

data class SectionData(val title: String, val subtitle: String, val icon: ImageVector, val status: SectionStatus)

enum class SectionStatus(val label: String, val color: Color, val bgColor: Color) {
    COMPLETO("COMPLETO", Color(0xFF2E7D32), Color(0xFFE8F5E9)),
    INCOMPLETO("INCOMPLETO", Color(0xFFF57F17), Color(0xFFFFF9C4)),
    PENDIENTE("PENDIENTE", Color(0xFFBF360C), Color(0xFFFFEDE1))
}

@Composable
fun ErrorState(message: String) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(32.dp)) {
            Icon(Icons.Filled.Warning, contentDescription = null, tint = Color(0xFFEF4444), modifier = Modifier.size(64.dp))
            Spacer(modifier = Modifier.height(16.dp))
            Text(text = message, color = Color(0xFF6B7280), textAlign = androidx.compose.ui.text.style.TextAlign.Center)
        }
    }
}

@Preview(showBackground = true)
@Composable
fun ExpedienteDetailsScreenPreview() {
    val mockExpediente = Expediente(
        id = 1,
        state = ExpedienteState.INCOMPLETO_EXPEDIENTE,
        clienteId = Cliente(1, "Samuel Atensio Villanueva", "44556677", "peruana", "Peruana", "mototaxista", "Mototaxista", null, null, null, null, null, null, null, null, null),
        asesoraId = Asesor(1, "Admin", null),
        fecha = "2023-11-15",
        fechaRechazo = null,
        motivoRechazo = null,
        vehiculo = "Crédito Personal",
        clienteNationality = "Peruano",
        clienteOccupation = "Administrador",
        missing = listOf("foto_recibo"),
        fotoDniFrentePresent = true, fotoDniReversoPresent = true,
        fotoCeFrentePresent = false, fotoCeReversoPresent = false,
        fotoPasaporteFrentePresent = false, fotoPasaporteReversoPresent = false,
        fotoLicenciaPresent = true, fotoViviendaPresent = false,
        fotoUbicacionActualPresent = false, fotoFachadaDomicilioPresent = false,
        fotoContratoAlquilerPresent = false, fotoIngresosPresent = false,
        fotoReciboPresent = false, fotoMotoPresent = false,
        fotoSoatPresent = false, fotoTarjetaPropiedadFrentePresent = false,
        fotoTarjetaPropiedadReversoPresent = false, fotoLugarTrabajoPresent = false,
        fotoLugarNegocioPresent = false, fotoBoletasPresent = false,
        fotoEstadoCuentaPresent = false, fotoSentinel1Present = false,
        fotoSentinel2Present = false, ref1Name = null, ref2Name = null,
        ref3Name = null, ref4Name = null
    )

    MaterialTheme {
        ExpedienteDetailsContent(
            uiState = ExpedienteDetailsUiState(expediente = mockExpediente),
            isDownloadingPdf = false,
            onDownloadPdf = {},
            onSectionClick = {}
        )
    }
}

private fun saveAndOpenPdf(context: Context, payload: ExpedientePdfDownload): Boolean {
    return try {
        // Validar que hay contenido en bytes
        if (payload.pdfBytes.isEmpty()) {
            Toast.makeText(context, "El PDF está vacío", Toast.LENGTH_LONG).show()
            return false
        }

        val file = try {
            val fileName = if (payload.filename.endsWith(".pdf", ignoreCase = true)) payload.filename else "${payload.filename}.pdf"
            val filesDir = context.getExternalFilesDir(null)
            if (filesDir == null) {
                Toast.makeText(context, "No se puede acceder al directorio de archivos", Toast.LENGTH_LONG).show()
                return false
            }
            val file = File(filesDir, fileName)
            file.outputStream().use { it.write(payload.pdfBytes) }
            file
        } catch (e: Exception) {
            Toast.makeText(context, "Error guardando PDF: ${e.message}", Toast.LENGTH_LONG).show()
            return false
        }

        val uri: Uri = try {
            FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )
        } catch (e: Exception) {
            Toast.makeText(context, "Error generando URI del PDF: ${e.message}", Toast.LENGTH_LONG).show()
            return false
        }

        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, payload.mimetype.ifBlank { "application/pdf" })
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }

        try {
            context.startActivity(intent)
            true
        } catch (_: ActivityNotFoundException) {
            Toast.makeText(context, "No hay app para abrir PDF", Toast.LENGTH_LONG).show()
            false
        }
    } catch (e: Exception) {
        Toast.makeText(context, "Error inesperado: ${e.message}", Toast.LENGTH_LONG).show()
        false
    }
}

