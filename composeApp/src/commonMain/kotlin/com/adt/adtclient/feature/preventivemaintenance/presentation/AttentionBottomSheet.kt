package com.adt.adtclient.feature.preventivemaintenance.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.adt.adtclient.core.platform.MaintLog
import com.adt.adtclient.core.ui.theme.Brand700
import com.adt.adtclient.core.ui.theme.Brand800
import com.adt.adtclient.core.ui.theme.ErrorDark
import com.adt.adtclient.core.ui.theme.NeutralGray500
import com.adt.adtclient.core.ui.theme.NeutralWhite
import com.adt.adtclient.domain.model.MaintenanceOrigin
import com.adt.adtclient.domain.model.PendingMaintenanceItem

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AttentionBottomSheet(
    item: PendingMaintenanceItem,
    origenes: List<MaintenanceOrigin>,
    isSubmitting: Boolean,
    errorMessage: String?,
    onDismiss: () -> Unit,
    onConfirm: (origenId: Int, observaciones: String?, kmAtencion: Double?) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var selectedOrigenId by remember { mutableStateOf<Int?>(null) }
    var observaciones by remember { mutableStateOf("") }
    var kmAtencion by remember { mutableStateOf("") }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        containerColor = NeutralWhite,
        scrimColor = Color.Black.copy(alpha = 0.60f)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 8.dp)
        ) {
            Text(
                text = "Confirmar mantenimiento",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = Brand800
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = item.reglaNombre,
                style = MaterialTheme.typography.bodyMedium,
                color = NeutralGray500
            )

            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "¿Dónde lo realizaste?",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = Brand800
            )

            if (origenes.isEmpty()) {
                Box(modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = Brand700, modifier = Modifier.height(24.dp))
                }
            } else {
                origenes.forEach { origen ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { selectedOrigenId = origen.id },
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = selectedOrigenId == origen.id,
                            onClick = { selectedOrigenId = origen.id },
                            colors = androidx.compose.material3.RadioButtonDefaults.colors(selectedColor = Brand700)
                        )
                        Text(text = origen.nombre, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = observaciones,
                onValueChange = { observaciones = it },
                label = { Text("Observaciones (opcional)") },
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Brand700)
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = kmAtencion,
                onValueChange = { value -> if (value.all { it.isDigit() || it == '.' }) kmAtencion = value },
                label = { Text("Kilometraje actual (opcional)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Brand700)
            )

            if (errorMessage != null) {
                Spacer(modifier = Modifier.height(12.dp))
                Text(text = errorMessage, style = MaterialTheme.typography.bodySmall, color = ErrorDark)
            }

            Spacer(modifier = Modifier.height(20.dp))

            Button(
                onClick = {
                    val origenId = selectedOrigenId ?: return@Button
                    MaintLog.d(
                        "AttentionBottomSheet",
                        "Confirmar tapped: reglaId=${item.reglaId} origenId=$origenId kmAtencion=$kmAtencion"
                    )
                    onConfirm(
                        origenId,
                        observaciones.trim().ifBlank { null },
                        kmAtencion.toDoubleOrNull()
                    )
                },
                enabled = selectedOrigenId != null && !isSubmitting,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Brand700)
            ) {
                if (isSubmitting) {
                    CircularProgressIndicator(
                        color = NeutralWhite,
                        strokeWidth = 2.dp,
                        modifier = Modifier.height(20.dp).width(20.dp)
                    )
                } else {
                    Text(text = "Confirmar", modifier = Modifier.padding(vertical = 4.dp), fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
