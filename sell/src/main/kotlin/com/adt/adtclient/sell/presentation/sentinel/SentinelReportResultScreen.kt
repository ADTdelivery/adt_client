package com.adt.adtclient.sell.presentation.sentinel

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.util.Base64
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.FileProvider
import com.adt.adtclient.sell.data.model.SentinelReportData
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SentinelReportResultScreen(
    report: SentinelReportData,
    onBackClick: () -> Unit = {},
    onSearchAgain: () -> Unit = {}
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    // Convert images to bitmaps
    val bitmaps = remember(report) {
        // Check if we have the new images array
        if (!report.images.isNullOrEmpty()) {
            report.images.mapNotNull { image ->
                try {
                    val imageBytes = Base64.decode(image.imageBase64, Base64.DEFAULT)
                    val bitmap = BitmapFactory.decodeByteArray(imageBytes, 0, imageBytes.size)
                    Pair(bitmap, image)
                } catch (e: Exception) {
                    null
                }
            }
        } else {
            // Fallback to old single image format for backward compatibility
            try {
                if (!report.imageBase64.isNullOrEmpty()) {
                    val imageBytes = Base64.decode(report.imageBase64, Base64.DEFAULT)
                    val bitmap = BitmapFactory.decodeByteArray(imageBytes, 0, imageBytes.size)
                    listOf(Pair(bitmap, null))
                } else {
                    emptyList()
                }
            } catch (e: Exception) {
                emptyList()
            }
        }
    }

    var selectedImageIndex by remember { mutableStateOf(0) }

    // Fallback download without notification
    fun downloadWithoutNotification() {
        coroutineScope.launch {
            withContext(Dispatchers.IO) {
                try {
                    var successCount = 0
                    bitmaps.forEachIndexed { index, (bitmap, imageData) ->
                        val filename = imageData?.imageFilename ?: report.imageFilename
                            ?: "sentinel_${report.documentNumber}_${index + 1}_${System.currentTimeMillis()}.jpg"

                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                            val values = ContentValues().apply {
                                put(MediaStore.Images.Media.DISPLAY_NAME, filename)
                                put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
                                put(
                                    MediaStore.Images.Media.RELATIVE_PATH,
                                    Environment.DIRECTORY_PICTURES + "/Sentinel"
                                )
                            }

                            val uri = context.contentResolver.insert(
                                MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                                values
                            )

                            uri?.let {
                                context.contentResolver.openOutputStream(it)?.use { outputStream ->
                                    bitmap.compress(Bitmap.CompressFormat.JPEG, 95, outputStream)
                                    successCount++
                                }
                            }
                        } else {
                            val imagesDir = Environment.getExternalStoragePublicDirectory(
                                Environment.DIRECTORY_PICTURES
                            ).toString() + "/Sentinel"
                            val directory = File(imagesDir)
                            if (!directory.exists()) {
                                directory.mkdirs()
                            }

                            val file = File(directory, filename)
                            FileOutputStream(file).use { outputStream ->
                                bitmap.compress(Bitmap.CompressFormat.JPEG, 95, outputStream)
                                successCount++
                            }
                        }
                    }

                    withContext(Dispatchers.Main) {
                        if (successCount == bitmaps.size) {
                            Toast.makeText(
                                context,
                                if (bitmaps.size == 1) "Imagen descargada en Pictures/Sentinel"
                                else "$successCount imágenes descargadas en Pictures/Sentinel",
                                Toast.LENGTH_LONG
                            ).show()
                        } else {
                            Toast.makeText(
                                context,
                                "Se descargaron $successCount de ${bitmaps.size} imágenes",
                                Toast.LENGTH_LONG
                            ).show()
                        }
                    }
                } catch (e: Exception) {
                    withContext(Dispatchers.Main) {
                        Toast.makeText(
                            context,
                            "Error al descargar las imágenes: ${e.message}",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
            }
        }
    }

    // Create notification channel
    fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val name = "Descargas Sentinel"
            val descriptionText = "Notificaciones para descargas de reportes Sentinel"
            val importance = NotificationManager.IMPORTANCE_LOW
            val channel = NotificationChannel("sentinel_downloads", name, importance).apply {
                description = descriptionText
            }
            val notificationManager: NotificationManager =
                context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }

    fun downloadImage() {
        coroutineScope.launch {
            if (bitmaps.isEmpty()) {
                Toast.makeText(
                    context,
                    "No hay imágenes disponibles para descargar",
                    Toast.LENGTH_SHORT
                ).show()
                return@launch
            }

            // Check notification permission for Android 13+
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                if (ActivityCompat.checkSelfPermission(
                        context,
                        Manifest.permission.POST_NOTIFICATIONS
                    ) != PackageManager.PERMISSION_GRANTED
                ) {
                    // No permission, download without notification
                    downloadWithoutNotification()
                    return@launch
                }
            }

            createNotificationChannel()

            val notificationId = System.currentTimeMillis().toInt()
            val notificationManager = NotificationManagerCompat.from(context)

            // Show initial notification
            val builder = NotificationCompat.Builder(context, "sentinel_downloads")
                .setSmallIcon(android.R.drawable.stat_sys_download)
                .setContentTitle("Descargando reportes Sentinel")
                .setContentText("Preparando descarga...")
                .setPriority(NotificationCompat.PRIORITY_LOW)
                .setOngoing(true)
                .setProgress(bitmaps.size, 0, false)

            if (ActivityCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS
                ) == PackageManager.PERMISSION_GRANTED
            ) {
                notificationManager.notify(notificationId, builder.build())
            }

            withContext(Dispatchers.IO) {
                try {
                    var successCount = 0
                    val downloadedFiles = mutableListOf<File>()
                    val sentinelDir: File?

                    // Determine directory based on API level
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                        sentinelDir = null // Using MediaStore
                    } else {
                        val imagesDir = Environment.getExternalStoragePublicDirectory(
                            Environment.DIRECTORY_PICTURES
                        ).toString() + "/Sentinel"
                        sentinelDir = File(imagesDir)
                        if (!sentinelDir.exists()) {
                            sentinelDir.mkdirs()
                        }
                    }

                    bitmaps.forEachIndexed { index, (bitmap, imageData) ->
                        try {
                            val filename = imageData?.imageFilename ?: report.imageFilename
                                ?: "sentinel_${report.documentNumber}_${index + 1}_${System.currentTimeMillis()}.jpg"

                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                                // Use MediaStore for Android Q+
                                val values = ContentValues().apply {
                                    put(MediaStore.Images.Media.DISPLAY_NAME, filename)
                                    put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
                                    put(
                                        MediaStore.Images.Media.RELATIVE_PATH,
                                        Environment.DIRECTORY_PICTURES + "/Sentinel"
                                    )
                                }

                                val uri = context.contentResolver.insert(
                                    MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                                    values
                                )

                                uri?.let {
                                    context.contentResolver.openOutputStream(it)
                                        ?.use { outputStream ->
                                            bitmap.compress(
                                                Bitmap.CompressFormat.JPEG,
                                                95,
                                                outputStream
                                            )
                                            successCount++
                                        }
                                }
                            } else {
                                // Use File for older Android versions
                                val file = File(sentinelDir, filename)
                                FileOutputStream(file).use { outputStream ->
                                    bitmap.compress(Bitmap.CompressFormat.JPEG, 95, outputStream)
                                    successCount++
                                    downloadedFiles.add(file)
                                }
                            }

                            // Update progress
                            withContext(Dispatchers.Main) {
                                builder.setProgress(bitmaps.size, successCount, false)
                                    .setContentText("Descargando $successCount de ${bitmaps.size}...")
                                if (ActivityCompat.checkSelfPermission(
                                        context,
                                        Manifest.permission.POST_NOTIFICATIONS
                                    ) == PackageManager.PERMISSION_GRANTED
                                ) {
                                    notificationManager.notify(notificationId, builder.build())
                                }
                            }

                            // Small delay to show progress
                            delay(100)
                        } catch (e: Exception) {
                            // Continue with next image
                        }
                    }

                    withContext(Dispatchers.Main) {
                        if (successCount > 0) {
                            // Create intent to open the folder
                            val intent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                                // For Android Q+, open gallery with Sentinel folder
                                Intent(Intent.ACTION_VIEW).apply {
                                    type = "image/*"
                                    flags = Intent.FLAG_ACTIVITY_NEW_TASK
                                }
                            } else {
                                // For older versions, open file manager
                                Intent(Intent.ACTION_VIEW).apply {
                                    if (downloadedFiles.isNotEmpty()) {
                                        val fileUri = FileProvider.getUriForFile(
                                            context,
                                            "${context.packageName}.sellprovider",
                                            downloadedFiles[0].parentFile ?: downloadedFiles[0]
                                        )
                                        setDataAndType(fileUri, "resource/folder")
                                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                    } else {
                                        setDataAndType(
                                            Uri.parse("content://media/internal/images/media"),
                                            "image/*"
                                        )
                                    }
                                    flags = Intent.FLAG_ACTIVITY_NEW_TASK
                                }
                            }

                            val pendingIntent = PendingIntent.getActivity(
                                context,
                                0,
                                intent,
                                PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
                            )

                            // Show success notification
                            val successBuilder =
                                NotificationCompat.Builder(context, "sentinel_downloads")
                                    .setSmallIcon(android.R.drawable.stat_sys_download_done)
                                    .setContentTitle("Descarga completada")
                                    .setContentText(
                                        if (successCount == 1) "1 imagen descargada"
                                        else "$successCount imágenes descargadas"
                                    )
                                    .setSubText("Toca para ver en Galería")
                                    .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                                    .setAutoCancel(true)
                                    .setOngoing(false)
                                    .setContentIntent(pendingIntent)

                            if (ActivityCompat.checkSelfPermission(
                                    context,
                                    Manifest.permission.POST_NOTIFICATIONS
                                ) == PackageManager.PERMISSION_GRANTED
                            ) {
                                notificationManager.notify(notificationId, successBuilder.build())
                            }

                            Toast.makeText(
                                context,
                                if (successCount == 1) "Imagen descargada en Pictures/Sentinel"
                                else "$successCount imágenes descargadas en Pictures/Sentinel",
                                Toast.LENGTH_LONG
                            ).show()
                        } else {
                            // Remove notification if failed
                            notificationManager.cancel(notificationId)
                            Toast.makeText(
                                context,
                                "Error al descargar las imágenes",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    }
                } catch (e: Exception) {
                    withContext(Dispatchers.Main) {
                        notificationManager.cancel(notificationId)
                        Toast.makeText(
                            context,
                            "Error al descargar las imágenes: ${e.message}",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Consulta Sentinel",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Atrás"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.White
                )
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFF5F5F5))
                .padding(paddingValues),
            horizontalAlignment = Alignment.CenterHorizontally,
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp)
        ) {
            item {
                Spacer(modifier = Modifier.height(24.dp))

                // Success Icon
                Box(
                    modifier = Modifier
                        .size(100.dp)
                        .background(
                            color = Color(0xFFE8F5E9),
                            shape = CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.CheckCircle,
                        contentDescription = "Success",
                        tint = Color(0xFF4CAF50),
                        modifier = Modifier.size(50.dp)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Report Information Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color.White
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp)
                    ) {
                        Text(
                            text = "Informe Encontrado",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF2E7D32)
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        // Document Number
                        InfoRow(
                            label = "Número de Documento:",
                            value = report.documentNumber
                        )

                        HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))

                        // Query Date
                        InfoRow(
                            label = "Fecha de Consulta:",
                            value = report.queryDate
                        )

                        HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))

                        // Query User
                        InfoRow(
                            label = "Consultado por:",
                            value = report.queryUser
                        )

                        HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))

                        // State
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Estado:",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.Gray
                            )
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = when (report.state.lowercase()) {
                                    "vigente" -> Color(0xFFE8F5E9)
                                    else -> Color(0xFFFFEBEE)
                                }
                            ) {
                                Text(
                                    text = report.state.uppercase(),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = when (report.state.lowercase()) {
                                        "vigente" -> Color(0xFF4CAF50)
                                        else -> Color(0xFFF44336)
                                    },
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Image Preview Card
                if (bitmaps.isNotEmpty()) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = Color.White
                        ),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Vista Previa del Reporte",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF643DF2)
                                )

                                if (bitmaps.size > 1) {
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = Color(0xFFEDE7F6)
                                    ) {
                                        Text(
                                            text = "${bitmaps.size} páginas",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = Color(0xFF643DF2),
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            // Image navigation (if multiple images)
                            if (bitmaps.size > 1) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    IconButton(
                                        onClick = {
                                            if (selectedImageIndex > 0) {
                                                selectedImageIndex--
                                            }
                                        },
                                        enabled = selectedImageIndex > 0
                                    ) {
                                        Icon(
                                            Icons.Filled.ArrowBack,
                                            contentDescription = "Anterior",
                                            tint = if (selectedImageIndex > 0) Color(0xFF643DF2) else Color.Gray
                                        )
                                    }

                                    Text(
                                        text = "Página ${selectedImageIndex + 1} de ${bitmaps.size}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Medium,
                                        modifier = Modifier.padding(horizontal = 16.dp)
                                    )

                                    IconButton(
                                        onClick = {
                                            if (selectedImageIndex < bitmaps.size - 1) {
                                                selectedImageIndex++
                                            }
                                        },
                                        enabled = selectedImageIndex < bitmaps.size - 1
                                    ) {
                                        Icon(
                                            Icons.Filled.ArrowForward,
                                            contentDescription = "Siguiente",
                                            tint = if (selectedImageIndex < bitmaps.size - 1) Color(0xFF643DF2) else Color.Gray
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(12.dp))
                            }

                            // Current image
                            val (currentBitmap, currentImageData) = bitmaps[selectedImageIndex]
                            Image(
                                bitmap = currentBitmap.asImageBitmap(),
                                contentDescription = "Sentinel Report Page ${selectedImageIndex + 1}",
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(max = 400.dp),
                                contentScale = ContentScale.Fit
                            )

                            // Image description (if available)
                            if (currentImageData != null && currentImageData.description.isNotEmpty()) {
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = currentImageData.description,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color.Gray,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }

                            // Filename (if available)
                            val filename = currentImageData?.imageFilename ?: report.imageFilename
                            if (filename?.isNotEmpty() == true) {
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = filename,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.LightGray,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))
                } else {
                    // Show placeholder if no image
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = Color.White
                        ),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "Vista Previa del Reporte",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF643DF2)
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            ImagePlaceholder()

                            val filename = report.imageFilename
                            if (filename?.isNotEmpty() == true) {
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = filename,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.Gray
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))
                }

                // Action Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Download Button
                    OutlinedButton(
                        onClick = { downloadImage() },
                        modifier = Modifier.weight(1f).height(56.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = Color(0xFF643DF2)
                        ),
                        enabled = bitmaps.isNotEmpty()
                    ) {
                        Icon(
                            Icons.Filled.Download,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Descargar",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }

                    // Search Again Button
                    Button(
                        onClick = onSearchAgain,
                        modifier = Modifier.weight(1f).height(56.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF643DF2)
                        )
                    ) {
                        Icon(
                            Icons.Filled.Search,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Nueva Búsqueda",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Info Message
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color(0xFFE3F2FD)
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(
                            Icons.Filled.Info,
                            contentDescription = null,
                            tint = Color(0xFF2196F3),
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = "Reutilice consultas del mes actual para optimizar costos.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color(0xFF1565C0)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

@Composable
fun ImagePlaceholder() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(250.dp)
            .background(
                color = Color(0xFFF5F5F5),
                shape = RoundedCornerShape(8.dp)
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = Icons.Filled.DateRange,
                contentDescription = null,
                tint = Color(0xFFBDBDBD),
                modifier = Modifier.size(64.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Vista previa no disponible",
                style = MaterialTheme.typography.bodyMedium,
                color = Color(0xFFBDBDBD)
            )
        }
    }
}

@Composable
fun InfoRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = Color.Gray
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium,
            color = Color.Black
        )
    }
}
