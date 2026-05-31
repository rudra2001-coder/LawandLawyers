package com.rudra.lawandlawyers.presentation.ui.screens.section

import androidx.compose.foundation.clickable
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
import com.rudra.lawandlawyers.domain.model.Group
import com.rudra.lawandlawyers.domain.model.Section
import com.rudra.lawandlawyers.presentation.ui.screens.group.GroupViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SectionListScreen(
    viewModel: SectionViewModel,
    onSectionClick: (Long) -> Unit,
    onAddSection: () -> Unit
) {
    val state by viewModel.state.collectAsState()
    var showAddDialog by remember { mutableStateOf(false) }
    var showEditDialog by remember { mutableStateOf<Section?>(null) }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Sections") }) },
        floatingActionButton = {
            FloatingActionButton(onClick = { showAddDialog = true }) {
                Icon(Icons.Default.Add, "Add Section")
            }
        }
    ) { padding ->
        if (state.isLoading) {
            Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(state.sections) { section ->
                    Card(
                        modifier = Modifier.fillMaxWidth().clickable { onSectionClick(section.id) }
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(section.sectionNumber, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)
                                Text(section.title, style = MaterialTheme.typography.bodyMedium)
                            }
                            IconButton(onClick = { showEditDialog = section }) {
                                Icon(Icons.Default.Edit, "Edit")
                            }
                            IconButton(onClick = { viewModel.deleteSection(section) }) {
                                Icon(Icons.Default.Delete, "Delete", tint = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog || showEditDialog != null) {
        val editingSection = showEditDialog
        val initialNumber = if (editingSection != null) editingSection.sectionNumber else viewModel.getNextSectionNumber()
        val initialTitle = editingSection?.title ?: ""
        val initialDetails = editingSection?.details ?: ""
        val initialGroupId = editingSection?.groupId

        SectionFormDialog(
            initialNumber = initialNumber,
            initialTitle = initialTitle,
            initialDetails = initialDetails,
            initialGroupId = initialGroupId,
            groups = state.groups,
            isEditing = editingSection != null,
            onDismiss = { showAddDialog = false; showEditDialog = null },
            onConfirm = { number, title, details, groupId ->
                viewModel.saveSection(editingSection?.id ?: 0L, number, title, details, groupId)
                showAddDialog = false
                showEditDialog = null
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SectionDetailScreen(
    sectionId: Long,
    viewModel: SectionViewModel,
    groupViewModel: GroupViewModel,
    onBack: () -> Unit,
    onEditProcedure: () -> Unit
) {
    val state by viewModel.state.collectAsState()

    LaunchedEffect(sectionId) {
        viewModel.loadSection(sectionId)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Section Detail") },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, "Back") } }
            )
        }
    ) { padding ->
        state.currentSection?.let { section ->
            Column(
                modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(section.sectionNumber, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(section.title, style = MaterialTheme.typography.titleSmall)
                        Text(section.details, style = MaterialTheme.typography.bodyMedium)
                        section.groupId?.let {
                            val groupName = state.groups.find { g -> g.id == it }?.name ?: "Unknown"
                            Text("Group: $groupName", style = MaterialTheme.typography.bodySmall)
                        }
                        Text("Cases: ${state.sectionCaseCount}", style = MaterialTheme.typography.bodySmall)
                    }
                }

                Button(
                    onClick = onEditProcedure,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.Edit, contentDescription = "Edit procedure")
                    Spacer(Modifier.width(8.dp))
                    Text("Manage Procedure")
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SectionFormDialog(
    initialNumber: String,
    initialTitle: String,
    initialDetails: String,
    initialGroupId: Long?,
    groups: List<Group>,
    isEditing: Boolean,
    onDismiss: () -> Unit,
    onConfirm: (String, String, String, Long?) -> Unit
) {
    var number by remember { mutableStateOf(initialNumber) }
    var title by remember { mutableStateOf(initialTitle) }
    var details by remember { mutableStateOf(initialDetails) }
    var selectedGroupId by remember { mutableStateOf(initialGroupId) }
    var groupExpanded by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (isEditing) "Edit Section" else "Add Section") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = number, onValueChange = { number = it }, label = { Text("Section Number") }, singleLine = true)
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Title") }, singleLine = true)
                OutlinedTextField(value = details, onValueChange = { details = it }, label = { Text("Details") }, singleLine = true)
                ExposedDropdownMenuBox(
                    expanded = groupExpanded,
                    onExpandedChange = { groupExpanded = it }
                ) {
                    OutlinedTextField(
                        value = groups.find { it.id == selectedGroupId }?.name ?: "No Group",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Group (optional)") },
                        modifier = Modifier.fillMaxWidth().menuAnchor(),
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = groupExpanded) }
                    )
                    ExposedDropdownMenu(
                        expanded = groupExpanded,
                        onDismissRequest = { groupExpanded = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text("No Group") },
                            onClick = { selectedGroupId = null; groupExpanded = false }
                        )
                        groups.forEach { group ->
                            DropdownMenuItem(
                                text = { Text(group.name) },
                                onClick = { selectedGroupId = group.id; groupExpanded = false }
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                if (number.isNotBlank() && title.isNotBlank()) {
                    onConfirm(number, title, details, selectedGroupId)
                }
            }) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
