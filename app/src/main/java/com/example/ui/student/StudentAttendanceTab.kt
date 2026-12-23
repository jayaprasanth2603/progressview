package com.example.ui.student

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.AttendanceStatus
import com.example.data.local.StudentEntity
import com.example.ui.components.BarChart3D
import com.example.ui.components.ChartBarEntry
import com.example.ui.components.GlassCard3D
import com.example.ui.components.HorizontalMeter3D
import com.example.ui.components.IconOrb3D
import com.example.ui.components.ProgressRing3D
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusBadge
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.PvTheme
import com.example.viewmodel.AppDataState
import kotlin.math.roundToInt

@Composable
fun StudentAttendanceTab(
    state: AppDataState,
    student: StudentEntity?,
    modifier: Modifier = Modifier
) {
    val pv = PvTheme.colors
    val sid = student?.id ?: state.students.firstOrNull()?.id ?: 0
    val deptId = student?.departmentId ?: state.departments.firstOrNull()?.id ?: 1
    val records = remember(state, sid) { state.attendance.filter { it.studentId == sid } }
    val totalWorking = records.size
    val presentCount = records.count { it.status == AttendanceStatus.PRESENT.name || it.status == AttendanceStatus.LATE.name }
    val absentCount = totalWorking - presentCount
    val overallPct = if (totalWorking > 0) (presentCount.toFloat() / totalWorking) * 100f else 0f

    val subjects = remember(state, deptId) {
        state.subjects.filter { it.departmentId == deptId }.ifEmpty { state.subjects.take(6) }
    }
    val subBars = remember(state, subjects, sid, pv) {
        subjects.map { s ->
            val pct = state.studentSubjectAttendancePct(sid, s.id)
            val col = when {
                pct >= 85f -> pv.success
                pct >= 75f -> pv.accentCyan
                pct >= 65f -> pv.warning
                else -> pv.danger
            }
            ChartBarEntry(s.code.takeLast(3), pct, color = col)
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            GlassCard3D(
                modifier = Modifier.fillMaxWidth(),
                strong = true,
                accentBorder = if (overallPct >= 75f) pv.accentCyan.copy(alpha = 0.5f) else pv.danger.copy(alpha = 0.6f)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    ProgressRing3D(
                        progress = overallPct / 100f,
                        size = 108.dp,
                        strokeWidth = 10.dp,
                        accentColor = if (overallPct >= 75f) pv.accentCyan else pv.danger,
                        secondaryColor = if (overallPct >= 75f) pv.accentPurple else pv.warning
                    )
                    Spacer(modifier = Modifier.width(16.dp))
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Overall Attendance", style = MaterialTheme.typography.titleMedium)
                        StatusBadge(
                            text = when {
                                overallPct >= 85f -> "EXCELLENT"
                                overallPct >= 75f -> "GOOD"
                                overallPct >= 65f -> "WARNING"
                                else -> "CRITICAL"
                            },
                            color = when {
                                overallPct >= 85f -> pv.success
                                overallPct >= 75f -> pv.accentCyan
                                overallPct >= 65f -> pv.warning
                                else -> pv.danger
                            }
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                            AttCounter("Present", presentCount, pv.success)
                            AttCounter("Absent", absentCount, pv.danger)
                            AttCounter("Total", totalWorking, pv.info)
                        }
                    }
                }
            }
        }

        if (overallPct < 75f) {
            item {
                GlassCard3D(modifier = Modifier.fillMaxWidth(), accentBorder = pv.danger) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        IconOrb3D(Icons.Rounded.Warning, pv.danger, size = 40.dp, iconSize = 20.dp)
                        Text(
                            "Attendance warning: You are below the 75% mandatory threshold. Attend upcoming sessions to stay eligible for exams.",
                            style = MaterialTheme.typography.bodySmall,
                            color = pv.danger
                        )
                    }
                }
            }
        }

        item { SectionHeader(title = "Subject Attendance Chart", subtitle = "Color-coded compliance levels") }
        item {
            GlassCard3D(modifier = Modifier.fillMaxWidth()) {
                BarChart3D(entries = subBars, height = 190.dp)
            }
        }

        item { SectionHeader(title = "Subject-Wise Breakdown", subtitle = "Minimum required: 75%") }
        items(subjects, key = { it.id }) { sub ->
            val pct = state.studentSubjectAttendancePct(sid, sub.id)
            val color = when {
                pct >= 85f -> pv.success
                pct >= 75f -> pv.accentCyan
                pct >= 65f -> pv.warning
                else -> pv.danger
            }
            val label = when {
                pct >= 85f -> "Excellent"
                pct >= 75f -> "Good"
                pct >= 65f -> "Warning"
                else -> "Critical"
            }
            GlassCard3D(modifier = Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(sub.name, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                            Text("${sub.code} • ${state.teacherName(sub.teacherId)}", style = MaterialTheme.typography.labelSmall, color = pv.textMuted)
                        }
                        StatusBadge(label, color)
                    }
                    HorizontalMeter3D("Attendance", "${pct.roundToInt()}%", pct / 100f, color)
                }
            }
        }
        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}

@Composable
private fun AttCounter(label: String, count: Int, color: androidx.compose.ui.graphics.Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = count.toString(),
            style = MaterialTheme.typography.titleMedium.copy(fontFamily = JetBrainsMonoFontFamily, fontWeight = FontWeight.Bold),
            color = color
        )
        Text(text = label, style = MaterialTheme.typography.labelSmall, color = PvTheme.colors.textMuted)
    }
}
