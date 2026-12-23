package com.example.ui.teacher

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoGraph
import androidx.compose.material.icons.rounded.Book
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.FactCheck
import androidx.compose.material.icons.rounded.Grading
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Insights
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material.icons.rounded.Work
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.TeacherEntity
import com.example.ui.components.BarChart3D
import com.example.ui.components.ChartBarEntry
import com.example.ui.components.GlassCard3D
import com.example.ui.components.IconOrb3D
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatCard3D
import com.example.ui.components.StatusBadge
import com.example.ui.shared.DEFAULT_PEER_NOTES
import com.example.ui.theme.PvTheme
import com.example.viewmodel.AppDataState
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TeacherDashboardTab(
    state: AppDataState,
    teacher: TeacherEntity?,
    verifiedNoteIds: Set<String>,
    onToggleVerifyNote: (String, String) -> Unit,
    onGoStudents: () -> Unit,
    onGoAttendance: () -> Unit,
    onGoMarks: () -> Unit,
    onOpenNotifications: () -> Unit,
    modifier: Modifier = Modifier
) {
    val pv = PvTheme.colors
    val assignedSubjects = remember(state, teacher) {
        if (teacher == null) state.subjects.take(4)
        else state.subjects.filter { it.teacherId == teacher.id }.ifEmpty { state.subjects.take(4) }
    }
    val classStudents = remember(state, teacher) {
        if (teacher == null) state.students
        else state.students.filter { it.departmentId == teacher.departmentId }.ifEmpty { state.students }
    }
    val branchCounts = remember(state) {
        state.departments.map { dept ->
            dept.code to state.students.count { it.departmentId == dept.id }
        }.filter { it.second > 0 }
    }
    val todayDayName = remember {
        SimpleDateFormat("EEEE", Locale.US).format(Date()).let { if (it == "Sunday") "Monday" else it }
    }
    val todayClasses = remember(state, teacher, todayDayName) {
        state.timetable.filter {
            it.dayOfWeek.equals(todayDayName, true) && (teacher == null || it.teacherId == teacher.id)
        }.ifEmpty {
            state.timetable.filter { it.dayOfWeek.equals("Monday", true) }.take(3)
        }
    }

    val classAttAvg = remember(state, classStudents) {
        classStudents.map { state.studentAttendancePct(it.id) }
            .average().takeIf { it.isFinite() }?.toFloat() ?: 0f
    }
    val classScoreAvg = remember(state, classStudents) {
        classStudents.map { state.studentOverallScore(it.id) }
            .average().takeIf { it.isFinite() }?.toFloat() ?: 0f
    }

    // Rule-based cohort mentor insights (live DB calculation)
    val insights = remember(state, classStudents, teacher) {
        val list = mutableListOf<Pair<String, Boolean>>()
        val lowAttCount = classStudents.count { state.studentAttendancePct(it.id) < 75f }
        if (lowAttCount > 0) {
            list.add("$lowAttCount student${if (lowAttCount == 1) "" else "s"} in your department have attendance below 75%." to true)
        } else {
            list.add("All assigned students currently meet the 75% attendance requirement." to false)
        }
        val deptSubs = state.subjects.filter { it.departmentId == (teacher?.departmentId ?: it.departmentId) }
        val lowestSub = deptSubs.minByOrNull { state.subjectAverage(it.id) }
        if (lowestSub != null) {
            val avg = state.subjectAverage(lowestSub.id).roundToInt()
            list.add("${lowestSub.name} has the lowest class average ($avg%)." to (avg < 75))
        }
        val topStudent = classStudents.maxByOrNull { state.studentOverallScore(it.id) }
        if (topStudent != null) {
            list.add("${topStudent.name} leads the class with ${state.studentOverallScore(topStudent.id).roundToInt()}% overall score." to false)
        }
        val weakCount = classStudents.count { state.studentOverallScore(it.id) < 65f }
        if (weakCount > 0) {
            list.add("$weakCount student${if (weakCount == 1) "" else "s"} may need extra coaching before model exams." to true)
        }
        list
    }

    val deptSubjects = remember(state, teacher) {
        state.subjects.filter { it.departmentId == (teacher?.departmentId ?: state.departments.firstOrNull()?.id) }.take(6)
    }

    val subjectChart = remember(state, deptSubjects, pv) {
        val colors = listOf(pv.primaryGlow, pv.accentPurple, pv.accentMagenta, pv.accentTeal, pv.accentCyan, pv.warning)
        deptSubjects.mapIndexed { idx, s ->
            ChartBarEntry(s.code.takeLast(3), state.subjectAverage(s.id), color = colors[idx % colors.size])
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
                accentBorder = pv.accentPurple.copy(alpha = 0.55f)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_faculty_avatar),
                        contentDescription = "Faculty Avatar",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(64.dp)
                            .clip(CircleShape)
                            .border(2.dp, pv.accentPurple, CircleShape)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Good Morning, Faculty", style = MaterialTheme.typography.bodySmall, color = pv.accentPurple)
                        Text(
                            text = teacher?.name ?: "Dr. Meena Nair",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                        )
                        Text(
                            text = "${teacher?.designation ?: "Associate Professor"} • ${teacher?.officeRoom ?: "CS-Block 204"}",
                            style = MaterialTheme.typography.labelSmall,
                            color = pv.textMuted
                        )
                    }
                    Surface(
                        onClick = onOpenNotifications,
                        shape = RoundedCornerShape(12.dp),
                        color = pv.cardInner,
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            Icons.Rounded.Notifications,
                            contentDescription = "Notifications",
                            tint = pv.accentPurple,
                            modifier = Modifier.padding(14.dp).size(20.dp)
                        )
                    }
                }
            }
        }

        // Quick Actions 2x2 Grid
        item {
            SectionHeader(title = "Quick Actions", subtitle = "Jump straight into daily faculty workflows")
        }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    TeacherQuickActionTile("Take Attendance", Icons.Rounded.FactCheck, pv.success, Modifier.weight(1f), onGoAttendance)
                    TeacherQuickActionTile("Enter Marks", Icons.Rounded.Grading, pv.primaryGlow, Modifier.weight(1f), onGoMarks)
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    TeacherQuickActionTile("Enter Internals", Icons.Rounded.AutoGraph, pv.accentPurple, Modifier.weight(1f), onGoMarks)
                    TeacherQuickActionTile("Placement Status", Icons.Rounded.Work, pv.accentMagenta, Modifier.weight(1f), onGoStudents)
                }
            }
        }

        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StatCard3D(
                    title = "My Students",
                    targetValue = classStudents.size,
                    subtitle = state.departmentName(teacher?.departmentId ?: 1),
                    icon = Icons.Rounded.Groups,
                    accentColor = pv.accentCyan,
                    modifier = Modifier.weight(1f),
                    onClick = onGoStudents
                )
                StatCard3D(
                    title = "Assigned Subjects",
                    targetValue = assignedSubjects.size,
                    subtitle = "${todayClasses.size} Classes Today",
                    icon = Icons.Rounded.Book,
                    accentColor = pv.accentPurple,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StatCard3D(
                    title = "Class Attendance",
                    targetValue = classAttAvg.roundToInt(),
                    suffix = "%",
                    subtitle = "Tap to mark today",
                    icon = Icons.Rounded.CheckCircle,
                    accentColor = pv.success,
                    progress = classAttAvg / 100f,
                    modifier = Modifier.weight(1f),
                    onClick = onGoAttendance
                )
                StatCard3D(
                    title = "Class Avg Score",
                    targetValue = classScoreAvg.roundToInt(),
                    suffix = "%",
                    subtitle = "Tap to edit marks",
                    icon = Icons.Rounded.AutoGraph,
                    accentColor = pv.accentMagenta,
                    progress = classScoreAvg / 100f,
                    modifier = Modifier.weight(1f),
                    onClick = onGoMarks
                )
            }
        }

        // Students by Branch chips
        if (branchCounts.isNotEmpty()) {
            item {
                GlassCard3D(modifier = Modifier.fillMaxWidth()) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Students by Branch", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            branchCounts.forEachIndexed { idx, (code, count) ->
                                val chipColor = listOf(pv.primaryGlow, pv.accentCyan, pv.accentPurple, pv.accentTeal, pv.accentMagenta)[idx % 5]
                                StatusBadge("$code: $count", chipColor)
                            }
                        }
                    }
                }
            }
        }

        // Cohort Mentor Insights
        item {
            SectionHeader(title = "Cohort Mentor Insights", subtitle = "Live rule-based calculations from database")
        }
        item {
            GlassCard3D(modifier = Modifier.fillMaxWidth(), accentBorder = pv.accentCyan.copy(alpha = 0.45f)) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    insights.forEach { (msg, warn) ->
                        Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            IconOrb3D(
                                icon = if (warn) Icons.Rounded.Warning else Icons.Rounded.Insights,
                                color = if (warn) pv.warning else pv.accentCyan,
                                size = 34.dp,
                                iconSize = 17.dp
                            )
                            Text(
                                text = msg,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }

        // Subject-wise Performance & Backlogs
        item {
            SectionHeader(title = "Subject Averages & Backlogs", subtitle = "Overall marks across department subjects")
        }
        item {
            GlassCard3D(modifier = Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    BarChart3D(entries = subjectChart, height = 180.dp)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        deptSubjects.forEach { sub ->
                            val backlogs = state.marks.count { it.subjectId == sub.id && it.overallPercentage < 40f }
                            StatusBadge(
                                text = if (backlogs == 0) "${sub.code}: 0 Backlogs" else "${sub.code}: $backlogs Backlog${if (backlogs == 1) "" else "s"}",
                                color = if (backlogs == 0) pv.success else pv.danger
                            )
                        }
                    }
                }
            }
        }

        // Peer Hub Notes Verification Queue (synced live with Student Lounge!)
        item {
            SectionHeader(
                title = "Peer Hub Verification Queue",
                subtitle = "Verify student notes to badge them in the Student Lounge"
            )
        }
        item {
            GlassCard3D(modifier = Modifier.fillMaxWidth(), accentBorder = pv.primaryGlow.copy(alpha = 0.4f)) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    DEFAULT_PEER_NOTES.forEach { note ->
                        val verified = verifiedNoteIds.contains(note.id)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(pv.cardInner)
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(Icons.Rounded.Description, contentDescription = null, tint = pv.accentPurple, modifier = Modifier.size(20.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(note.title, style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold), maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text("${note.subjectCode} • by ${note.author}", style = MaterialTheme.typography.labelSmall, color = pv.textMuted)
                            }
                            Surface(
                                onClick = { onToggleVerifyNote(note.id, note.title) },
                                shape = RoundedCornerShape(10.dp),
                                color = if (verified) pv.success.copy(alpha = 0.18f) else pv.primaryGlow,
                                modifier = Modifier.height(48.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    if (verified) Icon(Icons.Rounded.Verified, contentDescription = null, tint = pv.success, modifier = Modifier.size(15.dp))
                                    Text(
                                        text = if (verified) "Verified" else "Verify",
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                        color = if (verified) pv.success else Color.White
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        item {
            SectionHeader(title = "Teaching Schedule ($todayDayName)", subtitle = "Your upcoming periods")
        }
        items(todayClasses, key = { it.id }) { slot ->
            val sub = state.subjectById(slot.subjectId)
            GlassCard3D(modifier = Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                    IconOrb3D(Icons.Rounded.Schedule, pv.accentPurple, size = 42.dp, iconSize = 20.dp)
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(sub?.name ?: "Subject", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                        Text("Period ${slot.period} • ${slot.startTime} - ${slot.endTime} • ${slot.room}", style = MaterialTheme.typography.bodySmall, color = pv.textMuted)
                    }
                    StatusBadge("Sem ${slot.semester} ${slot.section}", pv.accentCyan)
                }
            }
        }
        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}

@Composable
private fun TeacherQuickActionTile(
    label: String,
    icon: ImageVector,
    color: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val pv = PvTheme.colors
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = color.copy(alpha = if (pv.isDark) 0.16f else 0.10f),
        modifier = modifier
            .height(58.dp)
            .border(1.dp, color.copy(alpha = 0.42f), RoundedCornerShape(14.dp))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(color.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = label, tint = color, modifier = Modifier.size(18.dp))
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
