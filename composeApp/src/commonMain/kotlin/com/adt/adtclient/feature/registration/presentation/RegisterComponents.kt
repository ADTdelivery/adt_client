package com.adt.adtclient.feature.registration.presentation

import adtclient.composeapp.generated.resources.Res
import adtclient.composeapp.generated.resources.left_arrow
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import com.adt.adtclient.core.ui.theme.Brand50
import com.adt.adtclient.core.ui.theme.Brand600
import com.adt.adtclient.core.ui.theme.Brand900
import com.adt.adtclient.core.ui.theme.ErrorDark
import com.adt.adtclient.core.ui.theme.NeutralGray200
import com.adt.adtclient.core.ui.theme.NeutralGray300
import com.adt.adtclient.core.ui.theme.NeutralGray500
import com.adt.adtclient.core.ui.theme.NeutralGray900
import org.jetbrains.compose.resources.painterResource

/**
 * Header del wizard: flecha de volver + título del paso + barra de progreso
 * segmentada ("Paso N de 3"). Mismo círculo gris + flecha que `BackHeader`
 * (feature/vehiclehome) pero con la barra de pasos debajo, así que se
 * reimplementa acá en vez de reusar aquel componente directamente.
 */
@Composable
fun RegisterStepHeader(
    stepIndex: Int,
    totalSteps: Int,
    title: String,
    subtitle: String,
    onBack: () -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth().statusBarsPadding().padding(horizontal = 16.dp, vertical = 12.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(NeutralGray200)
                    .clickable(onClick = onBack),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(Res.drawable.left_arrow),
                    contentDescription = "Volver",
                    modifier = Modifier.size(20.dp),
                    colorFilter = ColorFilter.tint(NeutralGray900)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = "PASO $stepIndex DE $totalSteps",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = NeutralGray500,
                letterSpacing = 0.08.em
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
            repeat(totalSteps) { i ->
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(if (i < stepIndex) Brand600 else NeutralGray200)
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = title,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.ExtraBold,
            color = Brand900
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = NeutralGray500
        )
    }
}

/** Colores compartidos por todos los campos del formulario — mismo look que el input de placa del login. */
@Composable
fun registerFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = Brand600,
    unfocusedBorderColor = Color.Transparent,
    focusedContainerColor = Brand50,
    unfocusedContainerColor = Brand50,
    cursorColor = Brand600,
    errorContainerColor = Brand50
)

@Composable
fun FormLabel(text: String) {
    Text(
        text = text.uppercase(),
        style = MaterialTheme.typography.labelSmall,
        fontWeight = FontWeight.Bold,
        color = Color.Gray,
        letterSpacing = 0.05.em
    )
}

@Composable
fun RegisterTextField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    errorText: String? = null,
    capitalization: KeyboardCapitalization = KeyboardCapitalization.Words,
    keyboardType: KeyboardType = KeyboardType.Text,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        FormLabel(label)
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text(placeholder, color = Color.Gray.copy(alpha = 0.5f)) },
            singleLine = true,
            isError = errorText != null,
            keyboardOptions = KeyboardOptions(capitalization = capitalization, keyboardType = keyboardType),
            shape = RoundedCornerShape(16.dp),
            colors = registerFieldColors()
        )
        if (errorText != null) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(errorText, color = ErrorDark, style = MaterialTheme.typography.bodySmall)
        }
    }
}

/**
 * Campo de contraseña — mismo look que `RegisterTextField` pero con
 * `PasswordVisualTransformation` y un toggle mostrar/ocultar. No hay
 * librería de iconos en este proyecto (ver `RegisterClientScreen`'s doc
 * comment / [[register_client_flow]] en memoria), así que el toggle es un
 * texto clickable ("Mostrar"/"Ocultar") en vez de un ícono de ojo.
 */
@Composable
fun RegisterPasswordField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    errorText: String? = null,
    modifier: Modifier = Modifier
) {
    var visible by remember { mutableStateOf(false) }
    Column(modifier = modifier) {
        FormLabel(label)
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text(placeholder, color = Color.Gray.copy(alpha = 0.5f)) },
            singleLine = true,
            isError = errorText != null,
            visualTransformation = if (visible) VisualTransformation.None else PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            trailingIcon = {
                Text(
                    text = if (visible) "Ocultar" else "Mostrar",
                    color = Brand600,
                    fontWeight = FontWeight.SemiBold,
                    style = MaterialTheme.typography.labelSmall,
                    modifier = Modifier.clickable { visible = !visible }.padding(horizontal = 12.dp)
                )
            },
            shape = RoundedCornerShape(16.dp),
            colors = registerFieldColors()
        )
        if (errorText != null) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(errorText, color = ErrorDark, style = MaterialTheme.typography.bodySmall)
        }
    }
}

/**
 * Campo "falso" (no editable, solo clickable) usado para fecha de
 * nacimiento y los selectores de provincia/distrito — abre un picker propio
 * en vez de teclado.
 */
@Composable
fun RegisterSelectorField(
    label: String,
    value: String?,
    placeholder: String,
    errorText: String? = null,
    enabled: Boolean = true,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        FormLabel(label)
        Spacer(modifier = Modifier.height(8.dp))
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .height(60.dp)
                .clickable(enabled = enabled, onClick = onClick),
            shape = RoundedCornerShape(16.dp),
            color = if (enabled) Brand50 else NeutralGray200,
            border = if (errorText != null) BorderStrokeError() else null
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = value ?: placeholder,
                    color = if (value != null) NeutralGray900 else Color.Gray.copy(alpha = 0.6f),
                    fontWeight = if (value != null) FontWeight.SemiBold else FontWeight.Normal
                )
                Text(text = "▾", color = NeutralGray500, fontWeight = FontWeight.Bold)
            }
        }
        if (errorText != null) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(errorText, color = ErrorDark, style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
private fun BorderStrokeError() = androidx.compose.foundation.BorderStroke(1.5.dp, ErrorDark)

/**
 * Bottom sheet de selección con búsqueda — usado para provincia y distrito
 * (196 / hasta ~30 opciones respectivamente). Una `ExposedDropdownMenuBox`
 * plana no es usable con listas de ese tamaño, de ahí el buscador.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchableSelectSheet(
    title: String,
    options: List<String>,
    selected: String?,
    onSelect: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var query by remember { mutableStateOf("") }
    val filtered = remember(query, options) {
        if (query.isBlank()) options else options.filter { it.contains(query, ignoreCase = true) }
    }

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
        Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.ExtraBold,
                color = Brand900
            )
            Spacer(modifier = Modifier.height(12.dp))
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Buscar...") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = registerFieldColors()
            )
            Spacer(modifier = Modifier.height(8.dp))

            if (filtered.isEmpty()) {
                Text(
                    text = "Sin resultados",
                    color = NeutralGray500,
                    modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp),
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(24.dp))
            } else {
                LazyColumn(modifier = Modifier.fillMaxWidth().height(380.dp)) {
                    items(filtered) { option ->
                        val isSelected = option == selected
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onSelect(option)
                                    onDismiss()
                                }
                                .padding(vertical = 14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = option,
                                color = if (isSelected) Brand600 else NeutralGray900,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                            )
                            if (isSelected) {
                                Text("✓", color = Brand600, fontWeight = FontWeight.Bold)
                            }
                        }
                        HorizontalDivider(color = NeutralGray300.copy(alpha = 0.5f))
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}
