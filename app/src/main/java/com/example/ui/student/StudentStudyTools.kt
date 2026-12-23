package com.example.ui.student

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material.icons.rounded.TrackChanges
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.prefs.UserSettings
import com.example.ui.components.GlassCard3D
import com.example.ui.components.HorizontalMeter3D
import com.example.ui.components.IconOrb3D
import com.example.ui.components.StatusBadge
import com.example.ui.theme.PvTheme
import kotlin.math.roundToInt

@Composable
fun StudyStreakRewardsCard(
    settings: UserSettings,
    onLogToday: () -> Unit,
    modifier: Modifier = Modifier
) {
    val pv = PvTheme.colors
    val nextTarget = remember(settings.streakDays) {
        when {
            settings.streakDays < 7 -> 7
            settings.streakDays < 14 -> 14
            settings.streakDays < 30 -> 30
            else -> ((settings.streakDays / 30) + 1) * 30
        }
    }
    val progress = (settings.streakDays.toFloat() / nextTarget.coerceAtLeast(1)).coerceIn(0f, 1f)
    val weekDays = listOf("M", "T", "W", "T", "F", "S", "S")

    GlassCard3D(
        modifier = modifier.fillMaxWidth(),
        accentBorder = pv.warning.copy(alpha = 0.5f),
        contentPadding = PaddingValues(16.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    IconOrb3D(Icons.Rounded.LocalFireDepartment, pv.warning, size = 38.dp, iconSize = 20.dp)
                    Column {
                        Text("Study Streak & Rewards", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                        Text("Best record: ${settings.streakBest} days", style = MaterialTheme.typography.labelSmall, color = pv.textMuted)
                    }
                }
                StatusBadge("${settings.streakDays} DAYS", pv.warning)
            }

            // 7-day strip
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                weekDays.forEachIndexed { idx, day ->
                    val filled = idx < 6 || settings.streakCheckedInToday
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(
                                    if (filled) Brush.verticalGradient(listOf(pv.warning, pv.accentMagenta))
                                    else Brush.verticalGradient(listOf(pv.cardInner, pv.cardInner))
                                )
                                .border(1.dp, if (filled) pv.warning else pv.glassBorder, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (filled) Icons.Rounded.LocalFireDepartment else Icons.Rounded.CheckCircle,
                                contentDescription = day,
                                tint = if (filled) Color.White else pv.textMuted.copy(alpha = 0.4f),
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        Text(day, style = MaterialTheme.typography.labelSmall, color = pv.textMuted)
                    }
                }
            }

            HorizontalMeter3D(
                label = "Next Milestone: $nextTarget Days",
                valueText = "${settings.streakDays} / $nextTarget",
                progress = progress,
                color = pv.warning
            )

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                StatusBadge("7-Day Spark", if (settings.streakDays >= 7) pv.success else pv.textMuted)
                StatusBadge("14-Day Blaze", if (settings.streakDays >= 14) pv.warning else pv.textMuted)
                StatusBadge("30-Day Pro", if (settings.streakDays >= 30) pv.accentPurple else pv.textMuted)
            }

            Button(
                onClick = onLogToday,
                enabled = !settings.streakCheckedInToday,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = pv.warning,
                    disabledContainerColor = pv.success.copy(alpha = 0.2f),
                    disabledContentColor = pv.success
                ),
                modifier = Modifier.fillMaxWidth().height(48.dp)
            ) {
                Icon(
                    if (settings.streakCheckedInToday) Icons.Rounded.CheckCircle else Icons.Rounded.LocalFireDepartment,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (settings.streakCheckedInToday) "Today's Study Logged!" else "Log Today's Study",
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

private data class StudyFlashcard(val topic: String, val question: String, val answer: String)

@Composable
fun StudyBuddyFlashcardsCard(
    modifier: Modifier = Modifier
) {
    val pv = PvTheme.colors
    val deck = remember {
        listOf(
            StudyFlashcard("DBMS", "What is the key difference between 3NF and BCNF?", "In BCNF, every determinant must be a superkey; 3NF also allows prime attributes on the right-hand side."),
            StudyFlashcard("DSA", "What is the worst-case time complexity of Merge Sort?", "O(n log n) time in all cases with O(n) auxiliary space for merging."),
            StudyFlashcard("OS", "Name the four Coffman conditions required for deadlock.", "Mutual exclusion, Hold and wait, No preemption, and Circular wait."),
            StudyFlashcard("Networks", "Which layer of the OSI model handles routing and logical addressing?", "The Network Layer (Layer 3), using IP addresses and routers."),
            StudyFlashcard("Android", "Why should Room queries run off the main UI thread?", "Blocking the main thread causes dropped frames and ANR crashes; use suspend functions or Flow.")
        )
    }
    var cardIndex by remember { mutableIntStateOf(0) }
    var flipped by remember { mutableStateOf(false) }
    var masteredCount by remember { mutableIntStateOf(0) }

    val card = deck[cardIndex % deck.size]

    GlassCard3D(
        modifier = modifier.fillMaxWidth(),
        accentBorder = pv.accentPurple.copy(alpha = 0.45f),
        contentPadding = PaddingValues(16.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    IconOrb3D(Icons.Rounded.Style, pv.accentPurple, size = 38.dp, iconSize = 19.dp)
                    Column {
                        Text("Study Buddy Flashcards", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                        Text("Tap card to flip • $masteredCount mastered", style = MaterialTheme.typography.labelSmall, color = pv.textMuted)
                    }
                }
                StatusBadge("${cardIndex + 1}/${deck.size}", pv.accentPurple)
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(128.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(
                        Brush.linearGradient(
                            if (flipped) listOf(pv.accentTeal.copy(alpha = 0.18f), pv.primaryGlow.copy(alpha = 0.14f))
                            else listOf(pv.accentPurple.copy(alpha = 0.20f), pv.primaryGlow.copy(alpha = 0.14f))
                        )
                    )
                    .border(1.5.dp, if (flipped) pv.accentTeal.copy(alpha = 0.55f) else pv.accentPurple.copy(alpha = 0.55f), RoundedCornerShape(16.dp))
                    .clickable { flipped = !flipped }
                    .padding(16.dp),
                contentAlignment = Alignment.Center
            ) {
                AnimatedContent(
                    targetState = flipped,
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "flashcard_flip"
                ) { isBack ->
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "${card.topic} • ${if (isBack) "ANSWER" else "QUESTION"}",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = if (isBack) pv.accentTeal else pv.accentPurple
                        )
                        Text(
                            text = if (isBack) card.answer else card.question,
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                            textAlign = TextAlign.Center,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = {
                        flipped = false
                        cardIndex = (cardIndex + 1) % deck.size
                    },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f).height(48.dp)
                ) {
                    Text("Review Again")
                }
                Button(
                    onClick = {
                        masteredCount = (masteredCount + 1).coerceAtMost(deck.size)
                        flipped = false
                        cardIndex = (cardIndex + 1) % deck.size
                    },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = pv.accentPurple),
                    modifier = Modifier.weight(1f).height(48.dp)
                ) {
                    Text("Got It!", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun CustomGoalTrackersCard(
    settings: UserSettings,
    currentGradePct: Float,
    onLogHours: (Int) -> Unit,
    onSaveTargets: (Int, Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val pv = PvTheme.colors
    var editing by remember { mutableStateOf(false) }

    val safeGrade = if (currentGradePct.isFinite()) currentGradePct.coerceIn(0f, 100f) else 0f
    val hoursProgress = (settings.weeklyHoursLogged.toFloat() / settings.weeklyHoursTarget.coerceAtLeast(1)).coerceIn(0f, 1f)
    val gradeProgress = (safeGrade / settings.gradeTargetPct.coerceAtLeast(1)).coerceIn(0f, 1f)
    val hoursMet = settings.weeklyHoursLogged >= settings.weeklyHoursTarget
    val gradeMet = safeGrade >= settings.gradeTargetPct

    GlassCard3D(
        modifier = modifier.fillMaxWidth(),
        accentBorder = pv.success.copy(alpha = 0.45f),
        contentPadding = PaddingValues(16.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    IconOrb3D(Icons.Rounded.TrackChanges, pv.success, size = 38.dp, iconSize = 19.dp)
                    Column {
                        Text("Custom Goal Trackers", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                        Text("Saved targets & reward milestones", style = MaterialTheme.typography.labelSmall, color = pv.textMuted)
                    }
                }
                TextButton(onClick = { editing = true }) {
                    Icon(Icons.Rounded.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Edit")
                }
            }

            HorizontalMeter3D(
                label = "Weekly Study Hours",
                valueText = "${settings.weeklyHoursLogged} / ${settings.weeklyHoursTarget} hrs",
                progress = hoursProgress,
                color = if (hoursMet) pv.success else pv.primaryGlow
            )
            HorizontalMeter3D(
                label = "Semester Grade Target",
                valueText = "${safeGrade.roundToInt()}% / ${settings.gradeTargetPct}%",
                progress = gradeProgress,
                color = if (gradeMet) pv.success else pv.accentCyan
            )

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StatusBadge(
                    text = if (hoursMet) "Hours Badge Unlocked" else "Keep Logging",
                    color = if (hoursMet) pv.success else pv.textMuted,
                    icon = if (hoursMet) Icons.Rounded.EmojiEvents else null
                )
                StatusBadge(
                    text = if (gradeMet) "Target Achieved" else "In Progress",
                    color = if (gradeMet) pv.success else pv.info
                )
            }

            Button(
                onClick = { onLogHours(2) },
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = pv.primaryGlow),
                modifier = Modifier.fillMaxWidth().height(48.dp)
            ) {
                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Log +2 Study Hours", color = Color.White, fontWeight = FontWeight.Bold)
            }
        }
    }

    if (editing) {
        var hoursText by remember { mutableStateOf(settings.weeklyHoursTarget.toString()) }
        var gradeText by remember { mutableStateOf(settings.gradeTargetPct.toString()) }
        AlertDialog(
            onDismissRequest = { editing = false },
            title = { Text("Update Academic Goals") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = hoursText,
                        onValueChange = { hoursText = it.filter(Char::isDigit).take(2) },
                        label = { Text("Weekly Study Hours (5–60)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = gradeText,
                        onValueChange = { gradeText = it.filter(Char::isDigit).take(3) },
                        label = { Text("Semester Grade Target % (60–100)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val h = hoursText.toIntOrNull() ?: settings.weeklyHoursTarget
                    val g = gradeText.toIntOrNull() ?: settings.gradeTargetPct
                    onSaveTargets(h, g)
                    editing = false
                }) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { editing = false }) { Text("Cancel") } }
        )
    }
}
