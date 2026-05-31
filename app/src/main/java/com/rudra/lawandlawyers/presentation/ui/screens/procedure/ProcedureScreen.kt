package com.rudra.lawandlawyers.presentation.ui.screens.procedure

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProcedureBuilderScreen(
    ownerType: String,
    ownerId: Long,
    viewModel: ProcedureViewModel,
    onBack: () -> Unit
) {
    val state by viewModel.state.collectAsState()
    var showAddStepDialog by remember { mutableStateOf(false) }
    var procedureName by remember { mutableStateOf("") }

    LaunchedEffect(ownerType, ownerId) {
        viewModel.loadProcedure(ownerType, ownerId)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Procedure Builder") },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, "Back") } }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { showAddStepDialog = true }) {
                Icon(Icons.Default.Add, "Add Step")
            }
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = procedureName.ifBlank { state.procedure?.name ?: "" },
                    onValueChange = { procedureName = it },
                    label = { Text("Procedure Name") },
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )
                Spacer(Modifier.width(8.dp))
                Button(onClick = {
                    viewModel.saveProcedure(procedureName, ownerType, ownerId)
                }) { Text("Save") }
            }

            if (state.steps.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("No steps yet. Add a step to get started.", style = MaterialTheme.typography.bodyLarge)
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(state.steps, key = { it.id }) { step ->
                        Card(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier.padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(step.title, fontWeight = FontWeight.Medium)
                                    Text(step.description, style = MaterialTheme.typography.bodySmall)
                                    Row {
                                        if (step.isMandatory) {
                                            Text("* Mandatory", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                                        }
                                        step.estimatedDays?.let {
                                            Text(" | ~${it}d", style = MaterialTheme.typography.bodySmall)
                                        }
                                    }
                                }
                                IconButton(onClick = { viewModel.deleteStep(step) }) {
                                    Icon(Icons.Default.Delete, "Delete", tint = MaterialTheme.colorScheme.error)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddStepDialog) {
        AddProcedureStepDialog(
            onDismiss = { showAddStepDialog = false },
            onConfirm = { title, desc, mandatory, days ->
                viewModel.addStep(title, desc, mandatory, days)
                showAddStepDialog = false
            }
        )
    }
}

@Composable
fun AddProcedureStepDialog(
    onDismiss: () -> Unit,
    onConfirm: (String, String, Boolean, Int?) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var isMandatory by remember { mutableStateOf(false) }
    var estimatedDays by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Step") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Title") }, singleLine = true)
                OutlinedTextField(value = description, onValueChange = { description = it }, label = { Text("Description") }, singleLine = true)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = isMandatory, onCheckedChange = { isMandatory = it })
                    Text("Mandatory")
                }
                OutlinedTextField(value = estimatedDays, onValueChange = { estimatedDays = it }, label = { Text("Estimated Days (optional)") }, singleLine = true)
            }
        },
        confirmButton = {
            TextButton(onClick = {
                if (title.isNotBlank()) {
                    onConfirm(title, description, isMandatory, estimatedDays.toIntOrNull())
                }
            }) { Text("Add") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
