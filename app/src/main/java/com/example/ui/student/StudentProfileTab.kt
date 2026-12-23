package com.example.ui.student

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.FamilyRestroom
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Settings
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import com.example.ui.components.GlassCard3D
import com.example.ui.components.GlowButton
import com.example.ui.components.HorizontalMeter3D
import com.example.ui.components.IconOrb3D
import com.example.ui.components.StatusBadge
import com.example.ui.theme.PvTheme
import com.example.viewmodel.AppDataState
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun StudentProfileTab(
    state: AppDataState,
    student: StudentEntity?,
    settings: UserSettings,
    onUpdateProfile: (StudentEntity, String, String) -> Unit,
    onUpdateGuardian: (String, String) -> Unit,
    onExportPersonalPdf: (StudentEntity) -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val pv = PvTheme.colors
    val s = student ?: state.students.firstOrNull()
    var editingContact by remember { mutableStateOf(false) }
    var editingGuardian by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            GlassCard3D(
                modifier = Modifier.fillMaxWidth(),
                strong = true,
                accentBorder = pv.primaryGlow.copy(alpha = 0.5f)
            ) {
                Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                    Image(
                        painter = painterResource(id = R.drawable.img_student_avatar),
                        contentDescription = "Profile photo",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(92.dp)
                            .clip(CircleShape)
                            .border(2.5.dp, pv.accentCyan, CircleShape)
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(s?.name ?: "Jayaprasanth", style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold))
                    Text(
                        "${s?.registerNo ?: "24BCA001"} • ${state.departmentFullName(s?.departmentId ?: 1)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = pv.textMuted
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        StatusBadge("Semester ${s?.semester ?: 3}", pv.accentCyan)
                        StatusBadge("Section ${s?.section ?: "A"}", pv.accentPurple)
                        StatusBadge(s?.academicStatus ?: "Active", pv.success)
                    }
                }
            }
        }

        if (s != null) {
            item {
                GlassCard3D(modifier = Modifier.fillMaxWidth()) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Personal & Academic Details", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                        ProfileLine("Register Number", s.registerNo)
                        ProfileLine("Date of Birth", s.dob)
                        ProfileLine("Email", s.email)
                        ProfileLine("Phone", s.phone)
                        ProfileLine("Address", s.address)
                        ProfileLine("Admission Year", s.admissionYear.toString())
                        ProfileLine("Overall Score", "${state.studentOverallScore(s.id).roundToInt()}%")
                        ProfileLine("Attendance", "${state.studentAttendancePct(s.id).roundToInt()}%")
                    }
                }
            }

            // Guardian Information Card
            item {
                GlassCard3D(modifier = Modifier.fillMaxWidth(), accentBorder = pv.accentTeal.copy(alpha = 0.42f)) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                IconOrb3D(Icons.Rounded.FamilyRestroom, pv.accentTeal, size = 36.dp, iconSize = 18.dp)
                                Text("Guardian Information", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                            }
                            TextButton(onClick = { editingGuardian = true }) {
                                Icon(Icons.Rounded.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Edit")
                            }
                        }
                        ProfileLine("Guardian Name", settings.guardianName)
                        ProfileLine("Emergency Phone", settings.guardianPhone)
                        ProfileLine("SMS Alert Status", "Enabled for Attendance < 75%")
                    }
                }
            }

            // Project Group & Guide Assignment Card
            item {
                GlassCard3D(modifier = Modifier.fillMaxWidth(), accentBorder = pv.accentPurple.copy(alpha = 0.45f)) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                IconOrb3D(Icons.Rounded.Groups, pv.accentPurple, size = 36.dp, iconSize = 18.dp)
                                Column {
                                    Text("Project Group & Guide", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                                    Text("Group ID: GRP-BCA-14", style = MaterialTheme.typography.labelSmall, color = pv.textMuted)
                                }
                            }
                            StatusBadge("ACTIVE", pv.success)
                        }

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(pv.cardInner)
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            ProfileLine("Assigned Guide", state.teachers.firstOrNull()?.name ?: "Dr. Meena Nair")
                            ProfileLine("Coordinator", state.teachers.getOrNull(1)?.name ?: "Prof. Karthik Raman")
                            ProfileLine("Team Size", "3 Members • ProgressView 3D")
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("Selected Domains", style = MaterialTheme.typography.labelMedium, color = pv.textMuted)
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                StatusBadge("Android & Compose", pv.primaryGlow)
                                StatusBadge("Room SQLite", pv.accentCyan)
                                StatusBadge("Academic Analytics", pv.accentPurple)
                            }
                        }

                        HorizontalMeter3D(
                            label = "Work Breakdown Progress",
                            valueText = "72%",
                            progress = 0.72f,
                            color = pv.accentPurple
                        )

                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            StatusBadge("Synopsis ✓", pv.success)
                            StatusBadge("Prototype ✓", pv.success)
                            StatusBadge("Final Review • Next", pv.warning)
                        }
                    }
                }
            }

            item {
                GlowButton(
                    text = "Edit Contact Details",
                    icon = Icons.Rounded.Edit,
                    onClick = { editingContact = true },
                    modifier = Modifier.fillMaxWidth()
                )
            }
            item {
                Button(
                    onClick = { onExportPersonalPdf(s) },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = pv.accentMagenta.copy(alpha = 0.2f), contentColor = pv.accentMagenta),
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Icon(Icons.Rounded.PictureAsPdf, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Download My Academic Report (PDF)", fontWeight = FontWeight.Bold)
                }
            }
        }

        item {
            OutlinedButton(
                onClick = onOpenSettings,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().height(48.dp)
            ) {
                Icon(Icons.Rounded.Settings, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Theme, 3D Engine, Demo Switcher & Logout")
            }
        }
        item { Spacer(modifier = Modifier.height(16.dp)) }
    }

    if (editingContact && s != null) {
        var phone by remember(s) { mutableStateOf(s.phone) }
        var address by remember(s) { mutableStateOf(s.address) }
        AlertDialog(
            onDismissRequest = { editingContact = false },
            title = { Text("Update Contact Information") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Phone Number") }, singleLine = true)
                    OutlinedTextField(value = address, onValueChange = { address = it }, label = { Text("Address") }, minLines = 2)
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    onUpdateProfile(s, phone, address)
                    editingContact = false
                }) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { editingContact = false }) { Text("Cancel") } }
        )
    }

    if (editingGuardian) {
        var gName by remember(settings.guardianName) { mutableStateOf(settings.guardianName) }
        var gPhone by remember(settings.guardianPhone) { mutableStateOf(settings.guardianPhone) }
        AlertDialog(
            onDismissRequest = { editingGuardian = false },
            title = { Text("Update Guardian Information") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(value = gName, onValueChange = { gName = it }, label = { Text("Guardian Full Name") }, singleLine = true)
                    OutlinedTextField(value = gPhone, onValueChange = { gPhone = it }, label = { Text("Emergency Phone") }, singleLine = true)
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    onUpdateGuardian(gName, gPhone)
                    editingGuardian = false
                }) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { editingGuardian = false }) { Text("Cancel") } }
        )
    }
}

@Composable
private fun ProfileLine(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = PvTheme.colors.textMuted)
        Text(value, style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold))
    }
}
