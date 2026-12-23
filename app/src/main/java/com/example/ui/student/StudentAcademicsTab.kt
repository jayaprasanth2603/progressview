package com.example.ui.student

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Book
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.StudentEntity
import com.example.data.local.SubjectEntity
import com.example.ui.components.BarChart3D
import com.example.ui.components.ChartBarEntry
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.GlassCard3D
import com.example.ui.components.HorizontalMeter3D
import com.example.ui.components.IconOrb3D
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusBadge
import com.example.ui.components.TrendLineChart3D
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.PvTheme
import com.example.viewmodel.AppDataState
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

private enum class AcademicSubTab(val label: String) {
    MARKS("Marks"),
    SUBJECTS("Subjects"),
    TIMETABLE("Timetable"),
    ANALYTICS("Analytics")
}

@Composable
fun StudentAcademicsTab(
    state: AppDataState,
    student: StudentEntity?,
    modifier: Modifier = Modifier
) {
    val pv = PvTheme.colors
    val sid = student?.id ?: state.students.firstOrNull()?.id ?: 0
    val deptId = student?.departmentId ?: state.departments.firstOrNull()?.id ?: 1
    var subTab by remember { mutableStateOf(AcademicSubTab.MARKS) }
    var selectedSubject by remember { mutableStateOf<SubjectEntity?>(null) }

    val days = listOf("Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday")
    val todayDay = remember {
        SimpleDateFormat("EEEE", Locale.US).format(Date()).let { if (it in days) it else "Monday" }
    }
    var selectedDay by remember { mutableStateOf(todayDay) }

    val myMarks = remember(state, sid) { state.marks.filter { it.studentId == sid } }
    val mySubjects = remember(state, deptId) {
        state.subjects.filter { it.departmentId == deptId }.ifEmpty { state.subjects.take(6) }
    }
    val daySlots = remember(state, selectedDay, deptId) {
        state.timetable.filter { it.dayOfWeek == selectedDay && it.departmentId == deptId }
            .ifEmpty { state.timetable.filter { it.dayOfWeek == selectedDay } }
            .sortedBy { it.period }
    }

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            AcademicSubTab.entries.forEach { tab ->
                FilterChip(
                    selected = subTab == tab,
                    onClick = { subTab = tab },
                    label = { Text(tab.label) }
                )
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            when (subTab) {
                AcademicSubTab.MARKS -> {
                    item { SectionHeader(title = "Marks & Internal Scores", subtitle = "Semester ${student?.semester ?: 3} detailed breakdown") }
                    if (myMarks.isEmpty()) {
                        item { EmptyStateCard("No marks published yet", "Marks will appear once your faculty enters them.") }
                    } else {
                        items(myMarks, key = { it.id }) { m ->
                            val sub = state.subjectById(m.subjectId)
                            GlassCard3D(modifier = Modifier.fillMaxWidth()) {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(sub?.name ?: "Subject", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                                            Text("${sub?.code ?: ""} • Credits: ${sub?.credits ?: 4}", style = MaterialTheme.typography.labelSmall, color = pv.textMuted)
                                        }
                                        StatusBadge(
                                            text = "${m.overallPercentage.roundToInt()}% • ${m.grade}",
                                            color = if (m.status == "Pass") pv.success else pv.danger
                                        )
                                    }
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        MiniScore("Int 1", "${m.internal1}/25")
                                        MiniScore("Int 2", "${m.internal2}/25")
                                        MiniScore("Model", "${m.modelExam}/75")
                                        MiniScore("Univ", "${m.universityExam}/75")
                                        MiniScore("Assign", "${m.assignment}/10")
                                    }
                                }
                            }
                        }
                    }
                }

                AcademicSubTab.SUBJECTS -> {
                    item { SectionHeader(title = "Enrolled Subjects", subtitle = "Tap any card for detailed 3D breakdown") }
                    items(mySubjects, key = { it.id }) { sub ->
                        val mark = myMarks.find { it.subjectId == sub.id }
                        val att = state.studentSubjectAttendancePct(sid, sub.id)
                        GlassCard3D(modifier = Modifier.fillMaxWidth(), onClick = { selectedSubject = sub }) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                                IconOrb3D(Icons.Rounded.Book, pv.accentPurple, size = 46.dp, iconSize = 22.dp)
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(sub.name, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                                    Text("${sub.code} • ${state.teacherName(sub.teacherId)}", style = MaterialTheme.typography.bodySmall, color = pv.textMuted)
                                    Spacer(modifier = Modifier.height(5.dp))
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        StatusBadge("${sub.credits} Credits", pv.info)
                                        StatusBadge("Att ${att.roundToInt()}%", if (att >= 75f) pv.success else pv.danger)
                                        mark?.let { StatusBadge("Grade ${it.grade}", pv.accentCyan) }
                                    }
                                }
                            }
                        }
                    }
                }

                AcademicSubTab.TIMETABLE -> {
                    item {
                        SectionHeader(title = "Weekly Timetable", subtitle = "Highlighting active day: $todayDay")
                    }
                    item {
                        Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            days.forEach { d ->
                                FilterChip(
                                    selected = selectedDay == d,
                                    onClick = { selectedDay = d },
                                    label = { Text(d.take(3)) }
                                )
                            }
                        }
                    }
                    if (daySlots.isEmpty()) {
                        item { EmptyStateCard("No classes scheduled", "Enjoy your free day!") }
                    } else {
                        items(daySlots, key = { it.id }) { slot ->
                            val sub = state.subjectById(slot.subjectId)
                            val isCurrent = selectedDay == todayDay && slot.period == 2
                            GlassCard3D(
                                modifier = Modifier.fillMaxWidth(),
                                accentBorder = if (isCurrent) pv.accentCyan else null
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                                    IconOrb3D(Icons.Rounded.Schedule, if (isCurrent) pv.accentCyan else pv.accentPurple, size = 44.dp, iconSize = 20.dp)
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(sub?.name ?: "Class", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                                        Text("${state.teacherName(slot.teacherId)} • ${slot.room}", style = MaterialTheme.typography.bodySmall, color = pv.textMuted)
                                        Text("Period ${slot.period} • ${slot.startTime} - ${slot.endTime}", style = MaterialTheme.typography.labelSmall, color = pv.accentCyan)
                                    }
                                    if (isCurrent) StatusBadge("CURRENT", pv.success)
                                }
                            }
                        }
                    }
                }

                AcademicSubTab.ANALYTICS -> {
                    val colors = listOf(pv.accentCyan, pv.accentPurple, pv.accentMagenta, pv.accentTeal, pv.info, pv.warning)
                    val entries = myMarks.take(6).mapIndexed { i, m ->
                        ChartBarEntry(state.subjectById(m.subjectId)?.code?.takeLast(3) ?: "S$i", m.overallPercentage, color = colors[i % colors.size])
                    }
                    item { SectionHeader(title = "Academic Analytics", subtitle = "Subject-wise marks & semester progression") }
                    item {
                        GlassCard3D(modifier = Modifier.fillMaxWidth()) {
                            BarChart3D(entries = entries, height = 195.dp)
                        }
                    }
                    item { SectionHeader(title = "Semester Trend", subtitle = "Historical progress curve") }
                    item {
                        GlassCard3D(modifier = Modifier.fillMaxWidth()) {
                            TrendLineChart3D(
                                labels = listOf("Sem 1", "Sem 2", "Int 1", "Int 2", "Model"),
                                values = listOf(74f, 79f, state.studentInternalAvg(sid) - 3f, state.studentInternalAvg(sid), state.studentOverallScore(sid)),
                                lineColor = pv.accentPurple,
                                secondaryColor = pv.accentCyan,
                                height = 170.dp
                            )
                        }
                    }
                }
            }
            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }

    selectedSubject?.let { sub ->
        val mark = myMarks.find { it.subjectId == sub.id }
        val att = state.studentSubjectAttendancePct(sid, sub.id)
        AlertDialog(
            onDismissRequest = { selectedSubject = null },
            title = { Text("${sub.code} — ${sub.name}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Faculty: ${state.teacherName(sub.teacherId)}\nCredits: ${sub.credits} • Min Attendance: ${sub.minAttendancePct}%", style = MaterialTheme.typography.bodySmall)
                    HorizontalMeter3D("Attendance", "${att.roundToInt()}%", att / 100f, if (att >= 75f) pv.success else pv.danger)
                    mark?.let {
                        HorizontalMeter3D("Internal Score", "${it.internalPercentage.roundToInt()}%", it.internalPercentage / 100f, pv.accentPurple)
                        HorizontalMeter3D("Overall Score", "${it.overallPercentage.roundToInt()}% (${it.grade})", it.overallPercentage / 100f, pv.accentCyan)
                        Text("Practical: ${it.practical}/50 • Project: ${it.project}/50", style = MaterialTheme.typography.bodySmall, color = pv.textMuted)
                    }
                }
            },
            confirmButton = { TextButton(onClick = { selectedSubject = null }) { Text("Close") } }
        )
    }
}

@Composable
private fun MiniScore(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMonoFontFamily, fontWeight = FontWeight.Bold))
        Text(label, style = MaterialTheme.typography.labelSmall, color = PvTheme.colors.textMuted)
    }
}
