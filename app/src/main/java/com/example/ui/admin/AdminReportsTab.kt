package com.example.ui.admin

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Assessment
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.TableChart
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.components.GlassCard3D
import com.example.ui.components.IconOrb3D
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusBadge
import com.example.ui.theme.PvTheme
import com.example.viewmodel.AppDataState
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

private data class ReportSpec(
    val title: String,
    val subtitle: String,
    val headers: List<String>,
    val rows: List<List<String>>
)

@Composable
fun AdminReportsTab(
    state: AppDataState,
    onExport: (title: String, subtitle: String, headers: List<String>, rows: List<List<String>>, asPdf: Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val pv = PvTheme.colors
    val dateFmt = remember { SimpleDateFormat("dd MMM HH:mm", Locale.US) }

    val reports = remember(state) {
        listOf(
            ReportSpec(
                title = "Student Academic Report",
                subtitle = "${state.students.size} students enrolled",
                headers = listOf("Reg No", "Name", "Dept", "Sem", "Att %", "Score %"),
                rows = state.students.map { s ->
                    listOf(
                        s.registerNo,
                        s.name,
                        state.departmentName(s.departmentId),
                        s.semester.toString(),
                        "${state.studentAttendancePct(s.id).roundToInt()}%",
                        "${state.studentOverallScore(s.id).roundToInt()}%"
                    )
                }
            ),
            ReportSpec(
                title = "Attendance Compliance Report",
                subtitle = "${state.lowAttendanceStudents().size} below 75% minimum",
                headers = listOf("Reg No", "Name", "Dept", "Att %", "Status"),
                rows = state.students.map { s ->
                    val pct = state.studentAttendancePct(s.id)
                    listOf(
                        s.registerNo,
                        s.name,
                        state.departmentName(s.departmentId),
                        "${pct.roundToInt()}%",
                        when {
                            pct >= 85f -> "Excellent"
                            pct >= 75f -> "Good"
                            pct >= 65f -> "Warning"
                            else -> "Critical"
                        }
                    )
                }
            ),
            ReportSpec(
                title = "Marks & Internal Report",
                subtitle = "${state.marks.size} subject mark records",
                headers = listOf("Student", "Subject", "Int1", "Int2", "Univ", "Grade"),
                rows = state.marks.map { m ->
                    listOf(
                        state.studentById(m.studentId)?.name ?: "ID ${m.studentId}",
                        state.subjectById(m.subjectId)?.code ?: "Sub ${m.subjectId}",
                        "${m.internal1}/25",
                        "${m.internal2}/25",
                        "${m.universityExam}/75",
                        m.grade
                    )
                }
            ),
            ReportSpec(
                title = "Placement Status Report",
                subtitle = "${state.placements.size} campus recruitment drives",
                headers = listOf("Company", "Role", "Package", "Applied", "Selected"),
                rows = state.placements.map { p ->
                    listOf(p.companyName, p.roleTitle, p.packageLpa, p.appliedIds().size.toString(), p.selectedIds().size.toString())
                }
            ),
            ReportSpec(
                title = "Department Summary Report",
                subtitle = "${state.departments.size} academic departments",
                headers = listOf("Code", "HOD", "Students", "Avg Att", "Avg Perf"),
                rows = state.departments.map { d ->
                    listOf(
                        d.code,
                        d.hodName,
                        state.students.count { it.departmentId == d.id }.toString(),
                        "${state.departmentAttendance(d.id).roundToInt()}%",
                        "${state.departmentPerformance(d.id).roundToInt()}%"
                    )
                }
            ),
            ReportSpec(
                title = "Achievements Report",
                subtitle = "${state.achievements.size} earned student badges",
                headers = listOf("Student", "Achievement", "Category", "Points", "Date"),
                rows = state.achievements.map { a ->
                    listOf(state.studentById(a.studentId)?.name ?: "Unknown", a.title, a.category, a.points.toString(), a.earnedDate)
                }
            )
        )
    }

    LazyColumn(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeader(title = "Reports Center", subtitle = "Generate & share real PDF or CSV exports")
        }
        items(reports) { rep ->
            GlassCard3D(modifier = Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconOrb3D(Icons.Rounded.Assessment, pv.accentCyan, size = 42.dp, iconSize = 20.dp)
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(rep.title, style = MaterialTheme.typography.titleMedium)
                            Text(rep.subtitle, style = MaterialTheme.typography.bodySmall, color = pv.textMuted)
                        }
                        StatusBadge("${rep.rows.size} rows", pv.accentPurple)
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = { onExport(rep.title, rep.subtitle, rep.headers, rep.rows, true) },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = pv.accentMagenta.copy(alpha = 0.2f), contentColor = pv.accentMagenta),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("export_pdf_${rep.title.lowercase().replace(" ", "_")}")
                        ) {
                            Icon(Icons.Rounded.PictureAsPdf, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Export PDF", fontWeight = FontWeight.Bold)
                        }
                        OutlinedButton(
                            onClick = { onExport(rep.title, rep.subtitle, rep.headers, rep.rows, false) },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f).height(48.dp)
                        ) {
                            Icon(Icons.Rounded.TableChart, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Export CSV")
                        }
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(6.dp))
            SectionHeader(title = "Security Audit Logs", subtitle = "Chronological history of auth & CRUD operations")
        }
        items(state.auditLogs.take(25), key = { it.id }) { log ->
            val roleColor = when (log.actorRole) {
                "ADMIN" -> pv.accentMagenta
                "TEACHER" -> pv.accentPurple
                "STUDENT" -> pv.accentCyan
                else -> pv.warning
            }
            GlassCard3D(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(12.dp)) {
                Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    IconOrb3D(Icons.Rounded.History, roleColor, size = 34.dp, iconSize = 17.dp)
                    Column(modifier = Modifier.weight(1f)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(log.action, style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold), color = roleColor)
                            Text(dateFmt.format(Date(log.timestamp)), style = MaterialTheme.typography.labelSmall, color = pv.textMuted)
                        }
                        Text("${log.actorName} • ${log.targetEntity}", style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium))
                        Text(log.details, style = MaterialTheme.typography.bodySmall, color = pv.textMuted)
                    }
                }
            }
        }
        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}
