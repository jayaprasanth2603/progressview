package com.example.ui.admin

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.components.BarChart3D
import com.example.ui.components.ChartBarEntry
import com.example.ui.components.GlassCard3D
import com.example.ui.components.HorizontalMeter3D
import com.example.ui.components.IconOrb3D
import com.example.ui.components.ProgressRing3D
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusBadge
import com.example.ui.components.TrendLineChart3D
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.PvTheme
import com.example.viewmodel.AppDataState
import kotlin.math.roundToInt

@Composable
fun AdminAnalyticsTab(
    state: AppDataState,
    modifier: Modifier = Modifier
) {
    val pv = PvTheme.colors
    val palette = listOf(pv.accentCyan, pv.accentPurple, pv.accentMagenta, pv.accentTeal, pv.warning)

    val deptPerf = remember(state, pv) {
        state.departments.mapIndexed { idx, d ->
            ChartBarEntry(d.code, state.departmentPerformance(d.id), color = palette[idx % palette.size])
        }
    }
    val deptAtt = remember(state, pv) {
        state.departments.mapIndexed { idx, d ->
            ChartBarEntry(d.code, state.departmentAttendance(d.id), color = palette[(idx + 2) % palette.size])
        }
    }
    val subjectBars = remember(state, pv) {
        state.subjects.take(6).mapIndexed { idx, s ->
            ChartBarEntry(s.code.takeLast(3), state.subjectAverage(s.id), color = palette[idx % palette.size])
        }
    }
    val topStudents = remember(state) {
        state.students.map { it to state.studentOverallScore(it.id) }
            .sortedByDescending { it.second }
            .take(5)
    }

    val passCount = remember(state) {
        state.marks.count { it.status == "Pass" }
    }
    val passPct = if (state.marks.isNotEmpty()) (passCount.toFloat() / state.marks.size) * 100f else 0f

    val eligibleCount = remember(state) {
        state.students.count { state.studentOverallScore(it.id) >= 60f && state.studentAttendancePct(it.id) >= 75f }
    }
    val appliedCount = remember(state) {
        state.placements.flatMap { it.appliedIds() }.toSet().size
    }
    val selectedCount = remember(state) {
        state.placements.flatMap { it.selectedIds() }.toSet().size
    }
    val totalStudents = state.students.size.coerceAtLeast(1)

    LazyColumn(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            SectionHeader(title = "Academic Analytics Center", subtitle = "Pass ratio, department benchmarks & rankings")
        }
        item {
            GlassCard3D(modifier = Modifier.fillMaxWidth(), accentBorder = pv.accentCyan.copy(alpha = 0.4f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        ProgressRing3D(progress = passPct / 100f, size = 86.dp, accentColor = pv.success, secondaryColor = pv.accentCyan)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text("Pass Rate", style = MaterialTheme.typography.titleSmall)
                        Text("$passCount / ${state.marks.size} entries", style = MaterialTheme.typography.labelSmall, color = pv.textMuted)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        ProgressRing3D(progress = state.overallAvgAttendance() / 100f, size = 86.dp, accentColor = pv.accentPurple, secondaryColor = pv.accentMagenta)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text("Attendance", style = MaterialTheme.typography.titleSmall)
                        Text("${state.lowAttendanceStudents().size} at risk", style = MaterialTheme.typography.labelSmall, color = pv.warning)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        ProgressRing3D(progress = state.placementRate() / 100f, size = 86.dp, accentColor = pv.accentMagenta, secondaryColor = pv.warning)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text("Placement", style = MaterialTheme.typography.titleSmall)
                        Text("$selectedCount offers", style = MaterialTheme.typography.labelSmall, color = pv.success)
                    }
                }
            }
        }

        item { SectionHeader(title = "Department Performance (3D)", subtitle = "Overall academic score comparison") }
        item {
            GlassCard3D(modifier = Modifier.fillMaxWidth()) {
                BarChart3D(entries = deptPerf, height = 190.dp)
            }
        }

        item { SectionHeader(title = "Department Attendance Trends", subtitle = "Working days present percentage") }
        item {
            GlassCard3D(modifier = Modifier.fillMaxWidth()) {
                TrendLineChart3D(
                    labels = deptAtt.map { it.label },
                    values = deptAtt.map { it.value },
                    lineColor = pv.accentCyan,
                    secondaryColor = pv.accentPurple,
                    height = 165.dp
                )
            }
        }

        item { SectionHeader(title = "Core Subject Averages", subtitle = "BCA Semester 3 performance profile") }
        item {
            GlassCard3D(modifier = Modifier.fillMaxWidth()) {
                BarChart3D(entries = subjectBars, height = 185.dp)
            }
        }

        item { SectionHeader(title = "Placement Funnel", subtitle = "Conversion from eligibility to offer selection") }
        item {
            GlassCard3D(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(16.dp)) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    HorizontalMeter3D("Total Students", "${state.students.size}", 1f, pv.info)
                    HorizontalMeter3D("Eligible Students", "$eligibleCount", eligibleCount.toFloat() / totalStudents, pv.accentCyan)
                    HorizontalMeter3D("Applied to Drives", "$appliedCount", appliedCount.toFloat() / totalStudents, pv.accentPurple)
                    HorizontalMeter3D("Selected / Offers", "$selectedCount", selectedCount.toFloat() / totalStudents, pv.success)
                }
            }
        }

        item { SectionHeader(title = "Top Student Leaderboard", subtitle = "Highest overall scores across campus") }
        item {
            GlassCard3D(modifier = Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    topStudents.forEachIndexed { idx, (student, score) ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                IconOrb3D(
                                    icon = if (idx == 0) Icons.Rounded.EmojiEvents else Icons.Rounded.TrendingUp,
                                    color = if (idx == 0) pv.warning else pv.accentCyan,
                                    size = 38.dp,
                                    iconSize = 19.dp
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text("#${idx + 1}  ${student.name}", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                                    Text("${student.registerNo} • ${state.departmentName(student.departmentId)}", style = MaterialTheme.typography.labelSmall, color = pv.textMuted)
                                }
                            }
                            StatusBadge(
                                text = "${score.roundToInt()}%",
                                color = if (score >= 80f) pv.success else pv.accentCyan
                            )
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}
