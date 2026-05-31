package com.rudra.lawandlawyers.presentation.ui.screens.cases

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import com.rudra.lawandlawyers.domain.model.AuditLog
import com.rudra.lawandlawyers.domain.model.Document
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CaseDetailScreen(
    caseId: Long,
    viewModel: CaseDetailViewModel,
    onBack: () -> Unit,
    onEditProcedure: () -> Unit
) {
    val state by viewModel.state.collectAsState()
    val context = LocalContext.current
    val dateFormat = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
    var showAddStepDialog by remember { mutableStateOf(false) }
    var showAddHearingDialog by remember { mutableStateOf(false) }
    var showAddFollowUpDialog by remember { mutableStateOf(false) }
    var showSolveDialog by remember { mutableStateOf(false) }
    var showDocumentMenu by remember { mutableStateOf(false) }

    val filePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        uri?.let {
            val mimeType = context.contentResolver.getType(it) ?: "*/*"
            val fileName = getFileName(context, it)
            viewModel.addDocument(context, it, fileName, mimeType)
        }
    }

    LaunchedEffect(caseId) {
        viewModel.loadCase(caseId)
    }

    LaunchedEffect(state.pdfFile) {
        state.pdfFile?.let { file ->
            val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "application/pdf"
                putExtra(Intent.EXTRA_STREAM, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(Intent.createChooser(shareIntent, "Share PDF"))
            viewModel.clearPdfFile()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(state.case?.caseNumber ?: "Case Detail") },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, "Back") } },
                actions = {
                    IconButton(onClick = { viewModel.exportPdf(context) }) {
                        Icon(Icons.Default.Share, "Export PDF")
                    }
                }
            )
        },
        floatingActionButton = {
            if (state.case?.status != "SOLVED") {
                FloatingActionButton(onClick = { showSolveDialog = true }) {
                    Icon(Icons.Default.Check, "Mark as Solved")
                }
            }
        }
    ) { padding ->
        if (state.isLoading) {
            Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                state.case?.let { case ->
                    item {
                        Card(modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text("Client: ${case.clientName}", style = MaterialTheme.typography.titleMedium)
                                Text("Contact: ${case.clientContact}", style = MaterialTheme.typography.bodyMedium)
                                Text("Loss Date: ${dateFormat.format(Date(case.lossDate))}", style = MaterialTheme.typography.bodySmall)
                                Text("Section: ${state.sectionName}", style = MaterialTheme.typography.bodySmall)
                                Text("Status: ${case.status}", color = when (case.status) {
                                    "SOLVED" -> MaterialTheme.colorScheme.primary
                                    else -> MaterialTheme.colorScheme.error
                                })
                            }
                        }
                    }
                }

                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Procedure Steps", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        TextButton(onClick = onEditProcedure) { Text("Edit") }
                    }
                }

                items(state.procedureSteps) { step ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = if (step.isCompleted) CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant
                        ) else CardDefaults.cardColors()
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = step.isCompleted,
                                onCheckedChange = { viewModel.toggleStep(step.id) }
                            )
                            Spacer(Modifier.width(8.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    step.stepTitle,
                                    fontWeight = FontWeight.Medium,
                                    textDecoration = if (step.isCompleted) TextDecoration.LineThrough else TextDecoration.None
                                )
                                if (step.isMandatory) Text("* Mandatory", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                                step.dueDate?.let {
                                    Text("Due: ${dateFormat.format(Date(it))}", style = MaterialTheme.typography.bodySmall)
                                }
                            }
                        }
                    }
                }

                item {
                    OutlinedButton(
                        onClick = { showAddStepDialog = true },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "Add custom step")
                        Spacer(Modifier.width(8.dp))
                        Text("Add Custom Step")
                    }
                }

                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Hearings", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        TextButton(onClick = { showAddHearingDialog = true }) { Text("Add") }
                    }
                }

                items(state.hearings) { hearing ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("${dateFormat.format(Date(hearing.date))} at ${hearing.time}", fontWeight = FontWeight.Medium)
                            Text(hearing.venue, style = MaterialTheme.typography.bodySmall)
                            Text(hearing.judgeName, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }

                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Follow-ups", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        TextButton(onClick = { showAddFollowUpDialog = true }) { Text("Add") }
                    }
                }

                items(state.followUps) { followUp ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(followUp.title, fontWeight = FontWeight.Medium)
                            Text("Due: ${dateFormat.format(Date(followUp.dueDate))}", style = MaterialTheme.typography.bodySmall)
                            Text("Priority: ${followUp.priority}", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }

                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Documents", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        TextButton(onClick = {
                            filePickerLauncher.launch(arrayOf("*/*"))
                        }) { Text("Add") }
                    }
                }

                items(state.documents) { doc ->
                    DocumentCard(
                        doc = doc,
                        onOpen = { viewModel.openDocument(context, doc) },
                        onDelete = { viewModel.deleteDocument(context, doc) }
                    )
                }

                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Activity History", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        TextButton(onClick = { viewModel.toggleShowAuditLog() }) {
                            Text(if (state.showAuditLog) "Hide" else "Show")
                        }
                    }
                }

                if (state.showAuditLog) {
                    if (state.auditLogs.isEmpty()) {
                        item {
                            Text("No activity recorded yet", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    } else {
                        items(state.auditLogs) { log ->
                            AuditLogCard(log = log)
                        }
                    }
                }
            }
        }
    }

    if (showAddStepDialog) {
        AddStepDialog(
            onDismiss = { showAddStepDialog = false },
            onConfirm = { title, desc, mandatory, days ->
                viewModel.addCustomStep(title, desc, mandatory, days)
                showAddStepDialog = false
            }
        )
    }

    if (showAddHearingDialog) {
        AddHearingDialog(
            onDismiss = { showAddHearingDialog = false },
            onConfirm = { date, time, venue, judge, notes ->
                viewModel.addHearing(date, time, venue, judge, notes)
                showAddHearingDialog = false
            }
        )
    }

    if (showAddFollowUpDialog) {
        AddFollowUpDialog(
            onDismiss = { showAddFollowUpDialog = false },
            onConfirm = { title, dueDate, priority ->
                viewModel.addFollowUp(title, dueDate, priority)
                showAddFollowUpDialog = false
            }
        )
    }

    if (showSolveDialog) {
        AlertDialog(
            onDismissRequest = { showSolveDialog = false },
            title = { Text("Mark as Solved?") },
            text = { Text("All mandatory steps should be completed.") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.solveCase(force = false)
                    showSolveDialog = false
                }) { Text("Mark Solved") }
            },
            dismissButton = {
                TextButton(onClick = { showSolveDialog = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
fun DocumentCard(
    doc: Document,
    onOpen: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onOpen)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = if (doc.mimeType.startsWith("image")) Icons.Default.Image
                    else if (doc.mimeType == "application/pdf") Icons.Default.PictureAsPdf
                    else Icons.Default.AttachFile,
                contentDescription = "Document type: ${doc.mimeType}",
                tint = MaterialTheme.colorScheme.primary
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(doc.fileName, fontWeight = FontWeight.Medium, maxLines = 1)
                Text(
                    formatFileSize(doc.fileSize),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Default.Delete, "Delete", tint = MaterialTheme.colorScheme.error)
            }
        }
    }
}

private fun getFileName(context: Context, uri: Uri): String {
    var name = "document"
    context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
        val nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
        if (nameIndex >= 0 && cursor.moveToFirst()) {
            name = cursor.getString(nameIndex)
        }
    }
    return name
}

private fun formatFileSize(bytes: Long): String {
    return when {
        bytes < 1024 -> "$bytes B"
        bytes < 1024 * 1024 -> "${bytes / 1024} KB"
        else -> "%.1f MB".format(bytes.toDouble() / (1024 * 1024))
    }
}

@Composable
fun AuditLogCard(log: AuditLog) {
    val dateFormat = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.Top
        ) {
            Icon(
                imageVector = when {
                    log.action.contains("ADDED") || log.action.contains("ATTACHED") -> Icons.Default.AddCircle
                    log.action.contains("SOLVED") || log.action.contains("CHECKED") || log.action.contains("COMPLETED") -> Icons.Default.CheckCircle
                    log.action.contains("DELETED") || log.action.contains("UNCHECKED") -> Icons.Default.RemoveCircle
                    else -> Icons.Default.Info
                },
                contentDescription = "Activity: ${log.action}",
                modifier = Modifier.size(20.dp),
                tint = when {
                    log.action.contains("DELETED") || log.action.contains("UNCHECKED") -> MaterialTheme.colorScheme.error
                    log.action.contains("SOLVED") || log.action.contains("COMPLETED") -> MaterialTheme.colorScheme.primary
                    else -> MaterialTheme.colorScheme.onSurfaceVariant
                }
            )
            Spacer(Modifier.width(8.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(log.description, style = MaterialTheme.typography.bodySmall)
                Text(
                    dateFormat.format(Date(log.timestamp)),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
