package com.example.dsy1105_006d_lc7.ui.screens.movement

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.dsy1105_006d_lc7.domain.model.ModeloMovimientoInventario
import com.example.dsy1105_006d_lc7.domain.model.TipoMovimientoDominio
import com.example.dsy1105_006d_lc7.ui.components.InsigniaTipoMovimiento
import com.example.dsy1105_006d_lc7.ui.theme.StockCritical
import com.example.dsy1105_006d_lc7.ui.theme.StockOptimal
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaHistorialMovimientos(
    onRegisterMovement: () -> Unit,
    onProductClick: (Long) -> Unit,
    viewModel: HistorialMovimientosViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val dateFormat = remember { SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()) }

    var detailMovement by remember { mutableStateOf<ModeloMovimientoInventario?>(null) }
    var editMovement by remember { mutableStateOf<ModeloMovimientoInventario?>(null) }
    var deleteMovement by remember { mutableStateOf<ModeloMovimientoInventario?>(null) }

    LaunchedEffect(state.errorMessage, state.successMessage) {
        val msg = state.errorMessage ?: state.successMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearMessages()
        }
    }

    val filteredMovements = remember(state.movements, state.searchQuery, state.selectedType) {
        state.movements.filter { mov ->
            val matchesType = state.selectedType == null || mov.movementType == state.selectedType
            val q = state.searchQuery.trim()
            val matchesQuery = q.isEmpty() ||
                mov.productName.contains(q, ignoreCase = true) ||
                mov.productCode.contains(q, ignoreCase = true) ||
                mov.reason.contains(q, ignoreCase = true) ||
                mov.userId.contains(q, ignoreCase = true) ||
                (mov.observation?.contains(q, ignoreCase = true) == true)
            matchesType && matchesQuery
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onRegisterMovement,
                containerColor = MaterialTheme.colorScheme.primary
            ) {
                Icon(Icons.Default.Add, contentDescription = "Registrar Movimiento")
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 88.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // ── Header ──
            item {
                Column {
                    Text(
                        text = "Historial de Movimientos",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${filteredMovements.size} movimiento(s) encontrado(s)",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // ── Buscador ──
            item {
                OutlinedTextField(
                    value = state.searchQuery,
                    onValueChange = viewModel::onSearchQueryChange,
                    placeholder = { Text("Buscar por producto, código, motivo o usuario...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    trailingIcon = {
                        if (state.searchQuery.isNotEmpty()) {
                            IconButton(onClick = { viewModel.onSearchQueryChange("") }) {
                                Icon(Icons.Default.Clear, contentDescription = "Limpiar")
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // ── Filtros por tipo ──
            item {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    item {
                        FilterChip(
                            selected = state.selectedType == null,
                            onClick = { viewModel.onTypeSelected(null) },
                            label = { Text("Todos") }
                        )
                    }
                    items(TipoMovimientoDominio.entries) { type ->
                        FilterChip(
                            selected = state.selectedType == type,
                            onClick = { viewModel.onTypeSelected(type) },
                            label = { Text(type.displayName) }
                        )
                    }
                }
            }

            // ── Loading / Empty / List ──
            if (state.isLoading) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }
            } else if (filteredMovements.isEmpty()) {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            Icons.Default.History,
                            contentDescription = null,
                            modifier = Modifier.size(64.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "No hay movimientos que mostrar",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                items(filteredMovements, key = { it.id }) { mov ->
                    TarjetaMovimientoGeneral(
                        movement = mov,
                        formattedDate = dateFormat.format(Date(mov.timestamp)),
                        onClick = { detailMovement = mov },
                        onEdit = { editMovement = mov },
                        onDelete = { deleteMovement = mov }
                    )
                }
            }
        }
    }

    // ── Diálogo Ver Detalle ──
    detailMovement?.let { mov ->
        AlertDialog(
            onDismissRequest = { detailMovement = null },
            title = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("Detalle del Movimiento", fontWeight = FontWeight.Bold)
                }
            },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.verticalScroll(rememberScrollState())
                ) {
                    InsigniaTipoMovimiento(type = mov.movementType)
                    HorizontalDivider()
                    DetalleFila("Producto", mov.productName)
                    if (mov.productCode.isNotBlank()) {
                        DetalleFila("Código", mov.productCode)
                    }
                    DetalleFila(
                        "Cantidad",
                        if (mov.movementType == TipoMovimientoDominio.ADJUSTMENT) {
                            "${mov.quantity} un. (ajuste)"
                        } else {
                            "${if (mov.movementType.isIncoming) "+" else "-"}${mov.quantity} un."
                        }
                    )
                    DetalleFila("Stock Anterior", "${mov.previousStock}")
                    DetalleFila("Stock Resultante", "${mov.resultingStock}")
                    DetalleFila("Motivo", mov.reason)
                    if (!mov.observation.isNullOrBlank()) {
                        DetalleFila("Observación", mov.observation)
                    }
                    DetalleFila("Usuario", mov.userId)
                    DetalleFila("Fecha", dateFormat.format(Date(mov.timestamp)))

                    TextButton(
                        onClick = {
                            detailMovement = null
                            onProductClick(mov.productId)
                        },
                        contentPadding = PaddingValues(0.dp)
                    ) {
                        Icon(Icons.Default.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Ver ficha del producto")
                    }
                }
            },
            confirmButton = {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TextButton(
                        onClick = {
                            detailMovement = null
                            deleteMovement = mov
                        },
                        colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                    ) {
                        Text("Eliminar")
                    }
                    Button(
                        onClick = {
                            detailMovement = null
                            editMovement = mov
                        }
                    ) {
                        Text("Modificar")
                    }
                }
            },
            dismissButton = {
                TextButton(onClick = { detailMovement = null }) {
                    Text("Cerrar")
                }
            }
        )
    }

    // ── Diálogo Modificar Movimiento ──
    editMovement?.let { mov ->
        DialogoEditarMovimiento(
            movement = mov,
            onDismiss = { editMovement = null },
            onSave = { newType, newQty, newReason, newObs ->
                viewModel.updateMovement(
                    movementId = mov.id,
                    newType = newType,
                    newQuantity = newQty,
                    newReason = newReason,
                    newObservation = newObs,
                    onSuccess = { editMovement = null }
                )
            }
        )
    }

    // ── Diálogo Confirmar Eliminación ──
    deleteMovement?.let { mov ->
        AlertDialog(
            onDismissRequest = { deleteMovement = null },
            title = { Text("Eliminar Movimiento") },
            text = {
                Text(
                    "¿Estás seguro de eliminar este movimiento de '${mov.productName}'?\n\n" +
                        "Al eliminarlo, se revertirá su impacto en el stock actual del producto."
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        val id = mov.id
                        deleteMovement = null
                        viewModel.deleteMovement(id) {}
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Eliminar")
                }
            },
            dismissButton = {
                TextButton(onClick = { deleteMovement = null }) {
                    Text("Cancelar")
                }
            }
        )
    }
}

@Composable
private fun TarjetaMovimientoGeneral(
    movement: ModeloMovimientoInventario,
    formattedDate: String,
    onClick: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val qtyText = if (movement.movementType == TipoMovimientoDominio.ADJUSTMENT) {
        "= ${movement.quantity} un."
    } else {
        "${if (movement.movementType.isIncoming) "+" else "-"}${movement.quantity} un."
    }
    val qtyColor = when {
        movement.movementType == TipoMovimientoDominio.ADJUSTMENT -> MaterialTheme.colorScheme.primary
        movement.movementType.isIncoming -> StockOptimal
        else -> StockCritical
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = movement.productName,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (movement.productCode.isNotBlank()) {
                        Text(
                            text = movement.productCode,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    IconButton(onClick = onEdit, modifier = Modifier.size(32.dp)) {
                        Icon(
                            Icons.Default.Edit,
                            contentDescription = "Modificar",
                            modifier = Modifier.size(18.dp),
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                    IconButton(onClick = onDelete, modifier = Modifier.size(32.dp)) {
                        Icon(
                            Icons.Default.Delete,
                            contentDescription = "Eliminar",
                            modifier = Modifier.size(18.dp),
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    InsigniaTipoMovimiento(type = movement.movementType)
                    Text(
                        text = qtyText,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = qtyColor
                    )
                }
                Text(
                    text = "Ant: ${movement.previousStock} → Stock: ${movement.resultingStock}",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = movement.reason,
                style = MaterialTheme.typography.bodySmall,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Text(
                text = "$formattedDate • Por: ${movement.userId}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun DetalleFila(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = "$label:",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(0.4f)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.weight(0.6f)
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DialogoEditarMovimiento(
    movement: ModeloMovimientoInventario,
    onDismiss: () -> Unit,
    onSave: (TipoMovimientoDominio, Int, String, String?) -> Unit
) {
    var selectedType by remember { mutableStateOf(movement.movementType) }
    var quantityText by remember { mutableStateOf(movement.quantity.toString()) }
    var reason by remember { mutableStateOf(movement.reason) }
    var observation by remember { mutableStateOf(movement.observation ?: "") }
    var typeExpanded by remember { mutableStateOf(false) }
    var localError by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Modificar Movimiento", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.verticalScroll(rememberScrollState())
            ) {
                Text(
                    text = movement.productName,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold
                )

                localError?.let { err ->
                    Text(
                        text = err,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                ExposedDropdownMenuBox(
                    expanded = typeExpanded,
                    onExpandedChange = { typeExpanded = !typeExpanded }
                ) {
                    OutlinedTextField(
                        value = selectedType.displayName,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Tipo de Movimiento") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = typeExpanded) },
                        modifier = Modifier
                            .menuAnchor()
                            .fillMaxWidth()
                    )
                    ExposedDropdownMenu(
                        expanded = typeExpanded,
                        onDismissRequest = { typeExpanded = false }
                    ) {
                        TipoMovimientoDominio.entries.forEach { type ->
                            DropdownMenuItem(
                                text = { Text(type.displayName) },
                                onClick = {
                                    selectedType = type
                                    typeExpanded = false
                                }
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = quantityText,
                    onValueChange = { input ->
                        if (input.all { it.isDigit() }) {
                            quantityText = input
                            localError = null
                        }
                    },
                    label = {
                        Text(
                            if (selectedType == TipoMovimientoDominio.ADJUSTMENT) "Nuevo Stock Total"
                            else "Cantidad"
                        )
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = reason,
                    onValueChange = {
                        reason = it
                        localError = null
                    },
                    label = { Text("Motivo") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = observation,
                    onValueChange = { observation = it },
                    label = { Text("Observación (opcional)") },
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val qty = quantityText.toIntOrNull()
                    when {
                        qty == null || qty <= 0 -> localError = "Ingresa una cantidad válida mayor a 0"
                        reason.isBlank() -> localError = "El motivo es obligatorio"
                        else -> onSave(selectedType, qty, reason, observation.ifBlank { null })
                    }
                }
            ) {
                Text("Guardar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        }
    )
}
