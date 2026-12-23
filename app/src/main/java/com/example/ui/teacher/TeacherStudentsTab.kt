package com.example.ui.teacher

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
import androidx.compose.material.icons.rounded.School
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
import com.example.data.local.TeacherEntity
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.GlassCard3D
import com.example.ui.components.HorizontalMeter3D
import com.example.ui.components.IconOrb3D
import com.example.ui.components.PvSearchBar
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusBadge
import com.example.ui.theme.PvTheme
import com.example.viewmodel.AppDataState
import kotlin.math.roundToInt

@Composable
fun TeacherStudentsTab(
    state: AppDataState,
    teacher: TeacherEntity?,
    modifier: Modifier = Modifier
) {
    val pv = PvTheme.colors
    var search by remember { mutableStateOf("") }
    var filterMode by remember { mutableStateOf("ALL") } // ALL, LOW_ATT, TOP, ATTENTION
    var selectedStudent by remember { mutableStateOf<StudentEntity?>(null) }

    val baseStudents = remember(state, teacher) {
        if (teacher == null) state.students
        else state.students.filter { it.departmentId == teacher.departmentId }.ifEmpty { state.students }
    }

    val filtered = remember(baseStudents, state, search, filterMode) {
        baseStudents.filter { s ->
            val matchText = search.isBlank() || s.name.contains(search, true) || s.registerNo.contains(search, true)
            val att = state.studentAttendancePct(s.id)
            val score = state.studentOverallScore(s.id)
            val matchFilter = when (filterMode) {
                "LOW_ATT" -> att < 75f
                "TOP" -> score >= 80f
                "ATTENTION" -> score < 68f || att < 75f
                else -> true
            }
            matchText && matchFilter
        }
    }

    Column(modifier = modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            SectionHeader(title = "Student Monitoring", subtitle = "${baseStudents.size} assigned students")
            PvSearchBar(query = search, onQueryChange = { search = it }, placeholder = "Search student name or register no...")
            Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = filterMode == "ALL", onClick = { filterMode = "ALL" }, label = { Text("All") })
                FilterChip(selected = filterMode == "LOW_ATT", onClick = { filterMode = "LOW_ATT" }, label = { Text("Low Attendance") })
                FilterChip(selected = filterMode == "TOP", onClick = { filterMode = "TOP" }, label = { Text("Top Performers") })
                FilterChip(selected = filterMode == "ATTENTION", onClick = { filterMode = "ATTENTION" }, label = { Text("Needs Attention") })
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (filtered.isEmpty()) {
                item { EmptyStateCard("No matching students", "Try changing your filter chip or search term.") }
            } else {
                items(filtered, key = { it.id }) { s ->
                    val att = state.studentAttendancePct(s.id)
                    val score = state.studentOverallScore(s.id)
                    val intAvg = state.studentInternalAvg(s.id)
                    GlassCard3D(modifier = Modifier.fillMaxWidth(), onClick = { selectedStudent = s }) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                            IconOrb3D(
                                Icons.Rounded.School,
                                if (att < 75f) pv.danger else if (score >= 80f) pv.success else pv.accentCyan,
                                size = 44.dp,
                                iconSize = 22.dp
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(s.name, style = MaterialTheme.typography.titleMedium)
                                Text("${s.registerNo} • Sem ${s.semester} Sec ${s.section}", style = MaterialTheme.typography.bodySmall, color = pv.textMuted)
                                Spacer(modifier = Modifier.height(6.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    StatusBadge("Att ${att.roundToInt()}%", if (att >= 75f) pv.success else pv.danger)
                                    StatusBadge("Int ${intAvg.roundToInt()}%", pv.accentPurple)
                                    StatusBadge("Avg ${score.roundToInt()}%", pv.accentCyan)
                                }
                            }
                        }
                    }
                }
            }
            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }

    selectedStudent?.let { s ->
        val sMarks = state.marks.filter { it.studentId == s.id }
        AlertDialog(
            onDismissRequest = { selectedStudent = null },
            title = { Text("${s.name} (${s.registerNo})") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("${state.departmentFullName(s.departmentId)} • Sem ${s.semester}", style = MaterialTheme.typography.bodySmall, color = pv.textMuted)
                    Text("Email: ${s.email}\nPhone: ${s.phone}", style = MaterialTheme.typography.bodySmall)
                    HorizontalMeter3D("Attendance", "${state.studentAttendancePct(s.id).roundToInt()}%", state.studentAttendancePct(s.id) / 100f, pv.accentCyan)
                    HorizontalMeter3D("Internal Avg", "${state.studentInternalAvg(s.id).roundToInt()}%", state.studentInternalAvg(s.id) / 100f, pv.accentPurple)
                    HorizontalMeter3D("Overall Score", "${state.studentOverallScore(s.id).roundToInt()}%", state.studentOverallScore(s.id) / 100f, pv.success)
                    if (sMarks.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("Subject Grades:", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                        sMarks.take(6).forEach { m ->
                            val sub = state.subjectById(m.subjectId)
                            Text("• ${sub?.code ?: "Sub"}: ${m.overallPercentage.roundToInt()}% (Grade ${m.grade})", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { selectedStudent = null }) { Text("Close") } }
        )
    }
}
