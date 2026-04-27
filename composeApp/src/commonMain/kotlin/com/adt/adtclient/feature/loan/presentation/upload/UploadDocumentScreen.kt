package com.adt.adtclient.feature.loan.presentation.upload

import adtclient.composeapp.generated.resources.Res
import adtclient.composeapp.generated.resources.camera
import adtclient.composeapp.generated.resources.gallery
import adtclient.composeapp.generated.resources.left_arrow
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.painterResource
import com.adt.adtclient.core.ui.theme.PurpleDark900
import com.adt.adtclient.core.ui.theme.NeutralWhite
import com.adt.adtclient.domain.model.Installment
import com.adt.adtclient.core.platform.PlatformActions
import com.adt.adtclient.core.ui.theme.PurpleDark
import com.adt.adtclient.domain.model.InstallmentStatus
import com.adt.adtclient.domain.model.LateFeeStatus
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.foundation.text.KeyboardActions
import com.adt.adtclient.core.ui.theme.Brand400
import com.adt.adtclient.core.ui.theme.Brand50
import com.adt.adtclient.core.ui.theme.NeutralGray100
import com.adt.adtclient.core.ui.theme.NeutralGray300

/**
 * UploadDocumentScreen: full-screen overlay to upload a single photo for an installment.
 * - onBack(): close the screen
 * - onUpload(photoUri, comment): called when user taps upload
 * Note: actual image picking/camera integration should be implemented in platform layer; here
 * we provide placeholders and call platformActions.showToast to simulate.
 */
@Composable
fun UploadDocumentScreen(
    installment: Installment,
    onBack: () -> Unit,
    platformActions: PlatformActions,
    onUpload: (photoPath: String, comment: String) -> Unit,
    // Hoisted optional state: if caller passes onPhotoSelected != null we use selectedPhoto as controlled state
    selectedPhoto: String? = null,
    onPhotoSelected: ((String?) -> Unit)? = null
) {
    val scope = rememberCoroutineScope()
    val photoState = remember { mutableStateOf<String?>(null) }
    // Use photoState as primary, fallback to hoisted selectedPhoto. This ensures the internal state is read.
    val photo: String? = photoState.value ?: selectedPhoto
    val setPhoto: (String?) -> Unit = { v ->
        photoState.value = v
        onPhotoSelected?.invoke(v)
    }
    var comment by remember { mutableStateOf("") }
    val focusManager = LocalFocusManager.current

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(NeutralWhite)
    ) {
        // Back icon top-left
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Image(
                painter = painterResource(Res.drawable.left_arrow),
                contentDescription = "Back",
                modifier = Modifier
                    .size(18.dp)
                    .clickable { onBack() }
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = "Subir documento - ${installment.name}",
                style = MaterialTheme.typography.titleLarge,
                fontSize = 16.sp
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp, vertical = 80.dp),
            verticalArrangement = Arrangement.Top,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Image picker area
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFFF5F5F5))
                    .clickable {
                        // Also offer picker via platform action
                        platformActions.pickImage { path ->
                            if (path != null) {
                                setPhoto(path)
                            }
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                if (photo == null) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(text = "Toque para seleccionar foto", color = Color.Gray)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(text = "(Galería / Cámara)", color = Color.Gray)
                    }
                } else {
                    // show the selected image using Coil AsyncImage (works with content:// and file:// URIs)
                    AsyncImage(
                        model = photo,
                        contentDescription = "Selected",
                        modifier = Modifier.fillMaxWidth().height(220.dp),
                        contentScale = ContentScale.Crop
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Explicit buttons for Gallery and Camera
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
//                Button(
//                    onClick = {
//
//                    },
//                    modifier = Modifier.weight(1f),
//                    colors = ButtonDefaults.buttonColors(containerColor = Color.LightGray)
//                ) {
//                    Text(text = "Galería")
//                }

                OutlinedButton(
                    onClick = {
                        platformActions.pickImage { path ->
                            if (path != null) {
                                setPhoto(path)
                                platformActions.showToast("Imagen cargada desde galería")
                            }
                        }
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Image(
                        painter = painterResource(Res.drawable.gallery),
                        contentDescription = "Galería",
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(
                        modifier = Modifier.width(8.dp)
                    )
                    Text(
                        text = "Galería",
                        style = MaterialTheme.typography.labelLarge,
                        color = PurpleDark
                    )
                }

//                Button(
//                    onClick = {
//                        platformActions.takePhoto { path ->
//                            if (path != null) {
//                                setPhoto(path)
//                                platformActions.showToast("Foto tomada")
//                            }
//                        }
//                    },
//                    modifier = Modifier.weight(1f),
//                    colors = ButtonDefaults.buttonColors(containerColor = Color.LightGray)
//                ) {
//                    Text(text = "Cámara")
//                }

                OutlinedButton(
                    onClick = {
                        platformActions.takePhoto { path ->
                            if (path != null) {
                                setPhoto(path)
                                platformActions.showToast("Foto tomada")
                            }
                        }
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {

                    Image(
                        painter = painterResource(Res.drawable.camera),
                        contentDescription = "Galería",
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(
                        modifier = Modifier.width(8.dp)
                    )
                    Text(
                        text = "Abrir cámara",
                        style = MaterialTheme.typography.labelLarge,
                        color = PurpleDark
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

//            if (selectedPhoto != null) {
//                Text(text = "Seleccionado: ${selectedPhoto}")
//                Spacer(modifier = Modifier.height(8.dp))
//            }

            // Comment input as OutlinedTextField (multi-line)
            var commentFocused by remember { mutableStateOf(false) }

            OutlinedTextField(
                value = comment,
                onValueChange = { comment = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp)
                    .onFocusChanged { commentFocused = it.isFocused },
                placeholder = { Text(text = "Agregar comentario (opcional)") },
                singleLine = false,
                maxLines = 4,
                shape = RoundedCornerShape(12.dp),
                keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(
                    onDone = {
                        // Trigger upload if photo is selected, otherwise just clear focus
                        if (photo != null) {
                            scope.launch {
                                onUpload(photo, comment)
                            }
                        } else {
                            // Clear focus
                            focusManager.clearFocus()
                        }
                    }
                ),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = if (commentFocused) Brand400 else NeutralGray300,
                    unfocusedBorderColor = NeutralGray300,
                    focusedContainerColor = if (commentFocused) Brand50 else NeutralGray100,
                    unfocusedContainerColor = NeutralGray100
                )
            )

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = {
                    if (photo == null) {
                        platformActions.showToast("Necesitas seleccionar una foto antes de subir")
                        return@Button
                    }
                    // Simulate upload
                    scope.launch {
                        onUpload(photo, comment)
                    }
                },
                enabled = photo != null,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (photo != null) PurpleDark900 else PurpleDark900.copy(alpha = 0.4f)
                )
            ) {
                Text(text = "Subir documento", color = Color.White)
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun PreviewUploadDocumentScreen() {
    // Hoisted state for preview (simulate a selected photo so preview shows enabled button)
    val sampleSelected = "file://preview/sample.jpg"
    val sampleInstallment = Installment(
        number = 1,
        name = "Cuota 1",
        dueDate = "2025-10-15",
        amount = 364.0,
        status = InstallmentStatus.PAID,
        paidAt = "2026-03-20",
        lateFee = 0.0,
        lateFeeStatus = LateFeeStatus.NONE
    )

    // Mock PlatformActions for preview (no-op)
    val mockPlatform = object : PlatformActions {
        override fun copyToClipboard(text: String, label: String) {}
        override fun openDialer(phone: String) {}
        override fun openWhatsApp(phone: String, onNotInstalled: () -> Unit) {}
        override fun pickImage(onResult: (String?) -> Unit) {
            onResult(null)
        }

        override fun takePhoto(onResult: (String?) -> Unit) {
            onResult(null)
        }

        override fun downloadFile(url: String, fileName: String?) {}
        override fun showToast(message: String) {}
    }

    MaterialTheme {
        UploadDocumentScreen(
            installment = sampleInstallment,
            onBack = {},
            platformActions = mockPlatform,
            onUpload = { _, _ -> /* no-op in preview */ },
            selectedPhoto = sampleSelected,
            onPhotoSelected = { /* preview no-op */ }
        )
    }
}
