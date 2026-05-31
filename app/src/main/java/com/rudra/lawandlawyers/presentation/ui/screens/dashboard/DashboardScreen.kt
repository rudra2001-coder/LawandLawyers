package com.rudra.lawandlawyers.presentation.ui.screens.dashboard

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
fun DashboardScreen(
    viewModel: DashboardViewModel,
    onCaseClick: (Long) -> Unit,
    onHearingClick: (Long) -> Unit
) {
    val state by viewModel.state.collectAsState()
    val dateFormat = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())

    Scaffold(
        topBar = { TopAppBar(title = { Text("Dashboard") }) }
    ) { padding ->
        if (state.isLoading) {
            Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Card(modifier = Modifier.weight(1f)) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text("Open Cases", style = MaterialTheme.typography.titleSmall)
                                Text("${state.openCaseCount}", style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold)
                            }
                        }
                        Card(modifier = Modifier.weight(1f)) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text("Solved This Month", style = MaterialTheme.typography.titleSmall)
                                Text("${state.solvedThisMonth}", style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                if (state.todayHearings.isNotEmpty()) {
                    item {
                        Text("Today's Hearings", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    }
                    items(state.todayHearings) { hearing ->
                        Card(
                            modifier = Modifier.fillMaxWidth().clickable { onHearingClick(hearing.id) }
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text("${hearing.venue} - ${hearing.time}", fontWeight = FontWeight.Medium)
                                Text(hearing.judgeName, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }

                if (state.pendingFollowUps.isNotEmpty()) {
                    item {
                        Text("Pending Follow-ups", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    }
                    items(state.pendingFollowUps) { followUp ->
                        Card(
                            modifier = Modifier.fillMaxWidth().clickable { onCaseClick(followUp.caseId) }
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(followUp.title, fontWeight = FontWeight.Medium)
                                Text("Due: ${dateFormat.format(Date(followUp.dueDate))}", style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }

                if (state.overdueSteps.isNotEmpty()) {
                    item {
                        Text("Overdue Steps", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.error)
                    }
                    items(state.overdueSteps) { step ->
                        Card(
                            modifier = Modifier.fillMaxWidth().clickable { onCaseClick(step.caseId) },
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(step.stepTitle, fontWeight = FontWeight.Medium)
                            }
                        }
                    }
                }
            }
        }
    }
}
