package com.adt.adtclient.core.platform

import android.app.Activity
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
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
        const val REQ_PICK = 1001
        const val REQ_CAPTURE = 1002
        const val REQ_PERMISSIONS = 2001
    }

    private var tempImageFile: File? = null
    private var tempImageUri: Uri? = null
    private var requestedMode: String = MODE_PICK
    private var launched: Boolean = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requestedMode = intent?.getStringExtra(EXTRA_MODE) ?: MODE_PICK
        try {
            if (requestedMode == MODE_TAKE) {
                // Check CAMERA permission
                if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {
                    ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.CAMERA), REQ_PERMISSIONS)
                    return
                }
                showToast("Permiso cámara concedido — abriendo cámara...")
                launchCamera()
            } else {
                launchPicker()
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
        if (!launched && requestedMode == MODE_TAKE && ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
            showToast("onResume: permiso detectado, abriendo cámara...")
            launchCamera()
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
            showToast("No se pudo abrir selector de imágenes")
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
                    showToast("No hay aplicación de cámara disponible")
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
            showToast("No se pudo abrir la cámara: ${e.message} (authority=${applicationContext.packageName}.provider)")
            finish()
        }
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == REQ_PERMISSIONS) {
            if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                // permission granted
                showToast("Permiso cámara concedido")
                if (requestedMode == MODE_TAKE) launchCamera() else launchPicker()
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
                val uri = data?.data
                if (uri != null) {
                    try {
                        // Copy the picked content into our cache to avoid permission issues with picker URIs
                        val input = contentResolver.openInputStream(uri)
                        if (input != null) {
                            val file = File(cacheDir, "picked_${System.currentTimeMillis()}.jpg")
                            file.outputStream().use { out -> input.copyTo(out) }
                            // Return a file:// URI that the app can access later
                            pendingCallback?.invoke(file.toURI().toString())
                        } else {
                            // fallback to returning original uri string
                            pendingCallback?.invoke(uri.toString())
                        }
                    } catch (e: Exception) {
                        // If we can't copy, return original uri (may fail later)
                        pendingCallback?.invoke(uri.toString())
                    }
                } else {
                    pendingCallback?.invoke(null)
                }
                pendingCallback = null
                finish()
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
                        val uri = data?.data
                        if (uri != null) {
                            try {
                                val input = contentResolver.openInputStream(uri)
                                if (input != null) {
                                    val file = File(cacheDir, "picked_${System.currentTimeMillis()}.jpg")
                                    file.outputStream().use { out -> input.copyTo(out) }
                                    pendingCallback?.invoke(file.toURI().toString())
                                } else {
                                    pendingCallback?.invoke(uri.toString())
                                }
                            } catch (e: Exception) {
                                // Could not copy, return original uri (may fail later)
                                pendingCallback?.invoke(uri.toString())
                            }
                        } else {
                            pendingCallback?.invoke(null)
                        }
                    }
                }
                pendingCallback = null
                finish()
            }
            else -> {
                pendingCallback?.invoke(null)
                pendingCallback = null
                finish()
            }
        }
    }

    private fun showToast(msg: String) {
        try {
//            Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
        } catch (_: Exception) { }
    }
}
