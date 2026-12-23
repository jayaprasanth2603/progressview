package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.Analytics
import androidx.compose.material.icons.rounded.Assessment
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.FactCheck
import androidx.compose.material.icons.rounded.Grading
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.ManageAccounts
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Work
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.local.UserEntity
import com.example.data.local.UserRole
import com.example.ui.admin.AdminAnalyticsTab
import com.example.ui.admin.AdminDashboardTab
import com.example.ui.admin.AdminManagementTab
import com.example.ui.admin.AdminReportsTab
import com.example.ui.components.FuturisticBackground
import com.example.ui.components.StatusBadge
import com.example.ui.components.ToastBanner
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.NotificationsScreen
import com.example.ui.screens.SettingsPanelContent
import com.example.ui.screens.SplashScreen
import com.example.ui.student.StudentAcademicsTab
import com.example.ui.student.StudentAttendanceTab
import com.example.ui.student.StudentDashboardTab
import com.example.ui.student.StudentPlacementTab
import com.example.ui.student.StudentProfileTab
import com.example.ui.teacher.TeacherAttendanceTab
import com.example.ui.teacher.TeacherDashboardTab
import com.example.ui.teacher.TeacherMarksTab
import com.example.ui.teacher.TeacherStudentsTab
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.foundation.layout.widthIn
import androidx.compose.ui.text.style.TextAlign
import com.example.BuildConfig
import com.example.ui.theme.ProgressViewTheme
import com.example.ui.theme.PvTheme
import com.example.viewmodel.ProgressViewModel
import kotlin.math.roundToInt

private data class NavTabItem(
    val label: String,
    val icon: ImageVector,
    val testTag: String
)

@Composable
fun ProgressViewApp(vm: ProgressViewModel) {
    val settings by vm.settings.collectAsStateWithLifecycle()
    val dataState by vm.dataState.collectAsStateWithLifecycle()
    val currentUser by vm.currentUser.collectAsStateWithLifecycle()
    val authLoading by vm.authLoading.collectAsStateWithLifecycle()
    val authError by vm.authError.collectAsStateWithLifecycle()
    val globalError by vm.globalError.collectAsStateWithLifecycle()
    val debugErrorDetail by vm.debugErrorDetail.collectAsStateWithLifecycle()
    val toast by vm.toast.collectAsStateWithLifecycle()
    val showSplash by vm.showSplash.collectAsStateWithLifecycle()

    LaunchedEffect(settings.splashEnabled, showSplash, globalError) {
        if (globalError == null && showSplash && !settings.splashEnabled && dataState.isReady) {
            vm.completeSplash()
        }
    }

    ProgressViewTheme(
        themeMode = settings.themeMode,
        accentPreset = settings.accentPreset,
        performanceMode = settings.performanceMode,
        reducedMotion = settings.reducedMotion
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            AnimatedContent(
                targetState = when {
                    globalError != null -> "ERROR"
                    showSplash && settings.splashEnabled -> "SPLASH"
                    currentUser == null -> "AUTH"
                    else -> "PORTAL_${currentUser?.role}"
                },
                transitionSpec = { fadeIn(tween(320)) togetherWith fadeOut(tween(240)) },
                label = "root_route"
            ) { screenKey ->
                when {
                    screenKey == "ERROR" -> {
                        GlobalErrorScreen(
                            message = globalError ?: "Something went wrong.",
                            debugDetail = if (BuildConfig.DEBUG) debugErrorDetail else null,
                            onRetry = vm::retryInitialization,
                            onGoToLogin = vm::recoverToLogin
                        )
                    }
                    screenKey == "SPLASH" -> {
                        SplashScreen(
                            isReady = dataState.isReady,
                            onFinished = vm::completeSplash
                        )
                    }
                    screenKey == "AUTH" || currentUser == null -> {
                        AuthScreen(
                            departments = dataState.departments,
                            savedEmail = settings.savedEmail,
                            savedRole = settings.savedRole,
                            savedRemember = settings.rememberMe,
                            isLoading = authLoading,
                            authError = authError,
                            onLogin = vm::login,
                            onQuickDemo = vm::quickDemoSwitch,
                            onRegisterStudent = vm::registerStudent,
                            onClearError = vm::clearAuthError
                        )
                    }
                    else -> {
                        val activeUser = currentUser
                        if (activeUser != null) {
                            PortalShell(
                                user = activeUser,
                                vm = vm
                            )
                        }
                    }
                }
            }

            // Global Floating Toast Feedback
            AnimatedVisibility(
                visible = toast != null,
                enter = slideInVertically { -it } + fadeIn(),
                exit = slideOutVertically { -it } + fadeOut(),
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .safeDrawingPadding()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                toast?.let { t ->
                    ToastBanner(
                        message = t.text,
                        isError = t.isError,
                        onDismiss = vm::dismissToast
                    )
                }
            }
        }
    }
}

@Composable
private fun PortalShell(
    user: UserEntity,
    vm: ProgressViewModel
) {
    val context = LocalContext.current
    val pv = PvTheme.colors
    val dataState by vm.dataState.collectAsStateWithLifecycle()
    val settings by vm.settings.collectAsStateWithLifecycle()

    val role = remember(user.role) {
        runCatching { UserRole.valueOf(user.role) }.getOrDefault(UserRole.STUDENT)
    }

    val navItems = remember(role) {
        when (role) {
            UserRole.ADMIN -> listOf(
                NavTabItem("Dashboard", Icons.Rounded.Dashboard, "nav_admin_dashboard"),
                NavTabItem("Manage", Icons.Rounded.ManageAccounts, "nav_admin_manage"),
                NavTabItem("Analytics", Icons.Rounded.Analytics, "nav_admin_analytics"),
                NavTabItem("Reports", Icons.Rounded.Assessment, "nav_admin_reports"),
                NavTabItem("Settings", Icons.Rounded.Settings, "nav_admin_settings")
            )
            UserRole.TEACHER -> listOf(
                NavTabItem("Home", Icons.Rounded.Home, "nav_teacher_home"),
                NavTabItem("Students", Icons.Rounded.Groups, "nav_teacher_students"),
                NavTabItem("Attendance", Icons.Rounded.FactCheck, "nav_teacher_attendance"),
                NavTabItem("Marks", Icons.Rounded.Grading, "nav_teacher_marks"),
                NavTabItem("Profile", Icons.Rounded.Person, "nav_teacher_profile")
            )
            UserRole.STUDENT -> listOf(
                NavTabItem("Home", Icons.Rounded.Home, "nav_student_home"),
                NavTabItem("Academics", Icons.Rounded.School, "nav_student_academics"),
                NavTabItem("Attendance", Icons.Rounded.FactCheck, "nav_student_attendance"),
                NavTabItem("Placement", Icons.Rounded.Work, "nav_student_placement"),
                NavTabItem("Profile", Icons.Rounded.Person, "nav_student_profile")
            )
        }
    }

    var activeTab by remember(role) { mutableIntStateOf(0) }
    var showNotificationsOverlay by remember(role) { mutableStateOf(false) }
    var showSettingsOverlay by remember(role) { mutableStateOf(false) }
    var sidebarExpanded by remember { mutableStateOf(true) }

    BackHandler(enabled = showNotificationsOverlay || showSettingsOverlay || activeTab != 0) {
        when {
            showNotificationsOverlay -> showNotificationsOverlay = false
            showSettingsOverlay -> showSettingsOverlay = false
            activeTab != 0 -> activeTab = 0
        }
    }

    val roleColor = when (role) {
        UserRole.ADMIN -> pv.accentMagenta
        UserRole.TEACHER -> pv.accentPurple
        UserRole.STUDENT -> pv.accentCyan
    }

    val unreadCount = remember(dataState.notifications, role) {
        dataState.notifications.count {
            !it.isRead && (role == UserRole.ADMIN || it.targetRole == "ALL" || it.targetRole == role.name)
        }
    }

    val linkedStudent = remember(dataState.students, user.linkedEntityId) {
        val id = user.linkedEntityId
        if (id != null) dataState.studentById(id) else null
    }
    val linkedTeacher = remember(dataState.teachers, user.linkedEntityId) {
        val id = user.linkedEntityId
        if (id != null) dataState.teachers.find { it.id == id } else null
    }

    val contentBlock: @Composable (Modifier) -> Unit = { mod ->
        when {
            showNotificationsOverlay -> {
                NotificationsScreen(
                    notifications = dataState.notifications,
                    role = role,
                    canBroadcast = role == UserRole.ADMIN || role == UserRole.TEACHER,
                    onMarkRead = vm::markNotificationRead,
                    onMarkAllRead = vm::markAllNotificationsRead,
                    onPostNotification = vm::postNotification,
                    modifier = mod
                )
            }
            showSettingsOverlay -> {
                SettingsPanelContent(
                    settings = settings,
                    currentRole = role,
                    onThemeChange = vm::setThemeMode,
                    onAccentChange = vm::setAccentPreset,
                    onPerfChange = vm::setPerformanceMode,
                    onSplashToggle = vm::setSplashEnabled,
                    onReducedMotionToggle = vm::setReducedMotion,
                    onSwitchRoleDemo = vm::quickDemoSwitch,
                    onResetDemoData = vm::resetDemoData,
                    onLogout = vm::logout,
                    modifier = mod
                )
            }
            role == UserRole.ADMIN -> when (activeTab) {
                0 -> AdminDashboardTab(
                    state = dataState,
                    adminName = user.displayName,
                    onNavigateManage = { activeTab = 1 },
                    onNavigateAnalytics = { activeTab = 2 },
                    onNavigateReports = { activeTab = 3 },
                    onOpenNotifications = { showNotificationsOverlay = true },
                    onNotifyAtRiskStudent = vm::sendEarlyWarningAlert,
                    onNotifyAllAtRisk = vm::sendBulkEarlyWarningAlerts,
                    modifier = mod
                )
                1 -> AdminManagementTab(
                    state = dataState,
                    onSaveStudent = vm::saveStudent,
                    onDeleteStudent = vm::deleteStudent,
                    onSaveTeacher = vm::saveTeacher,
                    onDeleteTeacher = vm::deleteTeacher,
                    onSaveDepartment = vm::saveDepartment,
                    onDeleteDepartment = vm::deleteDepartment,
                    onSaveSubject = vm::saveSubject,
                    onDeleteSubject = vm::deleteSubject,
                    onSavePlacement = vm::savePlacement,
                    onDeletePlacement = vm::deletePlacement,
                    onToggleUserActive = vm::toggleUserActive,
                    modifier = mod
                )
                2 -> AdminAnalyticsTab(state = dataState, modifier = mod)
                3 -> AdminReportsTab(
                    state = dataState,
                    onExport = { title, sub, headers, rows, asPdf ->
                        vm.exportReport(context, title, sub, headers, rows, asPdf)
                    },
                    modifier = mod
                )
                4 -> SettingsPanelContent(
                    settings = settings,
                    currentRole = role,
                    onThemeChange = vm::setThemeMode,
                    onAccentChange = vm::setAccentPreset,
                    onPerfChange = vm::setPerformanceMode,
                    onSplashToggle = vm::setSplashEnabled,
                    onReducedMotionToggle = vm::setReducedMotion,
                    onSwitchRoleDemo = vm::quickDemoSwitch,
                    onResetDemoData = vm::resetDemoData,
                    onLogout = vm::logout,
                    modifier = mod
                )
                else -> RouteNotFoundFallback(onGoHome = { activeTab = 0 }, modifier = mod)
            }
            role == UserRole.TEACHER -> when (activeTab) {
                0 -> TeacherDashboardTab(
                    state = dataState,
                    teacher = linkedTeacher,
                    verifiedNoteIds = settings.verifiedNoteIds,
                    onToggleVerifyNote = vm::toggleVerifyNote,
                    onGoStudents = { activeTab = 1 },
                    onGoAttendance = { activeTab = 2 },
                    onGoMarks = { activeTab = 3 },
                    onOpenNotifications = { showNotificationsOverlay = true },
                    modifier = mod
                )
                1 -> TeacherStudentsTab(state = dataState, teacher = linkedTeacher, modifier = mod)
                2 -> TeacherAttendanceTab(
                    state = dataState,
                    teacher = linkedTeacher,
                    onSaveAttendance = vm::saveAttendanceBatch,
                    modifier = mod
                )
                3 -> TeacherMarksTab(
                    state = dataState,
                    teacher = linkedTeacher,
                    onSaveMarks = vm::saveMarks,
                    modifier = mod
                )
                4 -> SettingsPanelContent(
                    settings = settings,
                    currentRole = role,
                    onThemeChange = vm::setThemeMode,
                    onAccentChange = vm::setAccentPreset,
                    onPerfChange = vm::setPerformanceMode,
                    onSplashToggle = vm::setSplashEnabled,
                    onReducedMotionToggle = vm::setReducedMotion,
                    onSwitchRoleDemo = vm::quickDemoSwitch,
                    onResetDemoData = vm::resetDemoData,
                    onLogout = vm::logout,
                    modifier = mod
                )
                else -> RouteNotFoundFallback(onGoHome = { activeTab = 0 }, modifier = mod)
            }
            else -> when (activeTab) {
                0 -> StudentDashboardTab(
                    state = dataState,
                    student = linkedStudent,
                    settings = settings,
                    onLogTodayStreak = vm::logTodayStreak,
                    onLogStudyHours = vm::logStudyHours,
                    onSaveGoalTargets = vm::updateGoalTargets,
                    onToggleJoinRoom = vm::toggleJoinRoom,
                    onCreateStudyRoom = vm::createStudyRoom,
                    onToggleUpvoteQuestion = vm::toggleUpvoteQuestion,
                    onPostPeerQuestion = vm::postPeerQuestion,
                    onGoAcademics = { activeTab = 1 },
                    onGoAttendance = { activeTab = 2 },
                    onGoPlacement = { activeTab = 3 },
                    onOpenNotifications = { showNotificationsOverlay = true },
                    modifier = mod
                )
                1 -> StudentAcademicsTab(state = dataState, student = linkedStudent, modifier = mod)
                2 -> StudentAttendanceTab(state = dataState, student = linkedStudent, modifier = mod)
                3 -> StudentPlacementTab(
                    state = dataState,
                    student = linkedStudent,
                    prepDone = settings.prepChecklistDone,
                    onTogglePrep = vm::togglePrepTask,
                    onToggleApply = vm::togglePlacementApplication,
                    modifier = mod
                )
                4 -> StudentProfileTab(
                    state = dataState,
                    student = linkedStudent,
                    settings = settings,
                    onUpdateProfile = vm::updateStudentProfile,
                    onUpdateGuardian = vm::updateGuardianInfo,
                    onExportPersonalPdf = { s ->
                        val rows = dataState.marks.filter { it.studentId == s.id }.map { m ->
                            val sub = dataState.subjectById(m.subjectId)
                            val pct = if (m.overallPercentage.isFinite()) m.overallPercentage.roundToInt() else 0
                            listOf(
                                sub?.code ?: "SUB",
                                "${m.internal1}/25",
                                "${m.internal2}/25",
                                "${m.modelExam}/75",
                                "${m.universityExam}/75",
                                "$pct% (${m.grade})"
                            )
                        }
                        vm.exportReport(
                            context,
                            "${s.name} Progress Report",
                            "${s.registerNo} • ${dataState.departmentName(s.departmentId)} Sem ${s.semester}",
                            listOf("Subject", "Int 1", "Int 2", "Model", "Univ", "Overall"),
                            rows,
                            true
                        )
                    },
                    onOpenSettings = { showSettingsOverlay = true },
                    modifier = mod
                )
                else -> RouteNotFoundFallback(onGoHome = { activeTab = 0 }, modifier = mod)
            }
        }
    }

    FuturisticBackground {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val isExpanded = maxWidth >= 840.dp

            if (isExpanded) {
                // Desktop / Tablet Adaptive 3D Collapsible Sidebar Layout
                val sidebarWidth by animateDpAsState(if (sidebarExpanded) 232.dp else 76.dp, label = "sidebar_w")
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .safeDrawingPadding()
                ) {
                    Column(
                        modifier = Modifier
                            .width(sidebarWidth)
                            .fillMaxHeight()
                            .background(pv.glassSurfaceStrong)
                            .border(width = 1.dp, color = pv.glassBorder.copy(alpha = 0.35f))
                            .padding(vertical = 14.dp, horizontal = 10.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = if (sidebarExpanded) Arrangement.spacedBy(10.dp) else Arrangement.Center,
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp)
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.ic_launcher_art),
                                    contentDescription = "Logo",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.size(36.dp).clip(RoundedCornerShape(10.dp))
                                )
                                if (sidebarExpanded) {
                                    Column {
                                        Text("PROGRESSVIEW", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold), maxLines = 1)
                                        Text("3D • ${role.label}", style = MaterialTheme.typography.labelSmall, color = roleColor)
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            navItems.forEachIndexed { idx, item ->
                                val selected = activeTab == idx && !showNotificationsOverlay && !showSettingsOverlay
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(if (selected) roleColor.copy(alpha = 0.2f) else Color.Transparent)
                                        .border(
                                            1.dp,
                                            if (selected) roleColor.copy(alpha = 0.6f) else Color.Transparent,
                                            RoundedCornerShape(14.dp)
                                        )
                                        .clickable {
                                            showNotificationsOverlay = false
                                            showSettingsOverlay = false
                                            activeTab = idx
                                        }
                                        .padding(horizontal = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = if (sidebarExpanded) Arrangement.Start else Arrangement.Center
                                ) {
                                    Icon(item.icon, contentDescription = item.label, tint = if (selected) roleColor else pv.textMuted)
                                    if (sidebarExpanded) {
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Text(
                                            text = item.label,
                                            style = MaterialTheme.typography.labelLarge,
                                            color = if (selected) MaterialTheme.colorScheme.onSurface else pv.textMuted,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            IconButton(
                                onClick = { sidebarExpanded = !sidebarExpanded },
                                modifier = Modifier.align(Alignment.CenterHorizontally)
                            ) {
                                Icon(
                                    if (sidebarExpanded) Icons.Rounded.ChevronLeft else Icons.Rounded.ChevronRight,
                                    contentDescription = "Toggle sidebar"
                                )
                            }
                            IconButton(
                                onClick = vm::logout,
                                modifier = Modifier.align(Alignment.CenterHorizontally)
                            ) {
                                Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = "Logout", tint = pv.danger)
                            }
                        }
                    }

                    Column(modifier = Modifier.weight(1f).fillMaxHeight()) {
                        PortalTopBar(
                            title = when {
                                showNotificationsOverlay -> "Notifications"
                                showSettingsOverlay -> "Settings"
                                else -> navItems.getOrNull(activeTab)?.label ?: role.label
                            },
                            role = role,
                            roleColor = roleColor,
                            unreadCount = unreadCount,
                            showBack = showNotificationsOverlay || showSettingsOverlay,
                            onBack = { showNotificationsOverlay = false; showSettingsOverlay = false },
                            onOpenNotifications = { showSettingsOverlay = false; showNotificationsOverlay = !showNotificationsOverlay },
                            onOpenSettings = { showNotificationsOverlay = false; showSettingsOverlay = !showSettingsOverlay }
                        )
                        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                            contentBlock(Modifier.fillMaxSize())
                        }
                    }
                }
            } else {
                // Mobile Android Layout with Top Bar & Bottom NavigationBar
                Scaffold(
                    containerColor = Color.Transparent,
                    contentWindowInsets = WindowInsets(0, 0, 0, 0),
                    topBar = {
                        Box(modifier = Modifier.windowInsetsPadding(WindowInsets.statusBars)) {
                            PortalTopBar(
                                title = when {
                                    showNotificationsOverlay -> "Notifications"
                                    showSettingsOverlay -> "Settings"
                                    else -> navItems.getOrNull(activeTab)?.label ?: role.label
                                },
                                role = role,
                                roleColor = roleColor,
                                unreadCount = unreadCount,
                                showBack = showNotificationsOverlay || showSettingsOverlay,
                                onBack = { showNotificationsOverlay = false; showSettingsOverlay = false },
                                onOpenNotifications = { showSettingsOverlay = false; showNotificationsOverlay = !showNotificationsOverlay },
                                onOpenSettings = { showNotificationsOverlay = false; showSettingsOverlay = !showSettingsOverlay }
                            )
                        }
                    },
                    bottomBar = {
                        Surface(
                            color = pv.glassSurfaceStrong,
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(width = 0.5.dp, color = pv.glassBorder.copy(alpha = 0.45f))
                        ) {
                            NavigationBar(
                                containerColor = Color.Transparent,
                                windowInsets = WindowInsets.navigationBars
                            ) {
                                navItems.forEachIndexed { idx, item ->
                                    val selected = activeTab == idx && !showNotificationsOverlay && !showSettingsOverlay
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = {
                                            showNotificationsOverlay = false
                                            showSettingsOverlay = false
                                            activeTab = idx
                                        },
                                        icon = { Icon(item.icon, contentDescription = item.label) },
                                        label = {
                                            Text(
                                                text = item.label,
                                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        },
                                        colors = NavigationBarItemDefaults.colors(
                                            selectedIconColor = roleColor,
                                            selectedTextColor = roleColor,
                                            indicatorColor = roleColor.copy(alpha = 0.18f),
                                            unselectedIconColor = pv.textMuted,
                                            unselectedTextColor = pv.textMuted
                                        ),
                                        modifier = Modifier.testTag(item.testTag)
                                    )
                                }
                            }
                        }
                    }
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        contentBlock(Modifier.fillMaxSize())
                    }
                }
            }
        }
    }
}

@Composable
private fun PortalTopBar(
    title: String,
    role: UserRole,
    roleColor: Color,
    unreadCount: Int,
    showBack: Boolean,
    onBack: () -> Unit,
    onOpenNotifications: () -> Unit,
    onOpenSettings: () -> Unit
) {
    val pv = PvTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
            if (showBack) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                }
            } else {
                Image(
                    painter = painterResource(id = R.drawable.ic_launcher_art),
                    contentDescription = "ProgressView 3D",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .border(1.dp, roleColor.copy(alpha = 0.6f), RoundedCornerShape(10.dp))
                )
                Spacer(modifier = Modifier.width(10.dp))
            }
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "ProgressView 3D • ${role.label}",
                    style = MaterialTheme.typography.labelSmall,
                    color = roleColor
                )
            }
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            Box {
                IconButton(onClick = onOpenNotifications, modifier = Modifier.testTag("topbar_notifications_button")) {
                    Icon(Icons.Rounded.Notifications, contentDescription = "Notifications", tint = MaterialTheme.colorScheme.onSurface)
                }
                if (unreadCount > 0) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(top = 8.dp, end = 8.dp)
                            .size(16.dp)
                            .clip(CircleShape)
                            .background(pv.accentMagenta),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = unreadCount.coerceAtMost(9).toString(),
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontWeight = FontWeight.Bold),
                            color = Color.White
                        )
                    }
                }
            }
            IconButton(onClick = onOpenSettings, modifier = Modifier.testTag("topbar_settings_button")) {
                Icon(Icons.Rounded.Settings, contentDescription = "Settings", tint = MaterialTheme.colorScheme.onSurface)
            }
        }
    }
}

@Composable
private fun GlobalErrorScreen(
    message: String,
    debugDetail: String?,
    onRetry: () -> Unit,
    onGoToLogin: () -> Unit
) {
    val pv = PvTheme.colors
    FuturisticBackground {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 420.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(pv.glassSurfaceStrong)
                    .border(1.dp, pv.danger.copy(alpha = 0.5f), RoundedCornerShape(24.dp))
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.ErrorOutline,
                    contentDescription = "Error",
                    tint = pv.danger,
                    modifier = Modifier.size(48.dp)
                )
                Text(
                    text = "Something went wrong",
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = message,
                    style = MaterialTheme.typography.bodyMedium,
                    color = pv.textMuted,
                    textAlign = TextAlign.Center
                )
                if (!debugDetail.isNullOrBlank()) {
                    Text(
                        text = debugDetail,
                        style = MaterialTheme.typography.labelSmall,
                        color = pv.warning,
                        textAlign = TextAlign.Center
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onGoToLogin,
                        modifier = Modifier.weight(1f).testTag("error_go_login_button")
                    ) {
                        Text("Go to Login")
                    }
                    Button(
                        onClick = onRetry,
                        modifier = Modifier.weight(1f).testTag("error_retry_button")
                    ) {
                        Text("Retry")
                    }
                }
            }
        }
    }
}

@Composable
private fun RouteNotFoundFallback(
    onGoHome: () -> Unit,
    modifier: Modifier = Modifier
) {
    val pv = PvTheme.colors
    Box(
        modifier = modifier.fillMaxSize().padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(Icons.Rounded.ErrorOutline, contentDescription = "Page not found", tint = pv.warning, modifier = Modifier.size(40.dp))
            Text("Page not found", style = MaterialTheme.typography.titleLarge)
            Text("The requested view is unavailable.", style = MaterialTheme.typography.bodyMedium, color = pv.textMuted)
            Button(onClick = onGoHome) { Text("Back to Home") }
        }
    }
}
