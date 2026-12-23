package com.example.ui.teacher

import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.AttendanceEntity
import com.example.data.local.AttendanceStatus
import com.example.data.local.TeacherEntity
import com.example.ui.components.GlassCard3D
import com.example.ui.components.GlowButton
import com.example.ui.components.SectionHeader
import com.example.ui.theme.PvTheme
import com.example.viewmodel.AppDataState
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun TeacherAttendanceTab(
    state: AppDataState,
    teacher: TeacherEntity?,
    onSaveAttendance: (List<AttendanceEntity>, String) -> Unit,
    modifier: Modifier = Modifier
) {
    val pv = PvTheme.colors
    val today = remember { SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date()) }
    val subjects = remember(state, teacher) {
        if (teacher == null) state.subjects
        else state.subjects.filter { it.teacherId == teacher.id || it.departmentId == teacher.departmentId }.ifEmpty { state.subjects }
    }
    var selectedSubId by remember(subjects) { mutableIntStateOf(subjects.firstOrNull()?.id ?: 0) }
    var selectedPeriod by remember { mutableIntStateOf(1) }
    val selectedSub = subjects.find { it.id == selectedSubId }

    val students = remember(state, selectedSub) {
        if (selectedSub == null) state.students
        else state.students.filter { it.departmentId == selectedSub.departmentId }.ifEmpty { state.students }
    }

    val statusMap = remember(selectedSubId, selectedPeriod) { mutableStateMapOf<Int, String>() }

    Column(modifier = modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            SectionHeader(
                title = "Mark Attendance",
                subtitle = "$today • Select subject & period",
                actionLabel = "All Present",
                onAction = {
                    students.forEach { statusMap[it.id] = AttendanceStatus.PRESENT.name }
                }
            )
            Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                subjects.forEach { sub ->
                    FilterChip(
                        selected = selectedSubId == sub.id,
                        onClick = { selectedSubId = sub.id },
                        label = { Text("${sub.code}") }
                    )
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                Text("Period:", style = MaterialTheme.typography.bodySmall, color = pv.textMuted)
                (1..5).forEach { p ->
                    FilterChip(selected = selectedPeriod == p, onClick = { selectedPeriod = p }, label = { Text("P$p") })
                }
            }
        }

        LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(students, key = { it.id }) { s ->
                val currentStatus = statusMap[s.id] ?: AttendanceStatus.PRESENT.name
                val overallPct = state.studentSubjectAttendancePct(s.id, selectedSubId)
                GlassCard3D(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(s.name, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                            Text(
                                "${s.registerNo} • Subject Att: ${overallPct.roundToInt()}%",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (overallPct < 75f) pv.danger else pv.textMuted
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            AttendanceStatus.entries.forEach { st ->
                                val active = currentStatus == st.name
                                val color = when (st) {
                                    AttendanceStatus.PRESENT -> pv.success
                                    AttendanceStatus.ABSENT -> pv.danger
                                    AttendanceStatus.LATE -> pv.warning
                                }
                                Surface(
                                    onClick = { statusMap[s.id] = st.name },
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (active) color.copy(alpha = 0.25f) else pv.cardInner,
                                    modifier = Modifier
                                        .size(48.dp)
                                        .border(
                                            width = if (active) 1.5.dp else 1.dp,
                                            color = if (active) color else pv.glassBorder,
                                            shape = RoundedCornerShape(10.dp)
                                        )
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = st.shortCode,
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                            color = if (active) color else pv.textMuted
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        Surface(modifier = Modifier.fillMaxWidth(), color = pv.glassSurfaceStrong) {
            Box(modifier = Modifier.padding(16.dp)) {
                GlowButton(
                    text = "Save Attendance (${students.size} Students)",
                    icon = Icons.Rounded.Save,
                    onClick = {
                        val batch = students.map { s ->
                            AttendanceEntity(
                                studentId = s.id,
                                subjectId = selectedSubId,
                                date = today,
                                period = selectedPeriod,
                                status = statusMap[s.id] ?: AttendanceStatus.PRESENT.name
                            )
                        }
                        onSaveAttendance(batch, "${selectedSub?.code ?: "SUB"} P$selectedPeriod")
                    },
                    testTag = "save_attendance_button",
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}
