package com.rudra.lawandlawyers.presentation.ui.screens.hearing

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.kizitonwose.calendar.compose.*
import com.kizitonwose.calendar.core.*
import java.text.SimpleDateFormat
import java.time.DayOfWeek
import java.time.Instant
import java.time.YearMonth
import java.time.ZoneId
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HearingListScreen(
    viewModel: HearingViewModel,
    onHearingClick: (Long) -> Unit
) {
    val state by viewModel.state.collectAsState()
    val dateFormat = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
    val currentMonth = remember { YearMonth.now() }
    val startMonth = remember { currentMonth.minusMonths(12) }
    val endMonth = remember { currentMonth.plusMonths(12) }

    val calendarState = rememberCalendarState(
        startMonth = startMonth,
        endMonth = endMonth,
        firstMonth = currentMonth,
        lastMonth = currentMonth.plusMonths(6),
        firstDayOfWeek = DayOfWeek.SUNDAY
    )

    Scaffold(
        topBar = { TopAppBar(title = { Text("Hearings") }) }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            Calendar(
                state = calendarState,
                modifier = Modifier.height(320.dp)
            ) { day ->
                val hasHearing = state.hearingDays.contains(day.date.toEpochDay())
                val isSelected = state.selectedDate?.let {
                    val localDate = Instant.ofEpochMilli(it).atZone(ZoneId.systemDefault()).toLocalDate()
                    localDate == day.date
                } ?: false
                CalendarDayCell(
                    day = day,
                    isSelected = isSelected,
                    hasHearing = hasHearing,
                    onClick = {
                        val calendar = Calendar.getInstance().apply {
                            set(day.date.year, day.date.monthValue - 1, day.date.dayOfMonth, 0, 0, 0)
                            set(Calendar.MILLISECOND, 0)
                        }
                        viewModel.selectDate(calendar.timeInMillis)
                    }
                )
            }

            if (state.selectedDateHearings.isNotEmpty()) {
                Text(
                    "Hearings on ${dateFormat.format(Date(state.selectedDate!!))}",
                    style = MaterialTheme.typography.titleSmall,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )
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
                                Text(hearing.notes, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }
            } else if (!state.isLoading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("Select a date with hearings", style = MaterialTheme.typography.bodyLarge)
                }
            }
        }
    }
}

@Composable
fun CalendarDayCell(
    day: CalendarDay,
    isSelected: Boolean,
    hasHearing: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(40.dp)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                "${day.date.dayOfMonth}",
                style = MaterialTheme.typography.bodyMedium,
                color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
            )
            if (hasHearing) {
                Surface(
                    modifier = Modifier.size(6.dp).padding(top = 2.dp),
                    shape = MaterialTheme.shapes.extraSmall,
                    color = MaterialTheme.colorScheme.primary
                ) {}
            }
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
