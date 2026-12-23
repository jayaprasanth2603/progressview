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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.MarksEntity
import com.example.data.local.StudentEntity
import com.example.data.local.TeacherEntity
import com.example.ui.components.GlassCard3D
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusBadge
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.PvTheme
import com.example.viewmodel.AppDataState
import kotlin.math.roundToInt

@Composable
fun TeacherMarksTab(
    state: AppDataState,
    teacher: TeacherEntity?,
    onSaveMarks: (MarksEntity, String) -> Unit,
    modifier: Modifier = Modifier
) {
    val pv = PvTheme.colors
    val subjects = remember(state, teacher) {
        if (teacher == null) state.subjects
        else state.subjects.filter { it.teacherId == teacher.id || it.departmentId == teacher.departmentId }.ifEmpty { state.subjects }
    }
    var selectedSubId by remember(subjects) { mutableIntStateOf(subjects.firstOrNull()?.id ?: 0) }
    val selectedSub = subjects.find { it.id == selectedSubId }
    val students = remember(state, selectedSub) {
        if (selectedSub == null) state.students
        else state.students.filter { it.departmentId == selectedSub.departmentId }.ifEmpty { state.students }
    }

    var editingPair by remember { mutableStateOf<Pair<StudentEntity, MarksEntity>?>(null) }

    Column(modifier = modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            SectionHeader(
                title = "Marks & Internals Entry",
                subtitle = selectedSub?.name ?: "Select subject to edit scores"
            )
            Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                subjects.forEach { sub ->
                    FilterChip(
                        selected = selectedSubId == sub.id,
                        onClick = { selectedSubId = sub.id },
                        label = { Text(sub.code) }
                    )
                }
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(students, key = { it.id }) { s ->
                val mark = state.marks.find { it.studentId == s.id && it.subjectId == selectedSubId }
                    ?: MarksEntity(studentId = s.id, subjectId = selectedSubId)
                GlassCard3D(modifier = Modifier.fillMaxWidth(), onClick = { editingPair = s to mark }) {
                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(s.name, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                            Text(s.registerNo, style = MaterialTheme.typography.labelSmall, color = pv.textMuted)
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                Text("Int1: ${mark.internal1}/25", style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily))
                                Text("Int2: ${mark.internal2}/25", style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily))
                                Text("Univ: ${mark.universityExam}/75", style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily))
                            }
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            StatusBadge(
                                text = "${mark.overallPercentage.roundToInt()}% • ${mark.grade}",
                                color = if (mark.overallPercentage >= 70f) pv.success else if (mark.overallPercentage >= 50f) pv.warning else pv.danger
                            )
                            IconButton(onClick = { editingPair = s to mark }) {
                                Icon(Icons.Rounded.Edit, contentDescription = "Edit marks", tint = pv.primaryGlow)
                            }
                        }
                    }
                }
            }
            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }

    editingPair?.let { (student, existing) ->
        var int1 by remember(existing) { mutableStateOf(existing.internal1.toString()) }
        var int2 by remember(existing) { mutableStateOf(existing.internal2.toString()) }
        var model by remember(existing) { mutableStateOf(existing.modelExam.toString()) }
        var univ by remember(existing) { mutableStateOf(existing.universityExam.toString()) }
        var assign by remember(existing) { mutableStateOf(existing.assignment.toString()) }
        var prac by remember(existing) { mutableStateOf(existing.practical.toString()) }
        var proj by remember(existing) { mutableStateOf(existing.project.toString()) }

        AlertDialog(
            onDismissRequest = { editingPair = null },
            title = { Text("Edit Marks — ${student.name}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.verticalScroll(rememberScrollState())) {
                    Text("${selectedSub?.code} • ${selectedSub?.name}", style = MaterialTheme.typography.bodySmall, color = pv.textMuted)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = int1, onValueChange = { int1 = it }, label = { Text("Int 1 (/25)") }, singleLine = true, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = int2, onValueChange = { int2 = it }, label = { Text("Int 2 (/25)") }, singleLine = true, modifier = Modifier.weight(1f))
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = model, onValueChange = { model = it }, label = { Text("Model (/75)") }, singleLine = true, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = univ, onValueChange = { univ = it }, label = { Text("Univ (/75)") }, singleLine = true, modifier = Modifier.weight(1f))
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = assign, onValueChange = { assign = it }, label = { Text("Assign (/10)") }, singleLine = true, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = prac, onValueChange = { prac = it }, label = { Text("Prac (/50)") }, singleLine = true, modifier = Modifier.weight(1f))
                    }
                    OutlinedTextField(value = proj, onValueChange = { proj = it }, label = { Text("Project (/50)") }, singleLine = true)
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val updated = existing.copy(
                        internal1 = int1.toIntOrNull()?.coerceIn(0, 25) ?: existing.internal1,
                        internal2 = int2.toIntOrNull()?.coerceIn(0, 25) ?: existing.internal2,
                        modelExam = model.toIntOrNull()?.coerceIn(0, 75) ?: existing.modelExam,
                        universityExam = univ.toIntOrNull()?.coerceIn(0, 75) ?: existing.universityExam,
                        assignment = assign.toIntOrNull()?.coerceIn(0, 10) ?: existing.assignment,
                        practical = prac.toIntOrNull()?.coerceIn(0, 50) ?: existing.practical,
                        project = proj.toIntOrNull()?.coerceIn(0, 50) ?: existing.project
                    )
                    onSaveMarks(updated, "${student.registerNo} • ${selectedSub?.code}")
                    editingPair = null
                }) { Text("Save Marks") }
            },
            dismissButton = { TextButton(onClick = { editingPair = null }) { Text("Cancel") } }
        )
    }
}
