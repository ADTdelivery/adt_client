package com.adt.adtclient.sell.presentation.selectclient

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.adt.adtclient.sell.domain.model.PartnerSearchResult

// Design System Tokens
private val AdtPrimary = Color(0xFF1A237E)
private val AdtBackground = Color(0xFFF8F9FE)
private val AdtTextPrimary = Color(0xFF1C1B1F)
private val AdtTextSecondary = Color(0xFF49454F)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SelectClientScreen(
    viewModel: SelectClientViewModel,
    onClose: () -> Unit = {},
    onClientSelected: (PartnerSearchResult) -> Unit = {},
    onNewClientClick: () -> Unit = {},
    onClientNeedsUpdate: (PartnerSearchResult) -> Unit = {}
) {
    val state by viewModel.uiState.collectAsState()

    // Navegación lógica
    LaunchedEffect(state.selectedPartner) {
        state.selectedPartner?.let { onClientSelected(it) }
    }

    LaunchedEffect(state.partnerNeedsUpdate) {
        state.partnerNeedsUpdate?.let { onClientNeedsUpdate(it) }
    }

    SelectClientScreenContent(
        uiState = state,
        onClose = onClose,
        onQueryChange = { viewModel.onSearchQueryChanged(it) },
        onClientClick = { viewModel.onClientSelected(it) },
        onNewClientClick = onNewClientClick
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SelectClientScreenContent(
    uiState: SelectClientUiState,
    onClose: () -> Unit = {},
    onQueryChange: (String) -> Unit = {},
    onClientClick: (PartnerSearchResult) -> Unit = {},
    onNewClientClick: () -> Unit = {}
) {
    Scaffold(
        topBar = {
            TopAppBar(
                modifier = Modifier
                    .fillMaxWidth(),
                title = {
                    Text(
                        "Seleccionar Cliente",
                        fontWeight = FontWeight.Bold,
                        color = AdtPrimary,
                        fontSize = 18.sp,
                        modifier = Modifier.padding(start = 8.dp)
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = onClose,
                        colors = IconButtonDefaults.iconButtonColors(
                            containerColor = Color.Transparent,
                            contentColor = AdtPrimary
                        )
                    ) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Cerrar"
                        )
                    }
                },
//                actions = {
//                    IconButton(onClick = { /* Help */ }) {
//                        Icon(Icons.AutoMirrored.Filled.HelpOutline, contentDescription = "Ayuda", tint = AdtPrimary)
//                    }
//                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        },
        containerColor = AdtBackground
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentPadding = PaddingValues(bottom = 24.dp)
        ) {
            // Screen Title
//            item {
//                Text(
//                    text = "Seleccionar Cliente",
//                    fontSize = 22.sp,
//                    fontWeight = FontWeight.Bold,
//                    color = AdtTextPrimary,
//                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp)
//                )
//            }

            // Search Bar
            item {
                OutlinedTextField(
                    value = uiState.searchQuery,
                    onValueChange = onQueryChange,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 8.dp),
                    placeholder = {
                        Text(
                            "Buscar por DNI o Nombre Completo...",
                            color = Color.Gray,
                            fontSize = 14.sp
                        )
                    },
                    leadingIcon = {
                        Icon(
                            Icons.Default.Search,
                            contentDescription = null,
                            tint = Color.Gray
                        )
                    },
//                    trailingIcon = { Icon(Icons.Default.FilterList, contentDescription = null, tint = Color.Gray) },
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        unfocusedContainerColor = Color(0xFFF3F4F6),
                        focusedContainerColor = Color.White,
                        unfocusedBorderColor = Color.Transparent,
                        focusedBorderColor = AdtPrimary
                    ),
                    singleLine = true
                )
            }

            // Client List
            items(uiState.searchResults) { partner ->
                ClientCard(
                    partner = partner,
                    onClick = { onClientClick(partner) }
                )
                Spacer(modifier = Modifier.height(12.dp))
            }

            // Empty/Loading States
            if (uiState.isSearching) {
                item {
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = AdtPrimary)
                    }
                }
            }

            // Register New Client CTA
            item {
                Spacer(modifier = Modifier.height(12.dp))
                NewClientCTACard(onClick = onNewClientClick)
            }
        }
    }
}

@Composable
fun ClientCard(partner: PartnerSearchResult, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Client Image / Placeholder
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFFE5E7EB)),
                contentAlignment = Alignment.Center
            ) {
                if (partner.name.isNotEmpty()) {
                    Text(
                        text = partner.name.take(2).uppercase(),
                        fontWeight = FontWeight.Bold,
                        color = AdtPrimary,
                        fontSize = 20.sp
                    )
                } else {
                    Icon(Icons.Default.Person, contentDescription = null, tint = Color.Gray)
                }
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = partner.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = AdtTextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "DNI: ${partner.documentNumber}",
                    style = MaterialTheme.typography.bodySmall,
                    color = AdtTextSecondary
                )

                Spacer(modifier = Modifier.height(8.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    // Badge dinámico
                    ClientStatusBadge(partner)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Sede: Miraflores",
                        fontSize = 11.sp,
                        color = AdtTextSecondary
                    )
                }
            }

            Icon(Icons.Default.ChevronRight, contentDescription = null, tint = Color.LightGray)
        }
    }
}

@Composable
fun ClientStatusBadge(partner: PartnerSearchResult) {
    // Mapeo simple de estados según datos del modelo
    val (text, bgColor, textColor) = when {
        partner.documentNumber.startsWith("0") -> Triple(
            "HISTORIAL A+",
            Color(0xFFE8F5E9),
            Color(0xFF2E7D32)
        )

        partner.mobile.isNullOrEmpty() -> Triple(
            "OBSERVACIÓN",
            Color(0xFFFFF3E0),
            Color(0xFFE65100)
        )

        else -> Triple("NUEVO", Color(0xFFE3F2FD), Color(0xFF1565C0))
    }

    Surface(
        color = bgColor,
        shape = RoundedCornerShape(8.dp)
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            fontSize = 9.sp,
            fontWeight = FontWeight.Bold,
            color = textColor
        )
    }
}

@Composable
fun NewClientCTACard(onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = AdtPrimary)
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color.White.copy(alpha = 0.1f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.PersonAdd, contentDescription = null, tint = Color.White)
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "¿No encuentras al cliente?",
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            )
            Text(
                text = "Inicia el registro de un nuevo solicitante ahora.",
                color = Color.White.copy(alpha = 0.7f),
                fontSize = 13.sp,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(20.dp))

            Button(
                onClick = onClick,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = Color.White),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(
                    text = "Registrar Nuevo Cliente",
                    color = AdtPrimary,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun SelectClientScreenPreview() {
    val mockResults = listOf(
        PartnerSearchResult(
            id = 1,
            name = "Carlos Alberto Mendoza",
            documentNumber = "09452834",
            nationality = "Peruano",
            nationalityLabel = "Peruano",
            occupation = "Mototaxista",
            occupationLabel = "Mototaxista",
            phone = null,
            mobile = "987654321",
            email = "carlos@mail.com",
            street = null,
            city = null,
            maritalStatus = null,
            childrenCount = null,
            countryId = null,
            countryName = null,
            stateId = null,
            stateName = null
        ),
        PartnerSearchResult(
            id = 2,
            name = "Maria Fernanda Quispe",
            documentNumber = "45782190",
            nationality = "Peruana",
            nationalityLabel = "Peruana",
            occupation = "Independiente",
            occupationLabel = "Independiente",
            phone = null,
            mobile = null,
            email = "maria@mail.com",
            street = null,
            city = null,
            maritalStatus = null,
            childrenCount = null,
            countryId = null,
            countryName = null,
            stateId = null,
            stateName = null
        )
    )

    val mockState = SelectClientUiState(
        searchResults = mockResults,
        isSearching = false
    )

    MaterialTheme {
        SelectClientScreenContent(uiState = mockState)
    }
}
