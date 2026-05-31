package com.rudra.lawandlawyers.presentation.ui.screens.caseregister

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.rudra.lawandlawyers.presentation.ui.screens.cases.CaseDetailViewModel
import com.rudra.lawandlawyers.presentation.ui.screens.section.SectionViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CaseRegisterScreen(
    viewModel: CaseDetailViewModel,
    onBack: () -> Unit,
    onCaseCreated: (Long) -> Unit
) {
    val state by viewModel.state.collectAsState()
    val sectionViewModel: SectionViewModel = hiltViewModel()
    val sectionState by sectionViewModel.state.collectAsState()

    var clientName by remember { mutableStateOf("") }
    var clientContact by remember { mutableStateOf("") }
    var lossDateMillis by remember { mutableStateOf(System.currentTimeMillis()) }
    var description by remember { mutableStateOf("") }
    var selectedSectionId by remember { mutableStateOf<Long?>(null) }
    var expanded by remember { mutableStateOf(false) }
    var showDatePicker by remember { mutableStateOf(false) }

    LaunchedEffect(state.registrationResult) {
        state.registrationResult?.let { onCaseCreated(it) }
    }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(initialSelectedDateMillis = lossDateMillis)
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let { lossDateMillis = it }
                    showDatePicker = false
                }) { Text("OK") }
            },
            dismissButton = { TextButton(onClick = { showDatePicker = false }) { Text("Cancel") } }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    val dateFormat = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Register Case") },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, "Back") } }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                OutlinedTextField(
                    value = clientName,
                    onValueChange = { clientName = it },
                    label = { Text("Client Name") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
            }
            item {
                OutlinedTextField(
                    value = clientContact,
                    onValueChange = { clientContact = it },
                    label = { Text("Client Contact") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
            }
            item {
                OutlinedButton(
                    onClick = { showDatePicker = true },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Loss Date: ${dateFormat.format(Date(lossDateMillis))}")
                }
            }
            item {
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Description") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 3
                )
            }
            item {
                ExposedDropdownMenuBox(
                    expanded = expanded,
                    onExpandedChange = { expanded = it }
                ) {
                    OutlinedTextField(
                        value = sectionState.sections.find { it.id == selectedSectionId }?.title ?: "Select Section",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Section") },
                        modifier = Modifier.fillMaxWidth().menuAnchor(),
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) }
                    )
                    ExposedDropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false }
                    ) {
                        sectionState.sections.forEach { section ->
                            DropdownMenuItem(
                                text = { Text("${section.sectionNumber} - ${section.title}") },
                                onClick = {
                                    selectedSectionId = section.id
                                    expanded = false
                                }
                            )
                        }
                    }
                }
            }
            item {
                Button(
                    onClick = {
                        selectedSectionId?.let { sectionId ->
                            viewModel.registerCase(clientName, clientContact, lossDateMillis, description, sectionId)
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = clientName.isNotBlank() && selectedSectionId != null && !state.isRegistering
                ) {
                    if (state.isRegistering) {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                    } else {
                        Text("Register Case")
                    }
                }
            }
        }
    }
}
