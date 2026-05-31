package com.rudra.lawandlawyers.presentation.ui.screens.hearing

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HearingListScreen(
    viewModel: HearingViewModel,
    onHearingClick: (Long) -> Unit
) {
    val state by viewModel.state.collectAsState()
    val dateFormat = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
    var showDatePicker by remember { mutableStateOf(false) }
    val datePickerState = rememberDatePickerState(
        initialSelectedDateMillis = state.selectedDate ?: System.currentTimeMillis()
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Hearings") },
                actions = {
                    IconButton(onClick = { showDatePicker = true }) {
                        Icon(Icons.Default.CalendarMonth, "Pick date")
                    }
                }
            )
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            if (state.selectedDate != null) {
                Text(
                    "Hearings on ${dateFormat.format(Date(state.selectedDate!!))}",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )

                if (state.selectedDateHearings.isEmpty()) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("No hearings on this date", style = MaterialTheme.typography.bodyLarge)
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(state.selectedDateHearings) { hearing ->
                            Card(
                                modifier = Modifier.fillMaxWidth().clickable { onHearingClick(hearing.id) }
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Text("${hearing.venue} - ${hearing.time}", fontWeight = FontWeight.Medium)
                                    Text(hearing.judgeName, style = MaterialTheme.typography.bodySmall)
                                    hearing.notes?.let { Text(it, style = MaterialTheme.typography.bodySmall) }
                                }
                            }
                        }
                    }
                }
            } else if (!state.isLoading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Tap the calendar icon to pick a date", style = MaterialTheme.typography.bodyLarge)
                        Spacer(Modifier.height(8.dp))
                        FilledTonalButton(onClick = { showDatePicker = true }) {
                            Icon(Icons.Default.CalendarMonth, "Pick date")
                            Spacer(Modifier.width(8.dp))
                            Text("Pick Date")
                        }
                    }
                }
            }
        }
    }

    if (showDatePicker) {
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let { viewModel.selectDate(it) }
                    showDatePicker = false
                }) { Text("OK") }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("Cancel") }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HearingDetailScreen(
    hearingId: Long,
    viewModel: HearingViewModel,
    onBack: () -> Unit
) {
    val state by viewModel.state.collectAsState()
    val dateFormat = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())

    LaunchedEffect(hearingId) {
        viewModel.loadHearing(hearingId)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Hearing Detail") },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, "Back") } }
            )
        }
    ) { padding ->
        state.currentHearing?.let { hearing ->
            Column(
                modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Date: ${dateFormat.format(Date(hearing.date))}", style = MaterialTheme.typography.titleMedium)
                        Text("Time: ${hearing.time}", style = MaterialTheme.typography.bodyMedium)
                        Text("Venue: ${hearing.venue}", style = MaterialTheme.typography.bodyMedium)
                        Text("Judge: ${hearing.judgeName}", style = MaterialTheme.typography.bodyMedium)
                        Text("Notes: ${hearing.notes}", style = MaterialTheme.typography.bodyMedium)
                        Text("Status: ${if (hearing.isCompleted) "Completed" else "Pending"}", color = if (hearing.isCompleted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error)
                    }
                }

                if (!hearing.isCompleted) {
                    Button(
                        onClick = { viewModel.markHearingCompleted(hearingId) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Mark as Completed")
                    }
                }

                OutlinedButton(
                    onClick = { viewModel.deleteHearing(hearingId); onBack() },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Delete")
                }
            }
        } ?: Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
    }
}
