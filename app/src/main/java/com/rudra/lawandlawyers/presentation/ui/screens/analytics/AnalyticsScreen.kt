package com.rudra.lawandlawyers.presentation.ui.screens.analytics

import android.graphics.Paint
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AnalyticsScreen(viewModel: AnalyticsViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.loadAnalytics()
    }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Analytics") })
        }
    ) { innerPadding ->
        if (state.isLoading) {
            Box(
                modifier = Modifier.fillMaxSize().padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                OverviewCards(state)
                CaseStatusPieChart(state)
                HearingProgressBar(state)
                FollowUpSummary(state)
                SectionResolutionChart(state)
            }
        }
    }
}

@Composable
private fun OverviewCards(state: AnalyticsState) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        StatCard("Total Cases", state.totalCases.toString(), Color(0xFF1565C0), Modifier.weight(1f))
        StatCard("Open", state.openCases.toString(), Color(0xFFE65100), Modifier.weight(1f))
        StatCard("In Progress", state.inProgressCases.toString(), Color(0xFFF9A825), Modifier.weight(1f))
        StatCard("Solved", state.solvedCases.toString(), Color(0xFF2E7D32), Modifier.weight(1f))
    }
}

@Composable
private fun StatCard(label: String, value: String, color: Color, modifier: Modifier = Modifier) {
    Card(modifier = modifier) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(value, fontSize = 24.sp, fontWeight = FontWeight.Bold, color = color)
            Text(label, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun CaseStatusPieChart(state: AnalyticsState) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Case Status Distribution", fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
            Spacer(Modifier.height(8.dp))

            val slices = listOf(
                PieSlice("Open", state.openCases.toFloat(), Color(0xFFE65100)),
                PieSlice("In Progress", state.inProgressCases.toFloat(), Color(0xFFF9A825)),
                PieSlice("Solved", state.solvedCases.toFloat(), Color(0xFF2E7D32))
            ).filter { it.value > 0 }

            if (slices.isEmpty()) {
                Text("No cases", color = MaterialTheme.colorScheme.onSurfaceVariant)
            } else {
                Box(
                    modifier = Modifier.fillMaxWidth().height(180.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.size(140.dp)) {
                        val total = slices.map { it.value }.sum()
                        var startAngle = -90f
                        slices.forEach { slice ->
                            val sweepAngle = (slice.value / total) * 360f
                            drawArc(
                                color = slice.color,
                                startAngle = startAngle,
                                sweepAngle = sweepAngle,
                                useCenter = true,
                                size = Size(size.width, size.height)
                            )
                            startAngle += sweepAngle
                        }
                        drawCircle(Color.White, radius = size.width * 0.35f)
                        drawContext.canvas.nativeCanvas.drawText(
                            "${(state.caseCompletionRate * 100).toInt()}%",
                            size.width / 2f,
                            size.height / 2f + 6f,
                            Paint().apply {
                                textSize = 28f
                                textAlign = Paint.Align.CENTER
                                this.color = android.graphics.Color.DKGRAY
                                isFakeBoldText = true
                            }
                        )
                    }
                }

                Spacer(Modifier.height(8.dp))
                slices.forEach { slice ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(Modifier.size(10.dp).padding(end = 4.dp)) {
                                Canvas(Modifier.fillMaxSize()) {
                                    drawCircle(slice.color)
                                }
                            }
                            Spacer(Modifier.width(4.dp))
                            Text(slice.label, fontSize = 13.sp)
                        }
                        Text("${slice.value.toInt()}", fontWeight = FontWeight.Medium, fontSize = 13.sp)
                    }
                }
            }
        }
    }
}

private data class PieSlice(val label: String, val value: Float, val color: Color)

@Composable
private fun HearingProgressBar(state: AnalyticsState) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Hearings", fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
            Spacer(Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Total: ${state.totalHearings}", fontSize = 13.sp)
                Text("Completed: ${state.completedHearings}", fontSize = 13.sp, color = Color(0xFF2E7D32))
                Text("Pending: ${state.pendingHearings}", fontSize = 13.sp, color = Color(0xFFE65100))
            }

            Spacer(Modifier.height(8.dp))

            if (state.totalHearings > 0) {
                val completedFraction = state.completedHearings.toFloat() / state.totalHearings
                LinearProgressIndicator(
                    progress = completedFraction,
                    modifier = Modifier.fillMaxWidth().height(12.dp),
                    color = Color(0xFF2E7D32),
                    trackColor = Color(0xFFE65100).copy(alpha = 0.3f),
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    "${(completedFraction * 100).toInt()}% completed",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun FollowUpSummary(state: AnalyticsState) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Follow-ups", fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Total: ${state.totalFollowUps}", fontSize = 13.sp)
                Text("Overdue: ${state.overdueFollowUps}", fontSize = 13.sp, color = if (state.overdueFollowUps > 0) Color(0xFFD32F2F) else Color(0xFF2E7D32))
            }
        }
    }
}

@Composable
private fun SectionResolutionChart(state: AnalyticsState) {
    if (state.sectionStats.isEmpty()) return

    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Avg Resolution Days by Section", fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
            Spacer(Modifier.height(12.dp))

            val maxDays = state.sectionStats.maxOfOrNull { it.avgResolutionDays } ?: 1.0
            val barMax = maxOf(maxDays, 1.0)

            state.sectionStats.forEach { stat ->
                Column(modifier = Modifier.padding(vertical = 4.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            stat.sectionName,
                            fontSize = 12.sp,
                            modifier = Modifier.weight(1f),
                            maxLines = 1
                        )
                        Text(
                            if (stat.avgResolutionDays > 0) "${stat.avgResolutionDays}d" else "N/A",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                    Spacer(Modifier.height(2.dp))
                    Box(modifier = Modifier.fillMaxWidth().height(20.dp)) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val barWidth = (stat.avgResolutionDays / barMax).toFloat() * size.width
                            drawRoundRect(
                                color = Color(0xFF1565C0),
                                topLeft = Offset.Zero,
                                size = Size(barWidth.coerceAtLeast(4f), size.height),
                                cornerRadius = CornerRadius(4f, 4f)
                            )
                        }
                        Text(
                            "${stat.totalCases} cases, ${stat.solvedCases} solved",
                            fontSize = 10.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.align(Alignment.CenterStart).padding(start = 4.dp)
                        )
                    }
                }
            }
        }
    }
}
