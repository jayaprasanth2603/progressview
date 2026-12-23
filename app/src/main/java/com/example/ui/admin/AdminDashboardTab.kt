package com.example.ui.admin

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountTree
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.Book
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material.icons.rounded.Work
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.components.BarChart3D
import com.example.ui.components.ChartBarEntry
import com.example.ui.components.GlassCard3D
import com.example.ui.components.HorizontalMeter3D
import com.example.ui.components.IconOrb3D
import com.example.ui.components.ProgressRing3D
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatCard3D
import com.example.ui.components.StatusBadge
import com.example.ui.theme.DeepIndigoSurface
import com.example.ui.theme.PvTheme
import com.example.viewmodel.AppDataState
import kotlin.math.roundToInt

@Composable
fun AdminDashboardTab(
    state: AppDataState,
    adminName: String,
    onNavigateManage: () -> Unit,
    onNavigateAnalytics: () -> Unit,
    onNavigateReports: () -> Unit,
    onOpenNotifications: () -> Unit,
    onNotifyAtRiskStudent: (String, String, Int) -> Unit,
    onNotifyAllAtRisk: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val pv = PvTheme.colors
    var selectedDeptId by remember { mutableStateOf<Int?>(null) }

    val filteredStudents = remember(state.students, selectedDeptId) {
        if (selectedDeptId == null) state.students
        else state.students.filter { it.departmentId == selectedDeptId }
    }
    val avgAtt = remember(state, selectedDeptId) {
        val id = selectedDeptId
        if (id == null) state.overallAvgAttendance() else state.departmentAttendance(id)
    }
    val avgPerf = remember(state, selectedDeptId) {
        val id = selectedDeptId
        if (id == null) state.overallAvgPerformance() else state.departmentPerformance(id)
    }
    val placementRate = remember(state) { state.placementRate() }
    val lowAtt = remember(state, selectedDeptId) {
        state.lowAttendanceStudents(75f).filter { selectedDeptId == null || it.first.departmentId == selectedDeptId }
    }
    val activeUsers = remember(state) { state.users.count { it.isActive } }

    val readyHighCount = remember(state, filteredStudents) {
        filteredStudents.count { state.studentOverallScore(it.id) >= 80f && state.studentAttendancePct(it.id) >= 75f }
    }
    val readyMidCount = remember(state, filteredStudents) {
        filteredStudents.count {
            val s = state.studentOverallScore(it.id)
            s in 65f..79.9f
        }
    }
    val readySupportCount = remember(state, filteredStudents) {
        (filteredStudents.size - readyHighCount - readyMidCount).coerceAtLeast(0)
    }
    val denom = filteredStudents.size.coerceAtLeast(1)

    val deptEntries = remember(state, pv) {
        val colors = listOf(pv.primaryGlow, pv.accentPurple, pv.accentMagenta, pv.accentTeal, pv.accentCyan)
        state.departments.mapIndexed { idx, d ->
            val perf = state.departmentPerformance(d.id)
            ChartBarEntry(label = d.code, value = perf, color = colors[idx % colors.size])
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Hero Banner
        item {
            GlassCard3D(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(156.dp),
                contentPadding = PaddingValues(0.dp),
                accentBorder = pv.primaryGlow.copy(alpha = 0.55f),
                strong = true
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    Image(
                        painter = painterResource(id = R.drawable.img_admin_banner),
                        contentDescription = "Admin Command Center 3D Banner",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .alpha(if (pv.isDark) 0.72f else 0.42f)
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.horizontalGradient(
                                    listOf(DeepIndigoSurface.copy(alpha = 0.94f), DeepIndigoSurface.copy(alpha = 0.68f), Color(0x22070B1E))
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(18.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            StatusBadge(text = "ADMIN CONTROL CENTER", color = pv.accentCyan, icon = Icons.Rounded.Shield)
                            Surface(
                                onClick = onOpenNotifications,
                                shape = RoundedCornerShape(12.dp),
                                color = Color(0x55000000),
                                modifier = Modifier.size(48.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Notifications,
                                    contentDescription = "Notifications",
                                    tint = Color.White,
                                    modifier = Modifier.padding(14.dp).size(20.dp)
                                )
                            }
                        }
                        Column {
                            Text("Welcome back,", style = MaterialTheme.typography.bodySmall, color = Color(0xCCDDE8FF))
                            Text(
                                text = adminName,
                                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                                color = Color.White
                            )
                            Text(
                                text = "Live Relational Analytics • Role-Based Security",
                                style = MaterialTheme.typography.labelSmall,
                                color = pv.accentCyan
                            )
                        }
                    }
                }
            }
        }

        // Branch Filter Pills + Enroll Shortcut
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                BranchFilterChip(
                    label = "All Branches",
                    selected = selectedDeptId == null,
                    onClick = { selectedDeptId = null }
                )
                state.departments.forEach { dept ->
                    BranchFilterChip(
                        label = dept.code,
                        selected = selectedDeptId == dept.id,
                        onClick = { selectedDeptId = dept.id }
                    )
                }
            }
        }

        item {
            Button(
                onClick = onNavigateManage,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = pv.primaryGlow),
                modifier = Modifier.fillMaxWidth().height(48.dp)
            ) {
                Icon(Icons.Rounded.PersonAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Enroll Student / Manage Faculty & Drives", color = Color.White, fontWeight = FontWeight.Bold)
            }
        }

        // KPI Grid
        item {
            SectionHeader(
                title = "Institutional Overview",
                subtitle = if (selectedDeptId == null) "All departments" else "Filtered by ${state.departmentName(selectedDeptId ?: 0)}"
            )
        }
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StatCard3D(
                    title = "Total Students",
                    targetValue = filteredStudents.size,
                    subtitle = "${state.departments.size} Departments",
                    icon = Icons.Rounded.Groups,
                    accentColor = pv.accentCyan,
                    modifier = Modifier.weight(1f),
                    onClick = onNavigateManage
                )
                StatCard3D(
                    title = "Avg Attendance",
                    targetValue = avgAtt.roundToInt(),
                    suffix = "%",
                    subtitle = "${lowAtt.size} below 75%",
                    icon = Icons.Rounded.CheckCircle,
                    accentColor = if (avgAtt >= 75f) pv.success else pv.warning,
                    progress = avgAtt / 100f,
                    modifier = Modifier.weight(1f),
                    onClick = onNavigateAnalytics
                )
            }
        }
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StatCard3D(
                    title = "Academic Perf.",
                    targetValue = avgPerf.roundToInt(),
                    suffix = "%",
                    subtitle = "All Semesters",
                    icon = Icons.Rounded.TrendingUp,
                    accentColor = pv.accentPurple,
                    progress = avgPerf / 100f,
                    modifier = Modifier.weight(1f),
                    onClick = onNavigateAnalytics
                )
                StatCard3D(
                    title = "Placement Rate",
                    targetValue = placementRate.roundToInt(),
                    suffix = "%",
                    subtitle = "${state.placements.size} Active Drives",
                    icon = Icons.Rounded.Work,
                    accentColor = pv.accentMagenta,
                    progress = placementRate / 100f,
                    modifier = Modifier.weight(1f),
                    onClick = onNavigateManage
                )
            }
        }
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StatCard3D(
                    title = "Faculty",
                    targetValue = state.teachers.size,
                    subtitle = "Assigned",
                    icon = Icons.Rounded.Badge,
                    accentColor = pv.accentTeal,
                    modifier = Modifier.weight(1f),
                    onClick = onNavigateManage
                )
                StatCard3D(
                    title = "Departments",
                    targetValue = state.departments.size,
                    subtitle = "Programs",
                    icon = Icons.Rounded.AccountTree,
                    accentColor = pv.info,
                    modifier = Modifier.weight(1f),
                    onClick = onNavigateManage
                )
            }
        }
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StatCard3D(
                    title = "Subjects",
                    targetValue = state.subjects.size,
                    subtitle = "Active Courses",
                    icon = Icons.Rounded.Book,
                    accentColor = pv.warning,
                    modifier = Modifier.weight(1f),
                    onClick = onNavigateManage
                )
                StatCard3D(
                    title = "Active Users",
                    targetValue = activeUsers,
                    subtitle = "${state.auditLogs.size} Audit Events",
                    icon = Icons.Rounded.Person,
                    accentColor = pv.success,
                    modifier = Modifier.weight(1f),
                    onClick = onNavigateReports
                )
            }
        }

        // Placement Readiness Snapshot Ring Card
        item {
            SectionHeader(title = "Placement Readiness Snapshot", subtitle = "Student cohort tier distribution")
        }
        item {
            GlassCard3D(modifier = Modifier.fillMaxWidth(), accentBorder = pv.accentMagenta.copy(alpha = 0.42f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    ProgressRing3D(
                        progress = placementRate / 100f,
                        size = 96.dp,
                        strokeWidth = 10.dp,
                        accentColor = pv.accentMagenta,
                        secondaryColor = pv.primaryGlow
                    )
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        HorizontalMeter3D(
                            label = "Ready (80%+ & 75% Att)",
                            valueText = "$readyHighCount",
                            progress = readyHighCount.toFloat() / denom,
                            color = pv.success
                        )
                        HorizontalMeter3D(
                            label = "Developing (65–79%)",
                            valueText = "$readyMidCount",
                            progress = readyMidCount.toFloat() / denom,
                            color = pv.warning
                        )
                        HorizontalMeter3D(
                            label = "Needs Mentoring",
                            valueText = "$readySupportCount",
                            progress = readySupportCount.toFloat() / denom,
                            color = pv.danger
                        )
                    }
                }
            }
        }

        // Dept 3D Bar Chart
        item {
            SectionHeader(
                title = "Department Performance",
                subtitle = "Average overall academic score",
                actionLabel = "Full Analytics",
                onAction = onNavigateAnalytics
            )
        }
        item {
            GlassCard3D(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(16.dp)) {
                BarChart3D(entries = deptEntries, height = 195.dp)
            }
        }

        // Early Warning Attendance Watch with Notify & Notify All
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                SectionHeader(
                    title = "Early Warning Watch",
                    subtitle = "${lowAtt.size} students below 75% threshold",
                    modifier = Modifier.weight(1f)
                )
                if (lowAtt.isNotEmpty()) {
                    TextButton(onClick = { onNotifyAllAtRisk(lowAtt.size) }) {
                        Icon(Icons.Rounded.NotificationsActive, contentDescription = null, tint = pv.danger, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Notify All", color = pv.danger, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
        if (lowAtt.isEmpty()) {
            item {
                GlassCard3D(modifier = Modifier.fillMaxWidth(), accentBorder = pv.success.copy(alpha = 0.45f)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        IconOrb3D(Icons.Rounded.CheckCircle, pv.success, size = 40.dp, iconSize = 20.dp)
                        Text("All students meet minimum attendance requirements!", style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        } else {
            item {
                GlassCard3D(modifier = Modifier.fillMaxWidth(), accentBorder = pv.danger.copy(alpha = 0.45f)) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        lowAtt.take(5).forEach { (student, pct) ->
                            val pctInt = if (pct.isFinite()) pct.roundToInt() else 0
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                    IconOrb3D(Icons.Rounded.Warning, pv.danger, size = 36.dp, iconSize = 18.dp)
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column {
                                        Text(student.name, style = MaterialTheme.typography.titleSmall)
                                        Text(
                                            "${student.registerNo} • ${state.departmentName(student.departmentId)} Sem ${student.semester}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = pv.textMuted
                                        )
                                    }
                                }
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    StatusBadge(
                                        text = "$pctInt%",
                                        color = if (pct < 65f) pv.danger else pv.warning
                                    )
                                    Surface(
                                        onClick = { onNotifyAtRiskStudent(student.name, student.registerNo, pctInt) },
                                        shape = RoundedCornerShape(10.dp),
                                        color = pv.danger.copy(alpha = 0.16f),
                                        modifier = Modifier.height(48.dp)
                                    ) {
                                        Box(modifier = Modifier.padding(horizontal = 10.dp), contentAlignment = Alignment.Center) {
                                            Text(
                                                text = "Notify",
                                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                color = pv.danger
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}

@Composable
private fun BranchFilterChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val pv = PvTheme.colors
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = if (selected) pv.primaryGlow else pv.glassSurface,
        modifier = Modifier
            .height(48.dp)
            .border(
                1.dp,
                if (selected) pv.primaryGlow else pv.glassBorder,
                RoundedCornerShape(12.dp)
            )
    ) {
        Box(modifier = Modifier.padding(horizontal = 14.dp), contentAlignment = Alignment.Center) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface
            )
        }
    }
}
