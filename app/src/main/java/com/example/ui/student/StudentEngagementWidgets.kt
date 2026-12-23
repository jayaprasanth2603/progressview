package com.example.ui.student

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.QuestionAnswer
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material.icons.rounded.ThumbUp
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.StudentEntity
import com.example.data.prefs.UserSettings
import com.example.ui.components.GlassCard3D
import com.example.ui.components.IconOrb3D
import com.example.ui.components.StatusBadge
import com.example.ui.shared.DEFAULT_PEER_NOTES
import com.example.ui.shared.DEFAULT_PEER_QUESTIONS
import com.example.ui.shared.DEFAULT_PEER_ROOMS
import com.example.ui.shared.parseCustomQuestions
import com.example.ui.shared.parseCustomRooms
import com.example.ui.theme.PvTheme
import com.example.viewmodel.AppDataState
import kotlin.math.roundToInt

/**
 * Deterministic, rule-based Study Mentor & Career Roadmap card computed live from Room records.
 */
@Composable
fun StudyMentorRoadmapCard(
    state: AppDataState,
    student: StudentEntity?,
    onGoPlacement: () -> Unit,
    modifier: Modifier = Modifier
) {
    val pv = PvTheme.colors
    val sid = student?.id ?: state.students.firstOrNull()?.id ?: 0
    var activeTab by remember { mutableIntStateOf(0) } // 0 = Study Tips, 1 = Career Roadmap
    var tipIndex by remember { mutableIntStateOf(0) }

    val attPct = remember(state, sid) { state.studentAttendancePct(sid) }
    val overallPct = remember(state, sid) { state.studentOverallScore(sid) }
    val myMarks = remember(state, sid) { state.marks.filter { it.studentId == sid } }
    val lowestMark = remember(myMarks) { myMarks.minByOrNull { it.overallPercentage } }
    val lowestSubName = remember(state, lowestMark) {
        lowestMark?.let { state.subjectById(it.subjectId)?.name } ?: "Core Subjects"
    }
    val appliedCount = remember(state, sid) { state.placements.count { it.appliedIds().contains(sid) } }

    val tips = remember(attPct, overallPct, lowestSubName, lowestMark) {
        buildList {
            if (attPct < 75f) {
                add("Priority Alert: Your attendance is ${attPct.roundToInt()}%. Attend the next 6 classes consistently to cross the 75% safe threshold.")
            } else {
                add("Great Consistency: ${attPct.roundToInt()}% attendance keeps you safely eligible for university exams and placement drives.")
            }
            if (lowestMark != null) {
                add("Focus Subject: $lowestSubName (${lowestMark.overallPercentage.roundToInt()}%). Try two 25-minute Pomodoro revisions on past exam questions.")
            }
            if (overallPct >= 80f) {
                add("High-Score Strategy: At ${overallPct.roundToInt()}% average, convert your strongest labs into portfolio projects for Tier-1 interviews.")
            } else {
                add("Exam Boost Plan: Target +8 marks in Internal 2 exams—that lifts your overall grade faster than last-minute cramming.")
            }
        }
    }

    val milestones = remember(overallPct, appliedCount, state.placements.size) {
        listOf(
            Triple("Foundation Mastery", "Target 75%+ across core subjects", overallPct >= 75f),
            Triple("Resume & GitHub Portfolio", "Showcase 2 academic or mini-projects", true),
            Triple("Campus Drive Applications", "Applied to $appliedCount of ${state.placements.size.coerceAtLeast(1)} drives", appliedCount > 0),
            Triple("Mock Interview Sprint", "Complete DSA + HR round practice", overallPct >= 85f && appliedCount > 0)
        )
    }

    GlassCard3D(
        modifier = modifier.fillMaxWidth(),
        accentBorder = pv.primaryGlow.copy(alpha = 0.5f),
        contentPadding = PaddingValues(16.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    IconOrb3D(Icons.Rounded.AutoAwesome, pv.primaryGlow, size = 38.dp, iconSize = 19.dp)
                    Column {
                        Text(
                            text = "Study Mentor & Roadmap",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                        Text(
                            text = "Live rule-based academic analysis",
                            style = MaterialTheme.typography.labelSmall,
                            color = pv.textMuted
                        )
                    }
                }
                StatusBadge("LIVE", pv.accentTeal)
            }

            // Segmented Tabs
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(pv.cardInner)
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                listOf("Study Tips" to Icons.Rounded.Lightbulb, "Career Roadmap" to Icons.Rounded.RocketLaunch).forEachIndexed { idx, pair ->
                    val selected = activeTab == idx
                    Surface(
                        onClick = { activeTab = idx },
                        shape = RoundedCornerShape(9.dp),
                        color = if (selected) pv.primaryGlow else Color.Transparent,
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(pair.second, null, tint = if (selected) Color.White else pv.textMuted, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = pair.first,
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = if (selected) Color.White else pv.textMuted,
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            AnimatedContent(
                targetState = activeTab,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "mentor_tab"
            ) { tab ->
                if (tab == 0) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(pv.primaryGlow.copy(alpha = 0.14f), pv.secondaryGlow.copy(alpha = 0.10f))
                                    )
                                )
                                .border(1.dp, pv.primaryGlow.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
                                .padding(14.dp)
                        ) {
                            Text(
                                text = tips[tipIndex % tips.size.coerceAtLeast(1)],
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Tip ${(tipIndex % tips.size.coerceAtLeast(1)) + 1} of ${tips.size}",
                                style = MaterialTheme.typography.labelSmall,
                                color = pv.textMuted
                            )
                            TextButton(onClick = { tipIndex = (tipIndex + 1) % tips.size.coerceAtLeast(1) }) {
                                Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Next Tip")
                            }
                        }
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        milestones.forEach { (title, desc, done) ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(pv.cardInner)
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = if (done) "Completed" else "Pending",
                                    tint = if (done) pv.success else pv.textMuted.copy(alpha = 0.45f),
                                    modifier = Modifier.size(20.dp)
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(title, style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
                                    Text(desc, style = MaterialTheme.typography.labelSmall, color = pv.textMuted)
                                }
                                StatusBadge(
                                    text = if (done) "DONE" else "NEXT",
                                    color = if (done) pv.success else pv.warning
                                )
                            }
                        }
                        OutlinedButton(
                            onClick = onGoPlacement,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth().height(48.dp)
                        ) {
                            Text("Open Placement Drives")
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PeerHelpLoungeCard(
    settings: UserSettings,
    authorName: String,
    onToggleJoinRoom: (String, String) -> Unit,
    onCreateRoom: (String, String) -> Unit,
    onToggleUpvote: (String) -> Unit,
    onPostQuestion: (String, String) -> Unit,
    modifier: Modifier = Modifier
) {
    val pv = PvTheme.colors
    var activeTab by remember { mutableIntStateOf(0) } // 0 = Rooms, 1 = Notes, 2 = Q&A
    var showCreateRoom by remember { mutableStateOf(false) }
    var showAskQuestion by remember { mutableStateOf(false) }

    val rooms = remember(settings.customRoomsRaw) {
        DEFAULT_PEER_ROOMS + parseCustomRooms(settings.customRoomsRaw)
    }
    val questions = remember(settings.customQuestionsRaw) {
        parseCustomQuestions(settings.customQuestionsRaw) + DEFAULT_PEER_QUESTIONS
    }

    GlassCard3D(
        modifier = modifier.fillMaxWidth(),
        accentBorder = pv.accentCyan.copy(alpha = 0.42f),
        contentPadding = PaddingValues(16.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    IconOrb3D(Icons.Rounded.Forum, pv.accentCyan, size = 38.dp, iconSize = 19.dp)
                    Column {
                        Text("Peer Help Lounge", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                        Text("Local rooms, verified notes & Q&A", style = MaterialTheme.typography.labelSmall, color = pv.textMuted)
                    }
                }
                TextButton(
                    onClick = { if (activeTab == 2) showAskQuestion = true else showCreateRoom = true }
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(2.dp))
                    Text(if (activeTab == 2) "Ask" else "Room")
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(pv.cardInner)
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                listOf("Rooms", "Notes", "Q&A").forEachIndexed { idx, label ->
                    val selected = activeTab == idx
                    Surface(
                        onClick = { activeTab = idx },
                        shape = RoundedCornerShape(9.dp),
                        color = if (selected) pv.accentCyan.copy(alpha = 0.22f) else Color.Transparent,
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = if (selected) pv.accentCyan else pv.textMuted
                            )
                        }
                    }
                }
            }

            when (activeTab) {
                0 -> Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    rooms.forEach { room ->
                        val joined = settings.joinedRoomIds.contains(room.id)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(pv.cardInner)
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(Icons.Rounded.Groups, contentDescription = null, tint = if (joined) pv.success else pv.accentCyan, modifier = Modifier.size(20.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(room.title, style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold), maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text("${room.subject} • ${room.members + if (joined) 1 else 0} peers", style = MaterialTheme.typography.labelSmall, color = pv.textMuted)
                            }
                            Surface(
                                onClick = { onToggleJoinRoom(room.id, room.title) },
                                shape = RoundedCornerShape(10.dp),
                                color = if (joined) pv.success.copy(alpha = 0.18f) else pv.primaryGlow,
                                modifier = Modifier.height(48.dp)
                            ) {
                                Box(modifier = Modifier.padding(horizontal = 14.dp), contentAlignment = Alignment.Center) {
                                    Text(
                                        text = if (joined) "Joined" else "Join",
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                        color = if (joined) pv.success else Color.White
                                    )
                                }
                            }
                        }
                    }
                }
                1 -> Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    DEFAULT_PEER_NOTES.forEach { note ->
                        val verified = settings.verifiedNoteIds.contains(note.id)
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
                                Text(note.title, style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold), maxLines = 2, overflow = TextOverflow.Ellipsis)
                                Text("${note.subjectCode} • by ${note.author} • ${note.downloads} views", style = MaterialTheme.typography.labelSmall, color = pv.textMuted)
                            }
                            StatusBadge(
                                text = if (verified) "VERIFIED" else "PENDING",
                                color = if (verified) pv.success else pv.warning,
                                icon = if (verified) Icons.Rounded.Verified else null
                            )
                        }
                    }
                }
                else -> Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    questions.take(4).forEach { qa ->
                        val upvoted = settings.upvotedQuestionIds.contains(qa.id)
                        val count = qa.baseUpvotes + if (upvoted) 1 else 0
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(pv.cardInner)
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(Icons.Rounded.QuestionAnswer, contentDescription = null, tint = pv.accentMagenta, modifier = Modifier.size(20.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(qa.question, style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold))
                                Text("${qa.author} • ${qa.replies} replies", style = MaterialTheme.typography.labelSmall, color = pv.textMuted)
                            }
                            Surface(
                                onClick = { onToggleUpvote(qa.id) },
                                shape = RoundedCornerShape(10.dp),
                                color = if (upvoted) pv.primaryGlow.copy(alpha = 0.22f) else Color.Transparent,
                                modifier = Modifier
                                    .height(48.dp)
                                    .border(1.dp, if (upvoted) pv.primaryGlow else pv.glassBorder, RoundedCornerShape(10.dp))
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(Icons.Rounded.ThumbUp, contentDescription = "Upvote question", tint = if (upvoted) pv.primaryGlow else pv.textMuted, modifier = Modifier.size(14.dp))
                                    Text("$count", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, fontSize = 11.sp))
                                }
                            }
                        }
                    }
                    Button(
                        onClick = { showAskQuestion = true },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = pv.primaryGlow),
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Text("Post a Study Question", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }

    if (showCreateRoom) {
        var rTitle by remember { mutableStateOf("") }
        var rSub by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showCreateRoom = false },
            title = { Text("Create Study Room") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = rTitle, onValueChange = { rTitle = it }, label = { Text("Room Title") }, singleLine = true)
                    OutlinedTextField(value = rSub, onValueChange = { rSub = it }, label = { Text("Subject / Code (e.g. CS301)") }, singleLine = true)
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    onCreateRoom(rTitle, rSub)
                    showCreateRoom = false
                }) { Text("Create") }
            },
            dismissButton = { TextButton(onClick = { showCreateRoom = false }) { Text("Cancel") } }
        )
    }

    if (showAskQuestion) {
        var qText by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showAskQuestion = false },
            title = { Text("Ask Peer Lounge") },
            text = {
                OutlinedTextField(
                    value = qText,
                    onValueChange = { qText = it },
                    label = { Text("Your academic or placement question") },
                    minLines = 3
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    onPostQuestion(qText, authorName)
                    showAskQuestion = false
                }) { Text("Post") }
            },
            dismissButton = { TextButton(onClick = { showAskQuestion = false }) { Text("Cancel") } }
        )
    }
}
