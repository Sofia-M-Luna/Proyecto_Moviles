package com.example.dsy1105_006d_lc7.ui.screens.location

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.dsy1105_006d_lc7.domain.model.EstadoUbicacionDominio
import com.example.dsy1105_006d_lc7.domain.model.ModeloUbicacion
import com.example.dsy1105_006d_lc7.ui.components.InsigniaEstadoStock
import com.example.dsy1105_006d_lc7.ui.theme.StockOptimal
import com.example.dsy1105_006d_lc7.ui.theme.StockWarning

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaUbicaciones(
    onNavigateBack: () -> Unit,
    onProductClick: (Long) -> Unit,
    viewModel: UbicacionesViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    var showAddDialog by remember { mutableStateOf(false) }
    var editingLocation by remember { mutableStateOf<ModeloUbicacion?>(null) }
    var deletingItem by remember { mutableStateOf<UbicacionConProductos?>(null) }

    LaunchedEffect(state.errorMessage, state.successMessage) {
        val msg = state.errorMessage ?: state.successMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearMessages()
        }
    }

    val filteredLocations = remember(state.locations, state.selectedZone) {
        if (state.selectedZone == "Todas") state.locations
        else state.locations.filter { it.location.zone == state.selectedZone }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text("Ubicaciones de Bodega", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddDialog = true },
                containerColor = MaterialTheme.colorScheme.primary
            ) {
                Icon(Icons.Default.Add, contentDescription = "Agregar Ubicación")
            }
        }
    ) { innerPadding ->
        if (state.isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 88.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // ── Filtro por Zona ──
                item {
                    Column {
                        Text(
                            text = "Zonas del Taller",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            items(state.zones) { zone ->
                                FilterChip(
                                    selected = zone == state.selectedZone,
                                    onClick = { viewModel.onZoneSelected(zone) },
                                    label = { Text(zone) }
                                )
                            }
                        }
                    }
                }

                // ── Listado de Ubicaciones ──
                items(filteredLocations) { itemLoc ->
                    val loc = itemLoc.location
                    val products = itemLoc.products

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            // Cabecera con código y estado
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        Icons.Default.Place,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = loc.code,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                }

                                // Status Badge
                                val statusColor: Color = when (loc.status) {
                                    EstadoUbicacionDominio.AVAILABLE -> StockOptimal
                                    EstadoUbicacionDominio.OCCUPIED -> MaterialTheme.colorScheme.primary
                                    EstadoUbicacionDominio.REORGANIZING -> StockWarning
                                    EstadoUbicacionDominio.OUT_OF_SERVICE -> MaterialTheme.colorScheme.error
                                }
                                val statusText: String = when (loc.status) {
                                    EstadoUbicacionDominio.AVAILABLE -> "DISPONIBLE"
                                    EstadoUbicacionDominio.OCCUPIED -> "OCUPADA"
                                    EstadoUbicacionDominio.REORGANIZING -> "REORGANIZANDO"
                                    EstadoUbicacionDominio.OUT_OF_SERVICE -> "FUERA DE SERV."
                                }

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Surface(
                                        color = statusColor.copy(alpha = 0.15f),
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Text(
                                            text = statusText,
                                            color = statusColor,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                    IconButton(
                                        onClick = { editingLocation = loc },
                                        modifier = Modifier.size(32.dp)
                                    ) {
                                        Icon(
                                            Icons.Default.Edit,
                                            contentDescription = "Modificar ubicación",
                                            modifier = Modifier.size(18.dp),
                                            tint = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                    IconButton(
                                        onClick = { deletingItem = itemLoc },
                                        modifier = Modifier.size(32.dp)
                                    ) {
                                        Icon(
                                            Icons.Default.Delete,
                                            contentDescription = "Eliminar ubicación",
                                            modifier = Modifier.size(18.dp),
                                            tint = MaterialTheme.colorScheme.error
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            // Coordenadas en bodega
                            Text(
                                text = "${loc.zone} • ${loc.shelf} • ${loc.rack} • Posición: ${loc.position}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))

                            // Productos almacenados en esta posición
                            if (products.isEmpty()) {
                                Text(
                                    text = "Espacio libre. Sin repuestos asignados.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            } else {
                                Text(
                                    text = "Repuestos en esta ubicación (${products.size}):",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                products.forEach { prod ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(8.dp))
                                            .clickable { onProductClick(prod.id) }
                                            .padding(vertical = 4.dp, horizontal = 4.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = prod.name,
                                                style = MaterialTheme.typography.bodyMedium,
                                                fontWeight = FontWeight.Medium
                                            )
                                            Text(
                                                text = "${prod.code} • ${prod.brand}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }

                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Text(
                                                text = "${prod.currentStock} ${prod.unitMeasure}",
                                                style = MaterialTheme.typography.bodyMedium,
                                                fontWeight = FontWeight.Bold
                                            )
                                            InsigniaEstadoStock(status = prod.status)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                if (filteredLocations.isEmpty()) {
                    item {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(32.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                Icons.Default.Place,
                                contentDescription = null,
                                modifier = Modifier.size(64.dp),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "No hay sectores de bodega registrados",
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }

    // ── Diálogo Agregar Ubicación ──
    if (showAddDialog) {
        DialogoFormularioUbicacion(
            initialLocation = null,
            onDismiss = { showAddDialog = false },
            onSave = { code, zone, shelf, rack, position, status ->
                viewModel.addLocation(
                    code = code,
                    zone = zone,
                    shelf = shelf,
                    rack = rack,
                    position = position,
                    status = status,
                    onSuccess = { showAddDialog = false }
                )
            }
        )
    }

    // ── Diálogo Editar Ubicación ──
    editingLocation?.let { loc ->
        DialogoFormularioUbicacion(
            initialLocation = loc,
            onDismiss = { editingLocation = null },
            onSave = { code, zone, shelf, rack, position, status ->
                viewModel.updateLocation(
                    location = loc,
                    code = code,
                    zone = zone,
                    shelf = shelf,
                    rack = rack,
                    position = position,
                    status = status,
                    onSuccess = { editingLocation = null }
                )
            }
        )
    }

    // ── Diálogo Confirmar Eliminación ──
    deletingItem?.let { item ->
        val loc = item.location
        val prodCount = item.products.size
        AlertDialog(
            onDismissRequest = { deletingItem = null },
            title = { Text("Eliminar Ubicación") },
            text = {
                Text(
                    if (prodCount > 0) {
                        "La ubicación '${loc.code}' tiene $prodCount producto(s) asignado(s). " +
                            "Si la eliminas, esos productos quedarán sin ubicación asignada.\n\n¿Deseas continuar?"
                    } else {
                        "¿Estás seguro de eliminar la ubicación '${loc.code}'? Esta acción no se puede deshacer."
                    }
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        deletingItem = null
                        viewModel.deleteLocation(loc)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Eliminar")
                }
            },
            dismissButton = {
                TextButton(onClick = { deletingItem = null }) {
                    Text("Cancelar")
                }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DialogoFormularioUbicacion(
    initialLocation: ModeloUbicacion?,
    onDismiss: () -> Unit,
    onSave: (String, String, String, String, String, EstadoUbicacionDominio) -> Unit
) {
    var code by remember { mutableStateOf(initialLocation?.code ?: "") }
    var zone by remember { mutableStateOf(initialLocation?.zone ?: "") }
    var shelf by remember { mutableStateOf(initialLocation?.shelf ?: "") }
    var rack by remember { mutableStateOf(initialLocation?.rack ?: "") }
    var position by remember { mutableStateOf(initialLocation?.position ?: "") }
    var status by remember { mutableStateOf(initialLocation?.status ?: EstadoUbicacionDominio.AVAILABLE) }
    var statusExpanded by remember { mutableStateOf(false) }
    var localError by remember { mutableStateOf<String?>(null) }

    val isEditing = initialLocation != null

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (isEditing) "Modificar Ubicación" else "Nueva Ubicación de Bodega",
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.verticalScroll(rememberScrollState())
            ) {
                localError?.let { err ->
                    Text(
                        text = err,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                OutlinedTextField(
                    value = code,
                    onValueChange = { code = it; localError = null },
                    label = { Text("Código (ej: Z1-E1-R1-P1)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = zone,
                    onValueChange = { zone = it; localError = null },
                    label = { Text("Zona / Sector") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = shelf,
                    onValueChange = { shelf = it; localError = null },
                    label = { Text("Estante") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = rack,
                    onValueChange = { rack = it; localError = null },
                    label = { Text("Repisa") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = position,
                    onValueChange = { position = it; localError = null },
                    label = { Text("Posición") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                ExposedDropdownMenuBox(
                    expanded = statusExpanded,
                    onExpandedChange = { statusExpanded = !statusExpanded }
                ) {
                    OutlinedTextField(
                        value = status.displayName,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Estado") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = statusExpanded) },
                        modifier = Modifier
                            .menuAnchor()
                            .fillMaxWidth()
                    )
                    ExposedDropdownMenu(
                        expanded = statusExpanded,
                        onDismissRequest = { statusExpanded = false }
                    ) {
                        EstadoUbicacionDominio.entries.forEach { st ->
                            DropdownMenuItem(
                                text = { Text(st.displayName) },
                                onClick = {
                                    status = st
                                    statusExpanded = false
                                }
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    when {
                        code.isBlank() -> localError = "El código es obligatorio"
                        zone.isBlank() -> localError = "La zona/sector es obligatoria"
                        shelf.isBlank() -> localError = "El estante es obligatorio"
                        rack.isBlank() -> localError = "La repisa es obligatoria"
                        position.isBlank() -> localError = "La posición es obligatoria"
                        else -> onSave(code, zone, shelf, rack, position, status)
                    }
                }
            ) {
                Text(if (isEditing) "Guardar" else "Agregar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        }
    )
}
