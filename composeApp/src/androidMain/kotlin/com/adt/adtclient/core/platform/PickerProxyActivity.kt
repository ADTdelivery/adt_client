package com.adt.adtclient.core.platform

import android.app.Activity
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.provider.OpenableColumns
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import android.Manifest
import android.content.pm.PackageManager
import android.widget.Toast
import java.io.File

class PickerProxyActivity : Activity() {
    companion object {
        var pendingCallback: ((String?) -> Unit)? = null
        const val EXTRA_MODE = "EXTRA_MODE"
        const val MODE_PICK = "PICK"
        const val MODE_TAKE = "TAKE"
        // Reportes de incidentes (app del vecino): evidencia en video/audio,
        // mismo patrón que foto — delegar a la app nativa (cámara/grabadora de
        // sonido) y devolver un uri/path local, sin UI ni permisos propios.
        const val MODE_PICK_VIDEO = "PICK_VIDEO"
        const val MODE_TAKE_VIDEO = "TAKE_VIDEO"
        const val MODE_RECORD_AUDIO = "RECORD_AUDIO"
        // Fallback de RECORD_AUDIO: muchos emuladores/celulares no traen una app de
        // grabadora de sonido instalada, así que también se puede elegir un audio
        // ya existente (grabado con otra app, WhatsApp, etc.).
        const val MODE_PICK_AUDIO = "PICK_AUDIO"
        const val REQ_PICK = 1001
        const val REQ_CAPTURE = 1002
        const val REQ_PERMISSIONS = 2001
        const val REQ_PICK_VIDEO = 1003
        const val REQ_CAPTURE_VIDEO = 1004
        const val REQ_RECORD_AUDIO = 1005
        const val REQ_PICK_AUDIO = 1006
    }

    private var tempImageFile: File? = null
    private var tempImageUri: Uri? = null
    private var requestedMode: String = MODE_PICK
    private var launched: Boolean = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requestedMode = intent?.getStringExtra(EXTRA_MODE) ?: MODE_PICK
        try {
            when (requestedMode) {
                MODE_TAKE, MODE_TAKE_VIDEO -> {
                    // Camera + video capture both need CAMERA permission.
                    if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {
                        ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.CAMERA), REQ_PERMISSIONS)
                        return
                    }
                    showToast("Permiso cámara concedido — abriendo cámara...")
                    if (requestedMode == MODE_TAKE_VIDEO) launchVideoCamera() else launchCamera()
                }
                MODE_PICK_VIDEO -> launchVideoPicker()
                MODE_RECORD_AUDIO -> launchAudioRecorder()
                MODE_PICK_AUDIO -> launchAudioPicker()
                else -> launchPicker()
            }
        } catch (ex: Exception) {
            pendingCallback?.invoke(null)
            pendingCallback = null
            showToast("Error al iniciar picker: ${ex.message}")
            finish()
        }
    }

    override fun onResume() {
        super.onResume()
        // If we were waiting for permission and user granted it but onRequestPermissionsResult didn't trigger launch,
        // attempt to launch camera once more.
        if (!launched && (requestedMode == MODE_TAKE || requestedMode == MODE_TAKE_VIDEO) &&
            ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
        ) {
            showToast("onResume: permiso detectado, abriendo cámara...")
            if (requestedMode == MODE_TAKE_VIDEO) launchVideoCamera() else launchCamera()
        }
    }

    private fun launchPicker() {
        val pick = Intent(Intent.ACTION_GET_CONTENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            type = "image/*"
        }
        try {
            startActivityForResult(Intent.createChooser(pick, "Selecciona imagen"), REQ_PICK)
        } catch (e: Exception) {
            pendingCallback?.invoke(null)
            pendingCallback = null
            showUserToast("No se pudo abrir selector de imágenes")
            finish()
        }
    }

    private fun launchVideoPicker() {
        val pick = Intent(Intent.ACTION_GET_CONTENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            type = "video/*"
        }
        try {
            startActivityForResult(Intent.createChooser(pick, "Selecciona video"), REQ_PICK_VIDEO)
            launched = true
        } catch (e: Exception) {
            pendingCallback?.invoke(null)
            pendingCallback = null
            showUserToast("No se pudo abrir selector de video")
            finish()
        }
    }

    private fun launchVideoCamera() {
        try {
            val tempVideoFile = File.createTempFile("capture_video_", ".mp4", cacheDir)
            val authority = "${applicationContext.packageName}.provider"
            val uri = try {
                FileProvider.getUriForFile(this, authority, tempVideoFile)
            } catch (fpEx: Exception) {
                null
            }
            tempImageFile = tempVideoFile
            tempImageUri = uri

            val take = Intent(MediaStore.ACTION_VIDEO_CAPTURE)
            if (uri != null) {
                take.putExtra(MediaStore.EXTRA_OUTPUT, uri)
                take.addFlags(Intent.FLAG_GRANT_WRITE_URI_PERMISSION or Intent.FLAG_GRANT_READ_URI_PERMISSION)
                val resInfoList = packageManager.queryIntentActivities(take, 0)
                for (ri in resInfoList) {
                    grantUriPermission(ri.activityInfo.packageName, uri, Intent.FLAG_GRANT_WRITE_URI_PERMISSION or Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
            } else {
                val resolve = packageManager.resolveActivity(take, 0)
                if (resolve == null) {
                    showUserToast("No hay aplicación de cámara de video disponible")
                    pendingCallback?.invoke(null)
                    pendingCallback = null
                    finish()
                    return
                }
            }

            try {
                startActivityForResult(take, REQ_CAPTURE_VIDEO)
                launched = true
            } catch (startEx: Exception) {
                showToast("startActivity failed: ${startEx.message}")
                pendingCallback?.invoke(null)
                pendingCallback = null
                finish()
            }
        } catch (e: Exception) {
            pendingCallback?.invoke(null)
            pendingCallback = null
            showUserToast("No se pudo abrir la cámara de video: ${e.message}")
            finish()
        }
    }

    private fun launchAudioRecorder() {
        // No temp file / FileProvider needed here: the recorder app owns storage
        // and hands back a content:// uri in the result, same as image ACTION_GET_CONTENT.
        val intent = Intent(MediaStore.Audio.Media.RECORD_SOUND_ACTION)
        val resolve = packageManager.resolveActivity(intent, 0)
        if (resolve == null) {
            // Muy común en emuladores: no hay grabadora de sonido instalada. A
            // diferencia de cámara/galería (donde casi siempre hay algo), acá
            // avisamos con un Toast real — antes esto fallaba en silencio total.
            showUserToast("No hay una app de grabación de audio instalada en este dispositivo. Elegí un audio existente en su lugar.")
            pendingCallback?.invoke(null)
            pendingCallback = null
            finish()
            return
        }
        try {
            startActivityForResult(intent, REQ_RECORD_AUDIO)
            launched = true
        } catch (e: Exception) {
            showUserToast("No se pudo abrir la grabadora de audio")
            pendingCallback?.invoke(null)
            pendingCallback = null
            finish()
        }
    }

    private fun launchAudioPicker() {
        val pick = Intent(Intent.ACTION_GET_CONTENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            type = "audio/*"
        }
        try {
            startActivityForResult(Intent.createChooser(pick, "Selecciona audio"), REQ_PICK_AUDIO)
            launched = true
        } catch (e: Exception) {
            showUserToast("No se pudo abrir el selector de audio")
            pendingCallback?.invoke(null)
            pendingCallback = null
            finish()
        }
    }

    private fun launchCamera() {
        try {
            // create temp file in cache
            tempImageFile = File.createTempFile("capture_", ".jpg", cacheDir)
            // Authority must match provider in manifest: use packageName
            val authority = "${applicationContext.packageName}.provider"
            showToast("Picker debug: authority=$authority cacheDir=${cacheDir.absolutePath}")
            var uri: Uri? = null
            try {
                uri = FileProvider.getUriForFile(this, authority, tempImageFile!!)
                showToast("Picker debug: file uri=$uri")
                tempImageUri = uri
            } catch (fpEx: Exception) {
                // FileProvider failed (authority mismatch or paths); fallback to intent without EXTRA_OUTPUT
                showToast("FileProvider failed: ${fpEx.message}. Intentará sin EXTRA_OUTPUT")
                uri = null
                tempImageUri = null
            }

            val take = Intent(MediaStore.ACTION_IMAGE_CAPTURE)
            if (uri != null) {
                take.putExtra(MediaStore.EXTRA_OUTPUT, uri)
                take.addFlags(Intent.FLAG_GRANT_WRITE_URI_PERMISSION or Intent.FLAG_GRANT_READ_URI_PERMISSION)

                // grant permissions to camera activity if any are found; do not treat an empty result as fatal
                val resInfoList = packageManager.queryIntentActivities(take, 0)
                showToast("Picker debug: camera handlers found=${resInfoList.size}")
                for (ri in resInfoList) {
                    val pkgName = ri.activityInfo.packageName
                    grantUriPermission(pkgName, uri, Intent.FLAG_GRANT_WRITE_URI_PERMISSION or Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
                // Note: on Android 11+ packageManager.queryIntentActivities may return empty due to package visibility rules.
                // We still proceed to startActivityForResult and let startActivity fail if there is no handler.
            } else {
                // no uri — rely on camera app returning small bitmap in extras
                val resolve = packageManager.resolveActivity(take, 0)
                showToast("Picker debug: resolveActivity=${resolve?.activityInfo?.packageName}")
                if (resolve == null) {
                    showUserToast("No hay aplicación de cámara disponible")
                    pendingCallback?.invoke(null)
                    pendingCallback = null
                    finish()
                    return
                }
                showToast("Lanzando cámara sin EXTRA_OUTPUT (esperando thumbnail)")
            }

            try {
                startActivityForResult(take, REQ_CAPTURE)
                launched = true
            } catch (startEx: Exception) {
                showToast("startActivity failed: ${startEx.message}")
                pendingCallback?.invoke(null)
                pendingCallback = null
                finish()
            }
        } catch (e: Exception) {
            pendingCallback?.invoke(null)
            pendingCallback = null
            showUserToast("No se pudo abrir la cámara: ${e.message} (authority=${applicationContext.packageName}.provider)")
            finish()
        }
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == REQ_PERMISSIONS) {
            if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                // permission granted
                showToast("Permiso cámara concedido")
                if (requestedMode == MODE_TAKE_VIDEO) launchVideoCamera() else if (requestedMode == MODE_TAKE) launchCamera() else launchPicker()
            } else {
                pendingCallback?.invoke(null)
                pendingCallback = null
                showToast("Permiso cámara denegado")
                finish()
            }
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (resultCode != Activity.RESULT_OK) {
            pendingCallback?.invoke(null)
            pendingCallback = null
            finish()
            return
        }

        when (requestCode) {
            REQ_PICK -> {
                copyPickedContentAndFinish(data?.data, fallbackExtension = "jpg", prefix = "picked")
            }
            REQ_PICK_VIDEO -> {
                copyPickedContentAndFinish(data?.data, fallbackExtension = "mp4", prefix = "picked_video")
            }
            REQ_RECORD_AUDIO -> {
                copyPickedContentAndFinish(data?.data, fallbackExtension = "m4a", prefix = "audio")
            }
            REQ_PICK_AUDIO -> {
                copyPickedContentAndFinish(data?.data, fallbackExtension = "m4a", prefix = "picked_audio")
            }
            REQ_CAPTURE -> {
                // If we created a temp file and used FileProvider, return its uri
                if (tempImageUri != null && tempImageFile != null && tempImageFile!!.exists()) {
                    pendingCallback?.invoke(tempImageUri.toString())
                } else {
                    // fallback to small bitmap
                    val extras = data?.extras
                    val bmp = extras?.get("data") as? Bitmap
                    if (bmp != null) {
                        try {
                            val file = File(cacheDir, "capture_${System.currentTimeMillis()}.jpg")
                            file.outputStream().use { out -> bmp.compress(Bitmap.CompressFormat.JPEG, 90, out) }
                            pendingCallback?.invoke(file.toURI().toString())
                        } catch (e: Exception) {
                            pendingCallback?.invoke(null)
                        }
                    } else {
                        copyPickedContentAndFinish(data?.data, fallbackExtension = "jpg", prefix = "picked")
                        return
                    }
                }
                pendingCallback = null
                finish()
            }
            REQ_CAPTURE_VIDEO -> {
                // If we created a temp file and used FileProvider, return its uri; camera apps
                // otherwise hand back their own content uri in data (rare for video, but handle it).
                if (tempImageUri != null && tempImageFile != null && tempImageFile!!.exists() && tempImageFile!!.length() > 0) {
                    pendingCallback?.invoke(tempImageUri.toString())
                    pendingCallback = null
                    finish()
                } else {
                    copyPickedContentAndFinish(data?.data, fallbackExtension = "mp4", prefix = "capture_video")
                }
            }
            else -> {
                pendingCallback?.invoke(null)
                pendingCallback = null
                finish()
            }
        }
    }

    /**
     * Copies a content:// (or file://) uri into our own cache — same reason as the
     * original image path: picker/recorder uris can carry permissions that don't
     * outlive this activity. Uses OpenableColumns.DISPLAY_NAME to preserve the real
     * extension when available (matters for video/audio: MimeTypeGuesser reads it),
     * falling back to `fallbackExtension` otherwise.
     */
    private fun copyPickedContentAndFinish(uri: Uri?, fallbackExtension: String, prefix: String) {
        if (uri == null) {
            pendingCallback?.invoke(null)
            pendingCallback = null
            finish()
            return
        }
        try {
            val input = contentResolver.openInputStream(uri)
            if (input != null) {
                val extension = queryDisplayName(uri)
                    ?.substringAfterLast('.', "")
                    ?.takeIf { it.isNotBlank() }
                    ?: fallbackExtension
                val file = File(cacheDir, "${prefix}_${System.currentTimeMillis()}.$extension")
                file.outputStream().use { out -> input.copyTo(out) }
                input.close()
                pendingCallback?.invoke(file.toURI().toString())
            } else {
                pendingCallback?.invoke(uri.toString())
            }
        } catch (e: Exception) {
            // If we can't copy, return original uri (may fail later)
            pendingCallback?.invoke(uri.toString())
        }
        pendingCallback = null
        finish()
    }

    private fun queryDisplayName(uri: Uri): String? {
        return try {
            contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
                val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (idx >= 0 && cursor.moveToFirst()) cursor.getString(idx) else null
            }
        } catch (e: Exception) {
            null
        }
    }

    private fun showToast(msg: String) {
        try {
//            Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
        } catch (_: Exception) { }
    }

    /**
     * A diferencia de [showToast] (ruido de debug, siempre apagado), esto SIEMPRE
     * se muestra — para los casos donde no hay ninguna app que atienda el intent
     * (típicamente grabadora de sonido en emuladores) y el usuario, si no, ve el
     * botón "no hacer nada" sin ninguna explicación.
     */
    private fun showUserToast(msg: String) {
        try {
            Toast.makeText(this, msg, Toast.LENGTH_LONG).show()
        } catch (_: Exception) { }
    }
}
