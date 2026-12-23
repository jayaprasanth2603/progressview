package com.example.ui.student

import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoGraph
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Grading
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.School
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.StudentEntity
import com.example.data.prefs.UserSettings
import com.example.ui.components.BarChart3D
import com.example.ui.components.ChartBarEntry
import com.example.ui.components.GlassCard3D
import com.example.ui.components.IconOrb3D
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatCard3D
import com.example.ui.components.StatusBadge
import com.example.ui.theme.PvTheme
import com.example.viewmodel.AppDataState
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun StudentDashboardTab(
    state: AppDataState,
    student: StudentEntity?,
    settings: UserSettings,
    onLogTodayStreak: () -> Unit,
    onLogStudyHours: (Int) -> Unit,
    onSaveGoalTargets: (Int, Int) -> Unit,
    onToggleJoinRoom: (String, String) -> Unit,
    onCreateStudyRoom: (String, String) -> Unit,
    onToggleUpvoteQuestion: (String) -> Unit,
    onPostPeerQuestion: (String, String) -> Unit,
    onGoAcademics: () -> Unit,
    onGoAttendance: () -> Unit,
    onGoPlacement: () -> Unit,
    onOpenNotifications: () -> Unit,
    modifier: Modifier = Modifier
) {
    val pv = PvTheme.colors
    val sid = student?.id ?: state.students.firstOrNull()?.id ?: 0
    val attPct = remember(state, sid) { state.studentAttendancePct(sid) }
    val academicPct = remember(state, sid) { state.studentAcademicAvg(sid) }
    val internalPct = remember(state, sid) { state.studentInternalAvg(sid) }
    val overallPct = remember(state, sid) { state.studentOverallScore(sid) }
    val myAchievements = remember(state, sid) { state.achievements.filter { it.studentId == sid } }
    val prepDoneCount = settings.prepChecklistDone.size
    val placementProgress = remember(prepDoneCount, state, sid) {
        val applied = state.placements.count { it.appliedIds().contains(sid) }
        ((prepDoneCount * 15) + (applied * 12)).coerceIn(10, 100)
    }
    val todayDayName = remember {
        SimpleDateFormat("EEEE", Locale.US).format(Date()).let { if (it == "Sunday") "Monday" else it }
    }
    val todayClasses = remember(state, student, todayDayName) {
        val deptId = student?.departmentId ?: state.departments.firstOrNull()?.id
        state.timetable.filter {
            it.dayOfWeek.equals(todayDayName, true) && (deptId == null || it.departmentId == deptId)
        }.ifEmpty {
            state.timetable.filter { it.dayOfWeek.equals("Monday", true) }.take(3)
        }.take(4)
    }

    val subjectBars = remember(state, sid, pv) {
        val palette = listOf(pv.primaryGlow, pv.accentPurple, pv.accentMagenta, pv.accentTeal, pv.accentCyan, pv.warning)
        state.marks.filter { it.studentId == sid }.take(6).mapIndexed { idx, m ->
            val code = state.subjectById(m.subjectId)?.code?.takeLast(3) ?: "S${idx + 1}"
            ChartBarEntry(code, m.overallPercentage, color = palette[idx % palette.size])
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
                accentBorder = pv.primaryGlow.copy(alpha = 0.55f)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_student_avatar),
                        contentDescription = "Student Profile Avatar",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(66.dp)
                            .clip(CircleShape)
                            .border(2.dp, pv.accentCyan, CircleShape)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Welcome back,", style = MaterialTheme.typography.bodySmall, color = pv.accentCyan)
                        Text(
                            text = student?.name ?: "Jayaprasanth",
                            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold)
                        )
                        Text(
                            text = "${student?.registerNo ?: "24BCA001"} • ${state.departmentName(student?.departmentId ?: 1)} Sem ${student?.semester ?: 3}",
                            style = MaterialTheme.typography.labelSmall,
                            color = pv.textMuted
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        StatusBadge(
                            text = "2026-27 • ${student?.placementStatus ?: "Shortlisted"}",
                            color = pv.success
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
                            tint = pv.accentCyan,
                            modifier = Modifier.padding(14.dp).size(20.dp)
                        )
                    }
                }
            }
        }

        // 6 Animated 3D KPI Progress Cards
        item {
            SectionHeader(title = "Your Progress Deck", subtitle = "Live Room Database Calculations")
        }
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StatCard3D(
                    title = "Attendance",
                    targetValue = attPct.roundToInt(),
                    suffix = "%",
                    subtitle = if (attPct >= 75f) "Good Standing" else "Below 75%!",
                    icon = Icons.Rounded.CheckCircle,
                    accentColor = if (attPct >= 75f) pv.accentCyan else pv.danger,
                    progress = attPct / 100f,
                    modifier = Modifier.weight(1f),
                    onClick = onGoAttendance
                )
                StatCard3D(
                    title = "Academic Perf.",
                    targetValue = academicPct.roundToInt(),
                    suffix = "%",
                    subtitle = "Univ + Internals",
                    icon = Icons.Rounded.School,
                    accentColor = pv.accentPurple,
                    progress = academicPct / 100f,
                    modifier = Modifier.weight(1f),
                    onClick = onGoAcademics
                )
            }
        }
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StatCard3D(
                    title = "Internal Marks",
                    targetValue = internalPct.roundToInt(),
                    suffix = "%",
                    subtitle = "Int 1 & Int 2",
                    icon = Icons.Rounded.Grading,
                    accentColor = pv.accentTeal,
                    progress = internalPct / 100f,
                    modifier = Modifier.weight(1f),
                    onClick = onGoAcademics
                )
                StatCard3D(
                    title = "Overall Score",
                    targetValue = overallPct.roundToInt(),
                    suffix = "%",
                    subtitle = "Cumulative Avg",
                    icon = Icons.Rounded.AutoGraph,
                    accentColor = pv.success,
                    progress = overallPct / 100f,
                    modifier = Modifier.weight(1f),
                    onClick = onGoAcademics
                )
            }
        }
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StatCard3D(
                    title = "Placement Prog.",
                    targetValue = placementProgress,
                    suffix = "%",
                    subtitle = "Prep & Drives",
                    icon = Icons.Rounded.Work,
                    accentColor = pv.accentMagenta,
                    progress = placementProgress / 100f,
                    modifier = Modifier.weight(1f),
                    onClick = onGoPlacement
                )
                StatCard3D(
                    title = "Achievements",
                    targetValue = myAchievements.size,
                    subtitle = "${myAchievements.sumOf { it.points }} Total XP",
                    icon = Icons.Rounded.EmojiEvents,
                    accentColor = pv.warning,
                    progress = (myAchievements.size / 8f).coerceIn(0f, 1f),
                    modifier = Modifier.weight(1f),
                    onClick = onGoPlacement
                )
            }
        }

        // Study Mentor & Career Roadmap (live deterministic rule-based insights)
        item {
            StudyMentorRoadmapCard(
                state = state,
                student = student,
                onGoPlacement = onGoPlacement
            )
        }

        // Subject Performance Bar Chart
        item {
            SectionHeader(
                title = "Subject Performance",
                subtitle = "Overall percentage across Semester ${student?.semester ?: 3}",
                actionLabel = "Full Marks",
                onAction = onGoAcademics
            )
        }
        item {
            GlassCard3D(modifier = Modifier.fillMaxWidth()) {
                BarChart3D(entries = subjectBars, height = 195.dp)
            }
        }

        // Study Streak & Rewards + Custom Goal Trackers + Study Buddy Flashcards
        item {
            SectionHeader(title = "Growth & Study Hub", subtitle = "Streaks, flashcards, goals & peer support")
        }
        item {
            StudyStreakRewardsCard(
                settings = settings,
                onLogToday = onLogTodayStreak
            )
        }
        item {
            CustomGoalTrackersCard(
                settings = settings,
                currentGradePct = overallPct,
                onLogHours = onLogStudyHours,
                onSaveTargets = onSaveGoalTargets
            )
        }
        item {
            StudyBuddyFlashcardsCard()
        }
        item {
            PeerHelpLoungeCard(
                settings = settings,
                authorName = student?.name ?: "Student",
                onToggleJoinRoom = onToggleJoinRoom,
                onCreateRoom = onCreateStudyRoom,
                onToggleUpvote = onToggleUpvoteQuestion,
                onPostQuestion = onPostPeerQuestion
            )
        }

        // Today's Classes
        item {
            SectionHeader(
                title = "Today's Classes ($todayDayName)",
                subtitle = "Upcoming periods from your timetable",
                actionLabel = "Attendance",
                onAction = onGoAttendance
            )
        }
        if (todayClasses.isEmpty()) {
            item {
                GlassCard3D(modifier = Modifier.fillMaxWidth()) {
                    Text("No scheduled classes found for today.", style = MaterialTheme.typography.bodySmall, color = pv.textMuted)
                }
            }
        } else {
            items(todayClasses, key = { it.id }) { slot ->
                val sub = state.subjectById(slot.subjectId)
                GlassCard3D(modifier = Modifier.fillMaxWidth()) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                        IconOrb3D(Icons.Rounded.Schedule, pv.primaryGlow, size = 42.dp, iconSize = 20.dp)
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(sub?.name ?: "Subject", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                            Text(
                                "Period ${slot.period} • ${slot.startTime} - ${slot.endTime} • ${slot.room}",
                                style = MaterialTheme.typography.bodySmall,
                                color = pv.textMuted
                            )
                        }
                        StatusBadge("Sem ${slot.semester}", pv.accentCyan)
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}
