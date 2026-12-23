package com.example.ui.student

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
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.Work
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.PlacementEntity
import com.example.data.local.StudentEntity
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.GlassCard3D
import com.example.ui.components.GlowButton
import com.example.ui.components.IconOrb3D
import com.example.ui.components.ProgressRing3D
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusBadge
import com.example.ui.theme.PvTheme
import com.example.viewmodel.AppDataState
import kotlin.math.roundToInt

@Composable
fun StudentPlacementTab(
    state: AppDataState,
    student: StudentEntity?,
    prepDone: Set<String>,
    onTogglePrep: (String) -> Unit,
    onToggleApply: (PlacementEntity, Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val pv = PvTheme.colors
    val sid = student?.id ?: state.students.firstOrNull()?.id ?: 0
    val myScore = remember(state, sid) { state.studentOverallScore(sid) }
    val myAtt = remember(state, sid) { state.studentAttendancePct(sid) }
    val myAchievements = remember(state, sid) { state.achievements.filter { it.studentId == sid } }

    var showAchievements by remember { mutableStateOf(false) }

    val prepItems = listOf(
        "resume" to "Resume Builder & ATS Review",
        "aptitude" to "Quantitative & Logical Aptitude",
        "technical" to "Core DSA, Java & SQL Prep",
        "interview" to "Mock HR & Technical Interviews"
    )
    val prepPct = prepDone.count { key -> prepItems.any { it.first == key } }.toFloat() / prepItems.size.coerceAtLeast(1)

    LazyColumn(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = !showAchievements, onClick = { showAchievements = false }, label = { Text("Placement Center") })
                FilterChip(selected = showAchievements, onClick = { showAchievements = true }, label = { Text("Achievements (${myAchievements.size})") })
            }
        }

        if (!showAchievements) {
            item {
                GlassCard3D(modifier = Modifier.fillMaxWidth(), accentBorder = pv.accentMagenta.copy(alpha = 0.5f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        ProgressRing3D(progress = prepPct, size = 78.dp, accentColor = pv.accentMagenta, secondaryColor = pv.accentCyan)
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Placement Readiness", style = MaterialTheme.typography.titleMedium)
                            Text("Score: ${myScore.roundToInt()}% • Att: ${myAtt.roundToInt()}%", style = MaterialTheme.typography.bodySmall, color = pv.textMuted)
                            Spacer(modifier = Modifier.height(4.dp))
                            StatusBadge(
                                "${state.placements.count { it.appliedIds().contains(sid) }} Applied • ${state.placements.count { it.selectedIds().contains(sid) }} Selected",
                                pv.success
                            )
                        }
                    }
                }
            }

            item { SectionHeader(title = "Campus Drives", subtitle = "Apply directly based on live eligibility") }
            if (state.placements.isEmpty()) {
                item { EmptyStateCard("No placement drives yet", "Check back when the placement cell posts new companies.") }
            } else {
                items(state.placements, key = { it.id }) { pl ->
                    val eligible = myScore >= pl.minPctRequired && myAtt >= pl.minAttendanceRequired
                    val applied = pl.appliedIds().contains(sid)
                    val selected = pl.selectedIds().contains(sid)
                    GlassCard3D(
                        modifier = Modifier.fillMaxWidth(),
                        accentBorder = if (selected) pv.success else if (applied) pv.accentCyan else null
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                                IconOrb3D(Icons.Rounded.Work, if (selected) pv.success else pv.accentMagenta, size = 44.dp, iconSize = 21.dp)
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(pl.companyName, style = MaterialTheme.typography.titleMedium)
                                    Text("${pl.roleTitle} • ${pl.packageLpa}", style = MaterialTheme.typography.bodySmall, color = pv.accentCyan)
                                }
                                StatusBadge(
                                    text = when {
                                        selected -> "SELECTED"
                                        applied -> "APPLIED"
                                        eligible -> "ELIGIBLE"
                                        else -> "LOCKED"
                                    },
                                    color = when {
                                        selected -> pv.success
                                        applied -> pv.accentCyan
                                        eligible -> pv.accentPurple
                                        else -> pv.danger
                                    }
                                )
                            }
                            Text(pl.description, style = MaterialTheme.typography.bodySmall, color = pv.textMuted)
                            Text(
                                "Drive: ${pl.driveDate} • Interview: ${pl.interviewDate} • ${pl.location}\nReq: ≥${pl.minPctRequired}% Score & ≥${pl.minAttendanceRequired}% Attendance",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (!selected) {
                                if (applied) {
                                    OutlinedButton(
                                        onClick = { onToggleApply(pl, sid) },
                                        shape = RoundedCornerShape(12.dp),
                                        colors = ButtonDefaults.outlinedButtonColors(contentColor = pv.danger),
                                        modifier = Modifier.fillMaxWidth().height(48.dp)
                                    ) {
                                        Text("Withdraw Application")
                                    }
                                } else {
                                    GlowButton(
                                        text = if (eligible) "Apply Now" else "Not Eligible Yet",
                                        enabled = eligible,
                                        onClick = { onToggleApply(pl, sid) },
                                        testTag = "apply_drive_${pl.id}",
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }
                        }
                    }
                }
            }

            item { SectionHeader(title = "Preparation Checklist", subtitle = "Track your placement readiness milestones") }
            item {
                GlassCard3D(modifier = Modifier.fillMaxWidth()) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        prepItems.forEach { (key, label) ->
                            val checked = prepDone.contains(key)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Checkbox(
                                    checked = checked,
                                    onCheckedChange = { onTogglePrep(key) },
                                    colors = CheckboxDefaults.colors(checkedColor = pv.success)
                                )
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = if (checked) pv.success else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }
        } else {
            item {
                SectionHeader(
                    title = "3D Achievement Gallery",
                    subtitle = "${myAchievements.sumOf { it.points }} total XP earned"
                )
            }
            if (myAchievements.isEmpty()) {
                item { EmptyStateCard("No achievements yet", "Keep excelling in academics and coding to unlock 3D badges!", icon = Icons.Rounded.EmojiEvents) }
            } else {
                items(myAchievements, key = { it.id }) { a ->
                    val (icon, color) = when (a.badgeType) {
                        "ACADEMIC" -> Icons.Rounded.School to pv.warning
                        "ATTENDANCE" -> Icons.Rounded.Verified to pv.accentCyan
                        "CODING" -> Icons.Rounded.Code to pv.accentPurple
                        "COMPETITION" -> Icons.Rounded.EmojiEvents to pv.accentMagenta
                        "CERTIFICATION" -> Icons.Rounded.WorkspacePremium to pv.accentTeal
                        else -> Icons.Rounded.RocketLaunch to pv.success
                    }
                    GlassCard3D(modifier = Modifier.fillMaxWidth(), accentBorder = color.copy(alpha = 0.5f)) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                            IconOrb3D(icon, color, size = 54.dp, iconSize = 26.dp)
                            Spacer(modifier = Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(a.title, style = MaterialTheme.typography.titleMedium)
                                Text(a.description, style = MaterialTheme.typography.bodySmall, color = pv.textMuted)
                                Spacer(modifier = Modifier.height(5.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    StatusBadge("+${a.points} XP", color)
                                    StatusBadge(a.earnedDate, pv.info)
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
