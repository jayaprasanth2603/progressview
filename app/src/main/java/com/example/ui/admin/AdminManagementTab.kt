package com.example.ui.admin

import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountTree
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.Book
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Work
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.DepartmentEntity
import com.example.data.local.PlacementEntity
import com.example.data.local.StudentEntity
import com.example.data.local.SubjectEntity
import com.example.data.local.TeacherEntity
import com.example.data.local.UserEntity
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.GlassCard3D
import com.example.ui.components.GlowButton
import com.example.ui.components.IconOrb3D
import com.example.ui.components.PvSearchBar
import com.example.ui.components.StatusBadge
import com.example.ui.theme.PvTheme
import com.example.viewmodel.AppDataState
import kotlin.math.roundToInt

enum class ManageSection(val label: String) {
    STUDENTS("Students"),
    TEACHERS("Teachers"),
    DEPARTMENTS("Departments"),
    SUBJECTS("Subjects"),
    PLACEMENTS("Placements"),
    USERS("Users & Access")
}

@Composable
fun AdminManagementTab(
    state: AppDataState,
    onSaveStudent: (StudentEntity, Boolean) -> Unit,
    onDeleteStudent: (StudentEntity) -> Unit,
    onSaveTeacher: (TeacherEntity, Boolean) -> Unit,
    onDeleteTeacher: (TeacherEntity) -> Unit,
    onSaveDepartment: (DepartmentEntity, Boolean) -> Unit,
    onDeleteDepartment: (DepartmentEntity) -> Unit,
    onSaveSubject: (SubjectEntity, Boolean) -> Unit,
    onDeleteSubject: (SubjectEntity) -> Unit,
    onSavePlacement: (PlacementEntity, Boolean) -> Unit,
    onDeletePlacement: (PlacementEntity) -> Unit,
    onToggleUserActive: (UserEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val pv = PvTheme.colors
    var section by remember { mutableStateOf(ManageSection.STUDENTS) }
    var search by remember { mutableStateOf("") }
    var deptFilterId by remember { mutableIntStateOf(0) } // 0 = All

    var editingStudent by remember { mutableStateOf<StudentEntity?>(null) }
    var addingStudent by remember { mutableStateOf(false) }

    var editingTeacher by remember { mutableStateOf<TeacherEntity?>(null) }
    var addingTeacher by remember { mutableStateOf(false) }

    var addingDept by remember { mutableStateOf(false) }
    var addingSubject by remember { mutableStateOf(false) }
    var addingPlacement by remember { mutableStateOf(false) }

    Column(modifier = modifier.fillMaxWidth()) {
        // Horizontal Section Tabs
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ManageSection.entries.forEach { sec ->
                FilterChip(
                    selected = section == sec,
                    onClick = {
                        section = sec
                        search = ""
                    },
                    label = { Text(sec.label) }
                )
            }
        }

        Column(modifier = Modifier.padding(horizontal = 16.dp)) {
            PvSearchBar(
                query = search,
                onQueryChange = { search = it },
                placeholder = "Search ${section.label.lowercase()}...",
                testTag = "admin_manage_search"
            )
            if (section == ManageSection.STUDENTS || section == ManageSection.SUBJECTS) {
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    FilterChip(
                        selected = deptFilterId == 0,
                        onClick = { deptFilterId = 0 },
                        label = { Text("All Depts") }
                    )
                    state.departments.forEach { d ->
                        FilterChip(
                            selected = deptFilterId == d.id,
                            onClick = { deptFilterId = d.id },
                            label = { Text(d.code) }
                        )
                    }
                }
            }
            if (section != ManageSection.USERS) {
                Spacer(modifier = Modifier.height(8.dp))
                GlowButton(
                    text = "Add ${section.label.removeSuffix("s")}",
                    icon = Icons.Rounded.Add,
                    onClick = {
                        when (section) {
                            ManageSection.STUDENTS -> addingStudent = true
                            ManageSection.TEACHERS -> addingTeacher = true
                            ManageSection.DEPARTMENTS -> addingDept = true
                            ManageSection.SUBJECTS -> addingSubject = true
                            ManageSection.PLACEMENTS -> addingPlacement = true
                            ManageSection.USERS -> Unit
                        }
                    },
                    testTag = "admin_add_record_button",
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        LazyColumn(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            when (section) {
                ManageSection.STUDENTS -> {
                    val list = state.students.filter { s ->
                        (deptFilterId == 0 || s.departmentId == deptFilterId) &&
                            (search.isBlank() || s.name.contains(search, true) || s.registerNo.contains(search, true) || s.email.contains(search, true))
                    }
                    if (list.isEmpty()) {
                        item { EmptyStateCard("No students found", "Try adjusting your search or add a new student.") }
                    } else {
                        items(list, key = { it.id }) { s ->
                            val att = state.studentAttendancePct(s.id)
                            val score = state.studentOverallScore(s.id)
                            GlassCard3D(modifier = Modifier.fillMaxWidth()) {
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                                    IconOrb3D(Icons.Rounded.School, pv.accentCyan, size = 44.dp, iconSize = 22.dp)
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(s.name, style = MaterialTheme.typography.titleMedium)
                                        Text("${s.registerNo} • ${state.departmentName(s.departmentId)} Sem ${s.semester} (${s.section})", style = MaterialTheme.typography.bodySmall, color = pv.textMuted)
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            StatusBadge("Att ${att.roundToInt()}%", if (att >= 75f) pv.success else pv.danger)
                                            StatusBadge("Score ${score.roundToInt()}%", pv.accentPurple)
                                        }
                                    }
                                    Column {
                                        IconButton(onClick = { editingStudent = s }) {
                                            Icon(Icons.Rounded.Edit, contentDescription = "Edit student", tint = pv.primaryGlow)
                                        }
                                        IconButton(onClick = { onDeleteStudent(s) }) {
                                            Icon(Icons.Rounded.Delete, contentDescription = "Delete student", tint = pv.danger)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                ManageSection.TEACHERS -> {
                    val list = state.teachers.filter { t ->
                        search.isBlank() || t.name.contains(search, true) || t.teacherCode.contains(search, true) || t.designation.contains(search, true)
                    }
                    items(list, key = { it.id }) { t ->
                        GlassCard3D(modifier = Modifier.fillMaxWidth()) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                                IconOrb3D(Icons.Rounded.Badge, pv.accentPurple, size = 44.dp, iconSize = 22.dp)
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(t.name, style = MaterialTheme.typography.titleMedium)
                                    Text("${t.teacherCode} • ${t.designation}", style = MaterialTheme.typography.bodySmall, color = pv.textMuted)
                                    Text("${state.departmentName(t.departmentId)} • ${t.officeRoom} • ${t.experienceYears} yrs", style = MaterialTheme.typography.labelSmall, color = pv.accentPurple)
                                }
                                IconButton(onClick = { editingTeacher = t }) {
                                    Icon(Icons.Rounded.Edit, contentDescription = "Edit teacher", tint = pv.primaryGlow)
                                }
                                IconButton(onClick = { onDeleteTeacher(t) }) {
                                    Icon(Icons.Rounded.Delete, contentDescription = "Delete teacher", tint = pv.danger)
                                }
                            }
                        }
                    }
                }

                ManageSection.DEPARTMENTS -> {
                    val list = state.departments.filter {
                        search.isBlank() || it.name.contains(search, true) || it.code.contains(search, true)
                    }
                    items(list, key = { it.id }) { d ->
                        val count = state.students.count { it.departmentId == d.id }
                        val perf = state.departmentPerformance(d.id)
                        GlassCard3D(modifier = Modifier.fillMaxWidth()) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                                IconOrb3D(Icons.Rounded.AccountTree, pv.accentTeal, size = 44.dp, iconSize = 22.dp)
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("${d.code} — ${d.name}", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                                    Text("HOD: ${d.hodName} • Seats: ${d.totalSeats}", style = MaterialTheme.typography.bodySmall, color = pv.textMuted)
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        StatusBadge("$count Students", pv.accentCyan)
                                        StatusBadge("Avg ${perf.roundToInt()}%", pv.success)
                                    }
                                }
                                IconButton(onClick = { onDeleteDepartment(d) }) {
                                    Icon(Icons.Rounded.Delete, contentDescription = "Delete department", tint = pv.danger)
                                }
                            }
                        }
                    }
                }

                ManageSection.SUBJECTS -> {
                    val list = state.subjects.filter { s ->
                        (deptFilterId == 0 || s.departmentId == deptFilterId) &&
                            (search.isBlank() || s.name.contains(search, true) || s.code.contains(search, true))
                    }
                    items(list, key = { it.id }) { sub ->
                        GlassCard3D(modifier = Modifier.fillMaxWidth()) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                                IconOrb3D(Icons.Rounded.Book, pv.warning, size = 44.dp, iconSize = 22.dp)
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("${sub.code} • ${sub.name}", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                                    Text("${state.departmentName(sub.departmentId)} Sem ${sub.semester} • ${sub.credits} Credits", style = MaterialTheme.typography.bodySmall, color = pv.textMuted)
                                    Text("Faculty: ${state.teacherName(sub.teacherId)}", style = MaterialTheme.typography.labelSmall, color = pv.warning)
                                }
                                IconButton(onClick = { onDeleteSubject(sub) }) {
                                    Icon(Icons.Rounded.Delete, contentDescription = "Delete subject", tint = pv.danger)
                                }
                            }
                        }
                    }
                }

                ManageSection.PLACEMENTS -> {
                    val list = state.placements.filter {
                        search.isBlank() || it.companyName.contains(search, true) || it.roleTitle.contains(search, true)
                    }
                    items(list, key = { it.id }) { pl ->
                        GlassCard3D(modifier = Modifier.fillMaxWidth()) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                                IconOrb3D(Icons.Rounded.Work, pv.accentMagenta, size = 44.dp, iconSize = 22.dp)
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(pl.companyName, style = MaterialTheme.typography.titleMedium)
                                    Text("${pl.roleTitle} • ${pl.packageLpa}", style = MaterialTheme.typography.bodySmall, color = pv.textMuted)
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        StatusBadge("${pl.appliedIds().size} Applied", pv.accentCyan)
                                        StatusBadge("${pl.selectedIds().size} Selected", pv.success)
                                    }
                                }
                                IconButton(onClick = { onDeletePlacement(pl) }) {
                                    Icon(Icons.Rounded.Delete, contentDescription = "Delete drive", tint = pv.danger)
                                }
                            }
                        }
                    }
                }

                ManageSection.USERS -> {
                    val list = state.users.filter {
                        search.isBlank() || it.displayName.contains(search, true) || it.email.contains(search, true) || it.role.contains(search, true)
                    }
                    items(list, key = { it.id }) { u ->
                        val roleColor = when (u.role) {
                            "ADMIN" -> pv.accentMagenta
                            "TEACHER" -> pv.accentPurple
                            else -> pv.accentCyan
                        }
                        GlassCard3D(modifier = Modifier.fillMaxWidth()) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                                IconOrb3D(if (u.role == "ADMIN") Icons.Rounded.Security else Icons.Rounded.Person, roleColor, size = 42.dp, iconSize = 20.dp)
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(u.displayName, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                                    Text(u.email, style = MaterialTheme.typography.bodySmall, color = pv.textMuted)
                                    StatusBadge(u.role, roleColor)
                                }
                                Switch(checked = u.isActive, onCheckedChange = { onToggleUserActive(u) })
                            }
                        }
                    }
                }
            }
            item { Spacer(modifier = Modifier.height(18.dp)) }
        }
    }

    // Add / Edit Student Dialog
    if (addingStudent || editingStudent != null) {
        val base = editingStudent
        var name by remember(base) { mutableStateOf(base?.name ?: "") }
        var regNo by remember(base) { mutableStateOf(base?.registerNo ?: "24BCA0${state.students.size + 10}") }
        var email by remember(base) { mutableStateOf(base?.email ?: "") }
        var phone by remember(base) { mutableStateOf(base?.phone ?: "+91 98400 00000") }
        var sem by remember(base) { mutableStateOf((base?.semester ?: 3).toString()) }
        var sectionText by remember(base) { mutableStateOf(base?.section ?: "A") }
        var deptId by remember(base) { mutableIntStateOf(base?.departmentId ?: state.departments.firstOrNull()?.id ?: 1) }

        AlertDialog(
            onDismissRequest = { addingStudent = false; editingStudent = null },
            title = { Text(if (base == null) "Add Student" else "Edit Student") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.verticalScroll(rememberScrollState())) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Student Name") }, singleLine = true)
                    OutlinedTextField(value = regNo, onValueChange = { regNo = it }, label = { Text("Register Number") }, singleLine = true)
                    OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Email") }, singleLine = true)
                    OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Phone") }, singleLine = true)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = sem, onValueChange = { sem = it }, label = { Text("Semester") }, singleLine = true, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = sectionText, onValueChange = { sectionText = it }, label = { Text("Section") }, singleLine = true, modifier = Modifier.weight(1f))
                    }
                    Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        state.departments.forEach { d ->
                            FilterChip(selected = deptId == d.id, onClick = { deptId = d.id }, label = { Text(d.code) })
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    if (name.isNotBlank() && regNo.isNotBlank() && email.isNotBlank()) {
                        onSaveStudent(
                            StudentEntity(
                                id = base?.id ?: 0,
                                registerNo = regNo.trim().uppercase(),
                                name = name.trim(),
                                dob = base?.dob ?: "2005-05-15",
                                gender = base?.gender ?: "Not Specified",
                                departmentId = deptId,
                                semester = sem.toIntOrNull()?.coerceIn(1, 8) ?: 3,
                                section = sectionText.trim().uppercase().ifBlank { "A" },
                                email = email.trim().lowercase(),
                                phone = phone.trim(),
                                address = base?.address ?: "Chennai",
                                admissionYear = base?.admissionYear ?: 2024,
                                academicStatus = base?.academicStatus ?: "Active",
                                placementStatus = base?.placementStatus ?: "Eligible"
                            ),
                            base == null
                        )
                        addingStudent = false
                        editingStudent = null
                    }
                }) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { addingStudent = false; editingStudent = null }) { Text("Cancel") }
            }
        )
    }

    // Add / Edit Teacher Dialog
    if (addingTeacher || editingTeacher != null) {
        val base = editingTeacher
        var name by remember(base) { mutableStateOf(base?.name ?: "") }
        var code by remember(base) { mutableStateOf(base?.teacherCode ?: "FAC-${state.teachers.size + 110}") }
        var email by remember(base) { mutableStateOf(base?.email ?: "") }
        var phone by remember(base) { mutableStateOf(base?.phone ?: "+91 98401 00000") }
        var desig by remember(base) { mutableStateOf(base?.designation ?: "Assistant Professor") }
        var deptId by remember(base) { mutableIntStateOf(base?.departmentId ?: state.departments.firstOrNull()?.id ?: 1) }

        AlertDialog(
            onDismissRequest = { addingTeacher = false; editingTeacher = null },
            title = { Text(if (base == null) "Add Faculty" else "Edit Faculty") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.verticalScroll(rememberScrollState())) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Faculty Name") }, singleLine = true)
                    OutlinedTextField(value = code, onValueChange = { code = it }, label = { Text("Faculty Code") }, singleLine = true)
                    OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Email") }, singleLine = true)
                    OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Phone") }, singleLine = true)
                    OutlinedTextField(value = desig, onValueChange = { desig = it }, label = { Text("Designation") }, singleLine = true)
                    Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        state.departments.forEach { d ->
                            FilterChip(selected = deptId == d.id, onClick = { deptId = d.id }, label = { Text(d.code) })
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    if (name.isNotBlank() && email.isNotBlank()) {
                        onSaveTeacher(
                            TeacherEntity(
                                id = base?.id ?: 0,
                                teacherCode = code.trim().uppercase(),
                                name = name.trim(),
                                email = email.trim().lowercase(),
                                phone = phone.trim(),
                                departmentId = deptId,
                                designation = desig.trim(),
                                officeRoom = base?.officeRoom ?: "CS-Block 212",
                                experienceYears = base?.experienceYears ?: 5
                            ),
                            base == null
                        )
                        addingTeacher = false
                        editingTeacher = null
                    }
                }) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { addingTeacher = false; editingTeacher = null }) { Text("Cancel") }
            }
        )
    }

    if (addingDept) {
        var code by remember { mutableStateOf("") }
        var name by remember { mutableStateOf("") }
        var hod by remember { mutableStateOf("") }
        var seats by remember { mutableStateOf("60") }
        AlertDialog(
            onDismissRequest = { addingDept = false },
            title = { Text("Add Department") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = code, onValueChange = { code = it }, label = { Text("Code (e.g. AI-DS)") }, singleLine = true)
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Department Name") }, singleLine = true)
                    OutlinedTextField(value = hod, onValueChange = { hod = it }, label = { Text("HOD Name") }, singleLine = true)
                    OutlinedTextField(value = seats, onValueChange = { seats = it }, label = { Text("Total Seats") }, singleLine = true)
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    if (code.isNotBlank() && name.isNotBlank()) {
                        onSaveDepartment(
                            DepartmentEntity(code = code.trim().uppercase(), name = name.trim(), hodName = hod.ifBlank { "TBA" }, totalSeats = seats.toIntOrNull() ?: 60),
                            true
                        )
                        addingDept = false
                    }
                }) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { addingDept = false }) { Text("Cancel") } }
        )
    }

    if (addingSubject) {
        var code by remember { mutableStateOf("") }
        var name by remember { mutableStateOf("") }
        var sem by remember { mutableStateOf("3") }
        var credits by remember { mutableStateOf("4") }
        var deptId by remember { mutableIntStateOf(state.departments.firstOrNull()?.id ?: 1) }
        var teacherId by remember { mutableIntStateOf(state.teachers.firstOrNull()?.id ?: 1) }
        AlertDialog(
            onDismissRequest = { addingSubject = false },
            title = { Text("Add Subject") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.verticalScroll(rememberScrollState())) {
                    OutlinedTextField(value = code, onValueChange = { code = it }, label = { Text("Subject Code") }, singleLine = true)
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Subject Name") }, singleLine = true)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = sem, onValueChange = { sem = it }, label = { Text("Semester") }, singleLine = true, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = credits, onValueChange = { credits = it }, label = { Text("Credits") }, singleLine = true, modifier = Modifier.weight(1f))
                    }
                    Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        state.departments.forEach { d ->
                            FilterChip(selected = deptId == d.id, onClick = { deptId = d.id }, label = { Text(d.code) })
                        }
                    }
                    Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        state.teachers.forEach { t ->
                            FilterChip(selected = teacherId == t.id, onClick = { teacherId = t.id }, label = { Text(t.name.substringAfter(" ").take(10)) })
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    if (code.isNotBlank() && name.isNotBlank()) {
                        onSaveSubject(
                            SubjectEntity(code = code.trim().uppercase(), name = name.trim(), departmentId = deptId, semester = sem.toIntOrNull() ?: 3, credits = credits.toIntOrNull() ?: 4, teacherId = teacherId),
                            true
                        )
                        addingSubject = false
                    }
                }) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { addingSubject = false }) { Text("Cancel") } }
        )
    }

    if (addingPlacement) {
        var company by remember { mutableStateOf("") }
        var role by remember { mutableStateOf("") }
        var pkg by remember { mutableStateOf("6.5 LPA") }
        var minPct by remember { mutableStateOf("65") }
        var loc by remember { mutableStateOf("Chennai") }
        var date by remember { mutableStateOf("2027-03-20") }
        AlertDialog(
            onDismissRequest = { addingPlacement = false },
            title = { Text("Add Placement Drive") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = company, onValueChange = { company = it }, label = { Text("Company Name") }, singleLine = true)
                    OutlinedTextField(value = role, onValueChange = { role = it }, label = { Text("Role Title") }, singleLine = true)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = pkg, onValueChange = { pkg = it }, label = { Text("Package") }, singleLine = true, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = minPct, onValueChange = { minPct = it }, label = { Text("Min %") }, singleLine = true, modifier = Modifier.weight(1f))
                    }
                    OutlinedTextField(value = loc, onValueChange = { loc = it }, label = { Text("Location") }, singleLine = true)
                    OutlinedTextField(value = date, onValueChange = { date = it }, label = { Text("Drive Date") }, singleLine = true)
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    if (company.isNotBlank() && role.isNotBlank()) {
                        onSavePlacement(
                            PlacementEntity(
                                companyName = company.trim(),
                                roleTitle = role.trim(),
                                packageLpa = pkg.trim(),
                                minPctRequired = minPct.toIntOrNull() ?: 60,
                                minAttendanceRequired = 75,
                                driveDate = date.trim(),
                                location = loc.trim(),
                                description = "On-campus recruitment drive.",
                                interviewDate = date.trim()
                            ),
                            true
                        )
                        addingPlacement = false
                    }
                }) { Text("Create Drive") }
            },
            dismissButton = { TextButton(onClick = { addingPlacement = false }) { Text("Cancel") } }
        )
    }
}
