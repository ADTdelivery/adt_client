package com.adt.adtclient.sell.ui.components

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import coil.compose.AsyncImage
import java.io.File
import java.text.SimpleDateFormat
import java.util.*

// ─────────────────────────────────────────────────────────────────
// HELPER FUNCTIONS  (shared across all screens)
// ─────────────────────────────────────────────────────────────────

/** Creates a new empty JPEG file in the app's external files directory. */
fun createImageFile(context: Context): File {
    val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
    val storageDir = context.getExternalFilesDir(null)
    return File.createTempFile("JPEG_${timeStamp}_", ".jpg", storageDir)
}

/** Copies a content URI to a local file and returns its absolute path, or null on error. */
fun saveUriToFile(context: Context, uri: Uri): String? {
    return try {
        val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
        val inputStream = context.contentResolver.openInputStream(uri)
        val file = File(context.getExternalFilesDir(null), "JPEG_${timeStamp}_gallery.jpg")
        inputStream?.use { input ->
            file.outputStream().use { output -> input.copyTo(output) }
        }
        file.absolutePath
    } catch (e: Exception) {
        e.printStackTrace()
        null
    }
}

/** Converts a local image file to a Base64-encoded string (no wrap), or null on error. */
fun convertImageToBase64(filePath: String): String? {
    return try {
        val file = File(filePath)
        if (!file.exists()) return null
        android.util.Base64.encodeToString(file.readBytes(), android.util.Base64.NO_WRAP)
    } catch (e: Exception) {
        e.printStackTrace()
        null
    }
}

// ─────────────────────────────────────────────────────────────────
// COMPOSABLE HOOK
// ─────────────────────────────────────────────────────────────────

/**
 * Remembers all Activity-result launchers needed to capture or pick a photo and
 * exposes simple [openCamera] / [openGallery] callbacks.
 *
 * @param onPathReady Called with the **local file path** once a photo is captured
 *                    or picked from the gallery. Convert it to Base64 with
 *                    [convertImageToBase64] before sending to the server.
 */
@Stable
class DocumentPhotoCaptureState(
    val openCamera: () -> Unit,
    val openGallery: () -> Unit
)

@Composable
fun rememberDocumentPhotoCapture(
    onPathReady: (filePath: String) -> Unit
): DocumentPhotoCaptureState {
    val context = LocalContext.current
    var photoUri by remember { mutableStateOf<Uri?>(null) }
    var currentPhotoPath by remember { mutableStateOf<String?>(null) }

    // ── Camera result ──────────────────────────────────────────────
    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        if (success && currentPhotoPath != null) {
            onPathReady(currentPhotoPath!!)
        }
    }

    // ── Gallery result ─────────────────────────────────────────────
    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            val path = saveUriToFile(context, it)
            if (path != null) onPathReady(path)
        }
    }

    // ── Camera permission ──────────────────────────────────────────
    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            val file = createImageFile(context)
            currentPhotoPath = file.absolutePath
            photoUri = FileProvider.getUriForFile(context, "${context.packageName}.sellprovider", file)
            photoUri?.let { cameraLauncher.launch(it) }
        } else {
            Toast.makeText(context, "Se requiere permiso de cámara para tomar fotos", Toast.LENGTH_SHORT).show()
        }
    }

    // ── Helpers ────────────────────────────────────────────────────
    fun openCamera() {
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
            val file = createImageFile(context)
            currentPhotoPath = file.absolutePath
            photoUri = FileProvider.getUriForFile(context, "${context.packageName}.sellprovider", file)
            photoUri?.let { cameraLauncher.launch(it) }
        } else {
            cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    fun openGallery() {
        galleryLauncher.launch("image/*")
    }

    return remember { DocumentPhotoCaptureState(::openCamera, ::openGallery) }
}

// ─────────────────────────────────────────────────────────────────
// REUSABLE COMPOSABLE — DocumentUploadCard
// ─────────────────────────────────────────────────────────────────

private val AdtPrimary = Color(0xFF1A237E)
private val ColorSuccess = Color(0xFF4CAF50)
private val ColorWarning = Color(0xFFFF9800)
private val ColorError = Color(0xFFEF4444)

/**
 * A generic document-upload card used across multiple screens.
 *
 * Displays:
 * - A title + optional subtitle row with a status badge
 * - A 180dp placeholder (or uploaded indicator) in the centre
 * - **Cámara** and **Galería** buttons when no image has been uploaded yet
 * - An optional observation banner for "observed" state
 *
 * @param title        Primary label shown above the card.
 * @param subtitle     Optional secondary label (e.g., "JPG, PNG – Máx 5MB").
 * @param isUploaded   Whether a photo is already present.
 * @param statusState  One of: "accepted", "observed", "pending".
 * @param observation  Observation text shown when [statusState] == "observed".
 * @param onPhotoReady Called with the **local file path** after capture / pick.
 *                     Callers should convert to Base64 and persist via ViewModel.
 */
@Composable
fun DocumentUploadCard(
    title: String,
    subtitle: String? = null,
    isUploaded: Boolean = false,
    statusState: String = "pending",
    observation: String? = null,
    onPhotoReady: (filePath: String) -> Unit
) {
    // Remembers the path of the last photo taken/picked during this composition.
    // When non-null it takes priority over the generic isUploaded checkmark.
    var capturedPath by remember { mutableStateOf<String?>(null) }

    val capture = rememberDocumentPhotoCapture { path ->
        capturedPath = path
        onPhotoReady(path)
    }

    val hasLocalPhoto = capturedPath != null
    val showUploaded = isUploaded || hasLocalPhoto
    val statusLabel = when (statusState) {
        "accepted" -> "ACEPTADO"
        "observed" -> "OBSERVADO"
        else -> if (showUploaded) "SUBIDO" else "PENDIENTE"
    }
    val statusColor = when (statusState) {
        "accepted" -> ColorSuccess
        "observed" -> ColorError
        else -> if (showUploaded) ColorSuccess else ColorWarning
    }

    Column(modifier = Modifier.fillMaxWidth()) {

        // ── Header row: title + badge ──────────────────────────────
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF49454F)
                )
                if (subtitle != null) {
                    Text(
                        text = subtitle,
                        fontSize = 12.sp,
                        color = Color(0xFF49454F).copy(alpha = 0.7f)
                    )
                }
            }
            Surface(
                color = statusColor.copy(alpha = 0.1f),
                shape = RoundedCornerShape(4.dp)
            ) {
                Text(
                    text = statusLabel,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = statusColor
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // ── Photo placeholder / uploaded indicator ─────────────────
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .height(180.dp),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = if (!showUploaded) BorderStroke(1.dp, Color.LightGray.copy(alpha = 0.5f)) else null
        ) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                when {
                    // Priority 1: show the locally captured/picked photo
                    hasLocalPhoto -> {
                        AsyncImage(
                            model = File(capturedPath!!),
                            contentDescription = title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        // Small re-take overlay button (bottom-right)
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(8.dp),
                            contentAlignment = Alignment.BottomEnd
                        ) {
                            Surface(
                                color = Color.Black.copy(alpha = 0.5f),
                                shape = RoundedCornerShape(20.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        Icons.Default.Refresh,
                                        contentDescription = "Cambiar foto",
                                        tint = Color.White,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "Cambiar",
                                        fontSize = 11.sp,
                                        color = Color.White,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                            }
                        }
                    }
                    // Priority 2: previously uploaded (from server), no local path yet
                    isUploaded -> {
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .background(ColorSuccess.copy(alpha = 0.1f), RoundedCornerShape(28.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = ColorSuccess,
                                modifier = Modifier.size(32.dp)
                            )
                        }
                    }
                    // Priority 3: nothing uploaded yet
                    else -> {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                Icons.Default.CloudUpload,
                                contentDescription = null,
                                tint = AdtPrimary,
                                modifier = Modifier.size(36.dp)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Subir documento",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = AdtPrimary
                            )
                            if (subtitle != null) {
                                Text(
                                    text = subtitle,
                                    fontSize = 12.sp,
                                    color = Color(0xFF49454F).copy(alpha = 0.6f)
                                )
                            }
                        }
                    }
                }
            }
        }

        // ── Camera / Gallery buttons ───────────────────────────────
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(
                onClick = capture.openCamera,
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = AdtPrimary)
            ) {
                Icon(Icons.Default.CameraAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Cámara")
            }
            OutlinedButton(
                onClick = capture.openGallery,
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = AdtPrimary)
            ) {
                Icon(Icons.Default.Image, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Galería")
            }
        }

        // ── Observation banner ─────────────────────────────────────
        if (statusState == "observed" && observation != null) {
            Spacer(modifier = Modifier.height(8.dp))
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = ColorError.copy(alpha = 0.05f),
                shape = RoundedCornerShape(8.dp),
                border = BorderStroke(1.dp, ColorError.copy(alpha = 0.15f))
            ) {
                Row(modifier = Modifier.padding(12.dp)) {
                    Icon(
                        Icons.Default.Info,
                        contentDescription = null,
                        tint = ColorError,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "OBSERVACIÓN DEL EVALUADOR",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = ColorError
                        )
                        Text(
                            text = observation,
                            fontSize = 13.sp,
                            color = ColorError.copy(alpha = 0.8f),
                            modifier = Modifier.padding(top = 2.dp)
                        )
                    }
                }
            }
        }
    }
}

