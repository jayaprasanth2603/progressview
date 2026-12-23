package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.FormatQuote
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.local.DemoDataSeeder
import com.example.data.local.DepartmentEntity
import com.example.data.local.UserRole
import com.example.ui.components.FuturisticBackground
import com.example.ui.components.GlassCard3D
import com.example.ui.components.GlowButton
import com.example.ui.components.StatusBadge
import com.example.ui.theme.DeepIndigoSurface
import com.example.ui.theme.PvTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AuthScreen(
    departments: List<DepartmentEntity>,
    savedEmail: String,
    savedRole: String,
    savedRemember: Boolean,
    isLoading: Boolean,
    authError: String?,
    onLogin: (String, String, UserRole, Boolean) -> Unit,
    onQuickDemo: (UserRole) -> Unit,
    onRegisterStudent: (String, String, String, String, String, Int, Int) -> Unit,
    onClearError: () -> Unit
) {
    val pv = PvTheme.colors
    var isSignUpMode by remember { mutableStateOf(false) }
    var selectedRole by remember {
        mutableStateOf(runCatching { UserRole.valueOf(savedRole) }.getOrDefault(UserRole.STUDENT))
    }
    var email by remember { mutableStateOf(savedEmail) }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var rememberMe by remember { mutableStateOf(savedRemember) }
    var showForgotDialog by remember { mutableStateOf(false) }
    var localValidationError by remember { mutableStateOf<String?>(null) }

    // Inline Sign Up fields
    var regName by remember { mutableStateOf("") }
    var regNo by remember { mutableStateOf("") }
    var regEmail by remember { mutableStateOf("") }
    var regPhone by remember { mutableStateOf("") }
    var regPassword by remember { mutableStateOf("") }
    var regPasswordVisible by remember { mutableStateOf(false) }
    var regSemester by remember { mutableIntStateOf(3) }
    var regDeptId by remember(departments) { mutableIntStateOf(departments.firstOrNull()?.id ?: 0) }
    var deptExpanded by remember { mutableStateOf(false) }

    LaunchedEffect(savedEmail) {
        if (email.isBlank() && savedEmail.isNotBlank()) email = savedEmail
    }
    val displayedError = localValidationError ?: authError

    FuturisticBackground {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding(),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 520.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Hero Banner Card with Quote & Brand Identity
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(DeepIndigoSurface, pv.primaryGlow.copy(alpha = 0.85f), pv.secondaryGlow.copy(alpha = 0.82f))
                            )
                        )
                        .border(1.dp, Color.White.copy(alpha = 0.22f), RoundedCornerShape(24.dp))
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_splash_hero),
                        contentDescription = "ProgressView academic hero artwork",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .matchParentSize()
                            .alpha(0.24f)
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.ic_launcher_art),
                                contentDescription = "ProgressView 3D emblem",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(50.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .border(1.5.dp, Color.White.copy(alpha = 0.65f), RoundedCornerShape(14.dp))
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "PROGRESSVIEW 3D",
                                    style = MaterialTheme.typography.headlineSmall.copy(
                                        fontWeight = FontWeight.ExtraBold,
                                        letterSpacing = 0.8.sp
                                    ),
                                    color = Color.White
                                )
                                Text(
                                    text = "Monitoring & Analyzing Student Academic Success",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(0xFFE0E7FF)
                                )
                            }
                        }

                        // Motivational quote card
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(Color.Black.copy(alpha = 0.24f))
                                .border(1.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(14.dp))
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.FormatQuote,
                                contentDescription = null,
                                tint = pv.accentCyan,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = "Achievements of today are the stepping stones for the future ones.",
                                style = MaterialTheme.typography.bodySmall.copy(fontStyle = FontStyle.Italic),
                                color = Color(0xFFF1F5F9)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                StatusBadge(
                    text = "OFFLINE SECURE • ROLE-BASED AUTH",
                    color = pv.accentCyan,
                    icon = Icons.Rounded.Security
                )
                Spacer(modifier = Modifier.height(14.dp))

                // Main Login / Sign Up Glass Card
                GlassCard3D(
                    modifier = Modifier.fillMaxWidth(),
                    strong = true,
                    accentBorder = pv.primaryGlow.copy(alpha = 0.45f),
                    contentPadding = PaddingValues(18.dp)
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        // Segmented Login / Sign Up Toggle
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(pv.cardInner)
                                .border(1.dp, pv.glassBorder.copy(alpha = 0.4f), RoundedCornerShape(14.dp))
                                .padding(4.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            AuthModeSegment(
                                label = "Login",
                                icon = Icons.Rounded.Lock,
                                selected = !isSignUpMode,
                                enabled = !isLoading,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("auth_mode_login_tab"),
                                onClick = {
                                    isSignUpMode = false
                                    localValidationError = null
                                    onClearError()
                                }
                            )
                            AuthModeSegment(
                                label = "Sign Up",
                                icon = Icons.Rounded.PersonAdd,
                                selected = isSignUpMode,
                                enabled = !isLoading,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("create_student_account_button"),
                                onClick = {
                                    isSignUpMode = true
                                    selectedRole = UserRole.STUDENT
                                    localValidationError = null
                                    onClearError()
                                }
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        AnimatedContent(
                            targetState = isSignUpMode,
                            transitionSpec = { fadeIn() togetherWith fadeOut() },
                            label = "auth_mode_content"
                        ) { signUp ->
                            if (!signUp) {
                                Column(modifier = Modifier.fillMaxWidth()) {
                                    Text(
                                        text = "Select Portal",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        RolePill(
                                            label = "Admin",
                                            icon = Icons.Rounded.AdminPanelSettings,
                                            selected = selectedRole == UserRole.ADMIN,
                                            enabled = !isLoading,
                                            accent = pv.accentMagenta,
                                            modifier = Modifier
                                                .weight(1f)
                                                .testTag("role_admin_tab"),
                                            onClick = {
                                                selectedRole = UserRole.ADMIN
                                                localValidationError = null
                                                onClearError()
                                            }
                                        )
                                        RolePill(
                                            label = "Teacher",
                                            icon = Icons.Rounded.Person,
                                            selected = selectedRole == UserRole.TEACHER,
                                            enabled = !isLoading,
                                            accent = pv.accentPurple,
                                            modifier = Modifier
                                                .weight(1f)
                                                .testTag("role_teacher_tab"),
                                            onClick = {
                                                selectedRole = UserRole.TEACHER
                                                localValidationError = null
                                                onClearError()
                                            }
                                        )
                                        RolePill(
                                            label = "Student",
                                            icon = Icons.Rounded.School,
                                            selected = selectedRole == UserRole.STUDENT,
                                            enabled = !isLoading,
                                            accent = pv.accentCyan,
                                            modifier = Modifier
                                                .weight(1f)
                                                .testTag("role_student_tab"),
                                            onClick = {
                                                selectedRole = UserRole.STUDENT
                                                localValidationError = null
                                                onClearError()
                                            }
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(14.dp))
                                    OutlinedTextField(
                                        value = email,
                                        onValueChange = {
                                            email = it
                                            localValidationError = null
                                            onClearError()
                                        },
                                        enabled = !isLoading,
                                        label = { Text("Username / Email") },
                                        leadingIcon = { Icon(Icons.Rounded.Email, contentDescription = null, tint = pv.primaryGlow) },
                                        singleLine = true,
                                        shape = RoundedCornerShape(14.dp),
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedBorderColor = pv.primaryGlow,
                                            unfocusedBorderColor = pv.glassBorder
                                        ),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("login_email_input")
                                    )

                                    Spacer(modifier = Modifier.height(10.dp))
                                    OutlinedTextField(
                                        value = password,
                                        onValueChange = {
                                            password = it
                                            localValidationError = null
                                            onClearError()
                                        },
                                        enabled = !isLoading,
                                        label = { Text("Password") },
                                        leadingIcon = { Icon(Icons.Rounded.Lock, contentDescription = null, tint = pv.primaryGlow) },
                                        trailingIcon = {
                                            IconButton(onClick = { passwordVisible = !passwordVisible }) {
                                                Icon(
                                                    imageVector = if (passwordVisible) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                                    contentDescription = if (passwordVisible) "Hide password" else "Show password"
                                                )
                                            }
                                        },
                                        visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                                        singleLine = true,
                                        shape = RoundedCornerShape(14.dp),
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedBorderColor = pv.primaryGlow,
                                            unfocusedBorderColor = pv.glassBorder
                                        ),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("login_password_input")
                                    )

                                    Spacer(modifier = Modifier.height(6.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(8.dp))
                                                .clickable { rememberMe = !rememberMe }
                                                .padding(end = 6.dp)
                                        ) {
                                            Checkbox(
                                                checked = rememberMe,
                                                onCheckedChange = { rememberMe = it },
                                                colors = CheckboxDefaults.colors(checkedColor = pv.primaryGlow)
                                            )
                                            Text(
                                                text = "Remember me",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        TextButton(onClick = { showForgotDialog = true }) {
                                            Text(
                                                text = "Forgot password?",
                                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                                color = pv.primaryGlow
                                            )
                                        }
                                    }

                                    if (!displayedError.isNullOrBlank()) {
                                        ErrorCallout(displayedError)
                                    }

                                    Spacer(modifier = Modifier.height(12.dp))
                                    GlowButton(
                                        text = if (isLoading) "Signing in..." else "Sign In to ${selectedRole.label} Portal",
                                        icon = Icons.Rounded.Lock,
                                        loading = isLoading,
                                        onClick = {
                                            if (email.trim().isEmpty() || password.isEmpty()) {
                                                localValidationError = "Please enter both username/email and password."
                                            } else {
                                                localValidationError = null
                                                onLogin(email.trim(), password, selectedRole, rememberMe)
                                            }
                                        },
                                        testTag = "login_submit_button",
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            } else {
                                // Inline Student Sign Up Form
                                Column(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Text(
                                        text = "Create your Student Portal account",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    OutlinedTextField(
                                        value = regName,
                                        onValueChange = { regName = it; localValidationError = null; onClearError() },
                                        enabled = !isLoading,
                                        label = { Text("Full Name") },
                                        leadingIcon = { Icon(Icons.Rounded.Person, contentDescription = null, tint = pv.primaryGlow) },
                                        singleLine = true,
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    OutlinedTextField(
                                        value = regNo,
                                        onValueChange = { regNo = it; localValidationError = null; onClearError() },
                                        enabled = !isLoading,
                                        label = { Text("Register No (e.g. 24BCA020)") },
                                        leadingIcon = { Icon(Icons.Rounded.Badge, contentDescription = null, tint = pv.primaryGlow) },
                                        singleLine = true,
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    OutlinedTextField(
                                        value = regEmail,
                                        onValueChange = { regEmail = it; localValidationError = null; onClearError() },
                                        enabled = !isLoading,
                                        label = { Text("Email") },
                                        leadingIcon = { Icon(Icons.Rounded.Email, contentDescription = null, tint = pv.primaryGlow) },
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                                        singleLine = true,
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    OutlinedTextField(
                                        value = regPhone,
                                        onValueChange = { regPhone = it; localValidationError = null; onClearError() },
                                        enabled = !isLoading,
                                        label = { Text("Phone Number") },
                                        leadingIcon = { Icon(Icons.Rounded.Phone, contentDescription = null, tint = pv.primaryGlow) },
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                        singleLine = true,
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    OutlinedTextField(
                                        value = regPassword,
                                        onValueChange = { regPassword = it; localValidationError = null; onClearError() },
                                        enabled = !isLoading,
                                        label = { Text("Password (min 6 chars)") },
                                        leadingIcon = { Icon(Icons.Rounded.Lock, contentDescription = null, tint = pv.primaryGlow) },
                                        trailingIcon = {
                                            IconButton(onClick = { regPasswordVisible = !regPasswordVisible }) {
                                                Icon(
                                                    if (regPasswordVisible) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                                    contentDescription = if (regPasswordVisible) "Hide password" else "Show password"
                                                )
                                            }
                                        },
                                        visualTransformation = if (regPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                                        singleLine = true,
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    if (departments.isNotEmpty()) {
                                        ExposedDropdownMenuBox(
                                            expanded = deptExpanded,
                                            onExpandedChange = { deptExpanded = it }
                                        ) {
                                            OutlinedTextField(
                                                value = departments.find { it.id == regDeptId }?.let { "${it.code} — ${it.name}" } ?: "Select Department",
                                                onValueChange = {},
                                                readOnly = true,
                                                label = { Text("Department") },
                                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = deptExpanded) },
                                                shape = RoundedCornerShape(14.dp),
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                                            )
                                            ExposedDropdownMenu(expanded = deptExpanded, onDismissRequest = { deptExpanded = false }) {
                                                departments.forEach { d ->
                                                    DropdownMenuItem(
                                                        text = { Text("${d.code} — ${d.name}") },
                                                        onClick = {
                                                            regDeptId = d.id
                                                            deptExpanded = false
                                                        }
                                                    )
                                                }
                                            }
                                        }
                                    } else {
                                        Text(
                                            text = "Departments are still loading. Please wait a moment.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = pv.warning
                                        )
                                    }
                                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Text("Semester", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            listOf(1, 2, 3, 4, 5, 6).forEach { sem ->
                                                val selected = regSemester == sem
                                                Surface(
                                                    onClick = { regSemester = sem },
                                                    shape = RoundedCornerShape(10.dp),
                                                    color = if (selected) pv.primaryGlow else pv.cardInner,
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .height(48.dp)
                                                ) {
                                                    Box(contentAlignment = Alignment.Center) {
                                                        Text(
                                                            text = "$sem",
                                                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                                            color = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }

                                    if (!displayedError.isNullOrBlank()) {
                                        ErrorCallout(displayedError)
                                    }

                                    Spacer(modifier = Modifier.height(4.dp))
                                    GlowButton(
                                        text = if (isLoading) "Creating Account..." else "Create Student Account",
                                        icon = Icons.Rounded.PersonAdd,
                                        loading = isLoading,
                                        onClick = {
                                            val validDeptId = if (regDeptId > 0) regDeptId else departments.firstOrNull()?.id ?: 0
                                            when {
                                                regName.trim().length < 2 -> localValidationError = "Please enter your full name."
                                                regNo.trim().length < 4 -> localValidationError = "Please enter a valid register number."
                                                !regEmail.contains("@") -> localValidationError = "Please enter a valid email address."
                                                regPassword.length < 6 -> localValidationError = "Password must be at least 6 characters."
                                                validDeptId <= 0 -> localValidationError = "Please wait for departments to load."
                                                else -> {
                                                    localValidationError = null
                                                    onRegisterStudent(
                                                        regName.trim(),
                                                        regNo.trim(),
                                                        regEmail.trim(),
                                                        regPhone.trim(),
                                                        regPassword,
                                                        validDeptId,
                                                        regSemester
                                                    )
                                                }
                                            }
                                        },
                                        testTag = "signup_submit_button",
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Dashed Demo Accounts (1-Click Launch) Box matching the pasted design
                Box(modifier = Modifier.fillMaxWidth()) {
                    val borderColor = pv.primaryGlow.copy(alpha = 0.55f)
                    Canvas(modifier = Modifier.matchParentSize()) {
                        drawRoundRect(
                            color = borderColor,
                            cornerRadius = CornerRadius(18.dp.toPx(), 18.dp.toPx()),
                            style = Stroke(
                                width = 1.5.dp.toPx(),
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f), 0f)
                            )
                        )
                    }
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(pv.glassSurface.copy(alpha = 0.85f))
                            .padding(16.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Demo Accounts (1-Click)",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            StatusBadge(text = "ONE-TAP", color = pv.success)
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Explore any portal immediately with pre-seeded sample academic records.",
                            style = MaterialTheme.typography.bodySmall,
                            color = pv.textMuted
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            DemoQuickButton(
                                title = "Admin",
                                subtitle = "Control Center",
                                color = pv.accentMagenta,
                                enabled = !isLoading,
                                onClick = {
                                    localValidationError = null
                                    onQuickDemo(UserRole.ADMIN)
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("demo_admin_button")
                            )
                            DemoQuickButton(
                                title = "Teacher",
                                subtitle = "Dr. Meena",
                                color = pv.accentPurple,
                                enabled = !isLoading,
                                onClick = {
                                    localValidationError = null
                                    onQuickDemo(UserRole.TEACHER)
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("demo_teacher_button")
                            )
                            DemoQuickButton(
                                title = "Student",
                                subtitle = "Jayaprasanth",
                                color = pv.accentCyan,
                                enabled = !isLoading,
                                onClick = {
                                    localValidationError = null
                                    onQuickDemo(UserRole.STUDENT)
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("demo_student_button")
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }

    if (showForgotDialog) {
        AlertDialog(
            onDismissRequest = { showForgotDialog = false },
            title = { Text("Reset Password & Demo Info") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "In this offline build, passwords are stored using salted SHA-256 hashes. Contact an Admin to reset an account password, or sign in with these demo accounts:",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Text("Admin: ${DemoDataSeeder.DEMO_ADMIN_TEST_EMAIL} / ${DemoDataSeeder.DEMO_ADMIN_PASS}", style = MaterialTheme.typography.labelMedium)
                    Text("Teacher: ${DemoDataSeeder.DEMO_TEACHER_TEST_EMAIL} / ${DemoDataSeeder.DEMO_TEACHER_PASS}", style = MaterialTheme.typography.labelMedium)
                    Text("Student: ${DemoDataSeeder.DEMO_STUDENT_TEST_EMAIL} / ${DemoDataSeeder.DEMO_STUDENT_PASS}", style = MaterialTheme.typography.labelMedium)
                    Text(
                        "Legacy aliases supported: ${DemoDataSeeder.DEMO_ADMIN_EMAIL}, ${DemoDataSeeder.DEMO_TEACHER_EMAIL}, ${DemoDataSeeder.DEMO_STUDENT_EMAIL}.",
                        style = MaterialTheme.typography.bodySmall,
                        color = pv.textMuted
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { showForgotDialog = false }) { Text("Close") }
            }
        )
    }
}

@Composable
private fun ErrorCallout(message: String) {
    val pv = PvTheme.colors
    Spacer(modifier = Modifier.height(8.dp))
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(pv.danger.copy(alpha = 0.14f))
            .border(1.dp, pv.danger.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
            .padding(horizontal = 12.dp, vertical = 10.dp)
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodySmall,
            color = pv.danger
        )
    }
}

@Composable
private fun AuthModeSegment(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    enabled: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val pv = PvTheme.colors
    Surface(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(11.dp),
        color = if (selected) pv.primaryGlow else Color.Transparent,
        modifier = modifier.height(48.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) Color.White else pv.textMuted,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = if (selected) Color.White else pv.textMuted
            )
        }
    }
}

@Composable
private fun RolePill(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    enabled: Boolean = true,
    accent: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val pv = PvTheme.colors
    Surface(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(14.dp),
        color = if (selected) accent.copy(alpha = if (pv.isDark) 0.24f else 0.14f) else pv.cardInner,
        modifier = modifier
            .height(62.dp)
            .border(
                width = if (selected) 1.5.dp else 1.dp,
                color = if (selected) accent else pv.glassBorder.copy(alpha = 0.45f),
                shape = RoundedCornerShape(14.dp)
            )
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (selected) accent else pv.textMuted,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                    fontSize = 11.sp
                ),
                color = if (selected) MaterialTheme.colorScheme.onSurface else pv.textMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun DemoQuickButton(
    title: String,
    subtitle: String,
    color: Color,
    enabled: Boolean = true,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(14.dp),
        color = Color.Transparent,
        modifier = modifier
            .height(58.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(
                Brush.verticalGradient(
                    listOf(color.copy(alpha = if (enabled) 0.20f else 0.08f), color.copy(alpha = if (enabled) 0.07f else 0.03f))
                )
            )
            .border(1.dp, color.copy(alpha = if (enabled) 0.55f else 0.25f), RoundedCornerShape(14.dp))
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = color, modifier = Modifier.size(15.dp))
                Spacer(modifier = Modifier.width(2.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp, fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1
                )
            }
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                color = color,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
