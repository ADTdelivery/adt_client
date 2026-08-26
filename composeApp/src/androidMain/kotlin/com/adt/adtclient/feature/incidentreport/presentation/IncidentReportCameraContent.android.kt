package com.adt.adtclient.feature.incidentreport.presentation

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.lifecycle.awaitInstance
import androidx.camera.video.FileOutputOptions
import androidx.camera.video.Quality
import androidx.camera.video.QualitySelector
import androidx.camera.video.Recorder
import androidx.camera.video.Recording
import androidx.camera.video.VideoCapture
import androidx.camera.video.VideoRecordEvent
import androidx.camera.view.PreviewView
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.adt.adtclient.core.platform.PlatformActions
import java.io.File

/**
 * Viewfinder real (CameraX) — ver doc comment de `IncidentReportCameraContent.kt`
 * para el porqué de `expect`/`actual` acá y de que esta sea la única `actual`
 * con cámara de verdad. Sin audio en el video grabado (el manifest no declara
 * `RECORD_AUDIO` — decisión deliberada del resto del módulo, ver
 * `PlatformActions.recordAudio`).
 *
 * Sin UI propia de "cámara no lista"/permiso denegado — el hint "Apunta y
 * captura" y el resto del chrome ahora los pone `CapturarEvidenciaScreen`
 * como overlay común a Android/iOS (rediseño a pantalla completa,
 * `context/screen_security2.png`). Acá solo se avisa por [onError] (la
 * pantalla lo muestra como toast) y se deja el `PreviewView` sin cámara
 * vinculada (negro) hasta que el permiso se conceda.
 */
@Composable
actual fun CamaraEnVivoContent(
    modoVideo: Boolean,
    flashOn: Boolean,
    triggerCapture: Int,
    platformActions: PlatformActions,
    onFotoCapturada: (String) -> Unit,
    onVideoIniciado: () -> Unit,
    onVideoCapturado: (String) -> Unit,
    onError: (String) -> Unit,
    modifier: Modifier
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val onErrorState = rememberUpdatedState(onError)

    var permisoConcedido by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
        )
    }
    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        permisoConcedido = granted
        if (!granted) {
            onErrorState.value("Necesitamos acceso a la cámara para capturar evidencia. Activalo en los ajustes de la app.")
        }
    }
    LaunchedEffect(Unit) {
        if (!permisoConcedido) permissionLauncher.launch(Manifest.permission.CAMERA)
    }

    var imageCapture by remember { mutableStateOf<ImageCapture?>(null) }
    var videoCapture by remember { mutableStateOf<VideoCapture<Recorder>?>(null) }
    var camaraLista by remember { mutableStateOf(false) }
    var grabacionActiva by remember { mutableStateOf<Recording?>(null) }
    var cameraProvider by remember { mutableStateOf<ProcessCameraProvider?>(null) }
    val previewView = remember { PreviewView(context) }

    // `awaitInstance` (suspend) en vez de `getInstance(context)` + `ListenableFuture` a
    // propósito: esta última falló en compilar acá (classpath sin `guava`/
    // `listenablefuture` resuelto en el módulo Android de este proyecto KMP) — evitarla
    // por completo es más simple que agregar esa dependencia aparte.
    LaunchedEffect(lifecycleOwner, permisoConcedido) {
        if (!permisoConcedido) return@LaunchedEffect
        val provider = ProcessCameraProvider.awaitInstance(context)
        cameraProvider = provider
        val preview = Preview.Builder().build().also { it.surfaceProvider = previewView.surfaceProvider }
        val capture = ImageCapture.Builder().build()
        val recorder = Recorder.Builder().setQualitySelector(QualitySelector.from(Quality.HD)).build()
        val video = VideoCapture.withOutput(recorder)
        runCatching {
            provider.unbindAll()
            provider.bindToLifecycle(lifecycleOwner, CameraSelector.DEFAULT_BACK_CAMERA, preview, capture, video)
        }.onSuccess {
            imageCapture = capture
            videoCapture = video
            camaraLista = true
        }.onFailure { error ->
            onErrorState.value("No se pudo iniciar la cámara: ${error.message}")
        }
    }

    DisposableEffect(Unit) {
        onDispose { cameraProvider?.unbindAll() }
    }

    // Torch como "flash" del viewfinder — simplificación deliberada: cubre
    // tanto foto como video con un único toggle, en vez de un flash tipo
    // estrobo solo-en-el-instante-de-captura (ImageCapture.FLASH_MODE_ON no
    // existe como concepto para VideoCapture).
    LaunchedEffect(imageCapture, flashOn) {
        imageCapture?.flashMode = if (flashOn) ImageCapture.FLASH_MODE_ON else ImageCapture.FLASH_MODE_OFF
    }

    LaunchedEffect(triggerCapture) {
        if (triggerCapture <= 0 || !camaraLista) return@LaunchedEffect
        if (modoVideo) {
            val activa = grabacionActiva
            if (activa == null) {
                val capture = videoCapture ?: return@LaunchedEffect
                val tempFile = File.createTempFile("evidencia_video_", ".mp4", context.cacheDir)
                val outputOptions = FileOutputOptions.Builder(tempFile).build()
                onVideoIniciado()
                grabacionActiva = capture.output
                    .prepareRecording(context, outputOptions)
                    .start(ContextCompat.getMainExecutor(context)) { event ->
                        if (event is VideoRecordEvent.Finalize) {
                            grabacionActiva = null
                            if (!event.hasError()) {
                                onVideoCapturado(tempFile.absolutePath)
                            } else {
                                onErrorState.value("No se pudo grabar el video (código ${event.error})")
                            }
                        }
                    }
            } else {
                activa.stop()
            }
        } else {
            val capture = imageCapture ?: return@LaunchedEffect
            val tempFile = File.createTempFile("evidencia_foto_", ".jpg", context.cacheDir)
            val outputOptions = ImageCapture.OutputFileOptions.Builder(tempFile).build()
            capture.takePicture(
                outputOptions,
                ContextCompat.getMainExecutor(context),
                object : ImageCapture.OnImageSavedCallback {
                    override fun onImageSaved(output: ImageCapture.OutputFileResults) {
                        onFotoCapturada(tempFile.absolutePath)
                    }

                    override fun onError(exception: ImageCaptureException) {
                        onErrorState.value("No se pudo tomar la foto: ${exception.message}")
                    }
                }
            )
        }
    }

    AndroidView(factory = { previewView }, modifier = modifier.fillMaxSize())
}
