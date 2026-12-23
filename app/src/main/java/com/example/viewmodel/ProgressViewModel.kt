package com.example.viewmodel

import android.app.Application
import android.content.Context
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.export.ReportExporter
import com.example.data.local.AchievementEntity
import com.example.data.local.AttendanceEntity
import com.example.data.local.AttendanceStatus
import com.example.data.local.AuditLogEntity
import com.example.data.local.DemoDataSeeder
import com.example.data.local.DepartmentEntity
import com.example.data.local.MarksEntity
import com.example.data.local.NotificationEntity
import com.example.data.local.PlacementEntity
import com.example.data.local.ProgressViewDatabase
import com.example.data.local.StudentEntity
import com.example.data.local.SubjectEntity
import com.example.data.local.TeacherEntity
import com.example.data.local.TimetableEntity
import com.example.data.local.UserEntity
import com.example.data.local.UserRole
import com.example.data.prefs.AppPreferences
import com.example.data.prefs.UserSettings
import com.example.data.repository.AuthResult
import com.example.data.repository.ProgressViewRepository
import com.example.ui.theme.AccentPreset
import com.example.ui.theme.PerformanceMode
import com.example.ui.theme.ThemeMode
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private fun safePct(value: Float): Float = if (value.isFinite()) value.coerceIn(0f, 100f) else 0f
private fun safeAvg(values: List<Float>): Float {
    if (values.isEmpty()) return 0f
    val avg = values.map { if (it.isFinite()) it.toDouble() else 0.0 }.average().toFloat()
    return safePct(avg)
}

data class ToastMessage(
    val id: Long = System.currentTimeMillis(),
    val text: String,
    val isError: Boolean = false
)

data class AppDataState(
    val isReady: Boolean = false,
    val users: List<UserEntity> = emptyList(),
    val departments: List<DepartmentEntity> = emptyList(),
    val teachers: List<TeacherEntity> = emptyList(),
    val students: List<StudentEntity> = emptyList(),
    val subjects: List<SubjectEntity> = emptyList(),
    val attendance: List<AttendanceEntity> = emptyList(),
    val marks: List<MarksEntity> = emptyList(),
    val timetable: List<TimetableEntity> = emptyList(),
    val placements: List<PlacementEntity> = emptyList(),
    val achievements: List<AchievementEntity> = emptyList(),
    val notifications: List<NotificationEntity> = emptyList(),
    val auditLogs: List<AuditLogEntity> = emptyList()
) {
    fun departmentName(id: Int): String = departments.find { it.id == id }?.code ?: "N/A"
    fun departmentFullName(id: Int): String = departments.find { it.id == id }?.name ?: "Unknown"
    fun teacherName(id: Int): String = teachers.find { it.id == id }?.name ?: "Unassigned"
    fun subjectById(id: Int): SubjectEntity? = subjects.find { it.id == id }
    fun studentById(id: Int): StudentEntity? = students.find { it.id == id }

    fun studentAttendancePct(studentId: Int): Float {
        val list = attendance.filter { it.studentId == studentId }
        if (list.isEmpty()) return 0f
        val present = list.count { it.status == AttendanceStatus.PRESENT.name || it.status == AttendanceStatus.LATE.name }
        return safePct((present.toFloat() / list.size) * 100f)
    }

    fun studentSubjectAttendancePct(studentId: Int, subjectId: Int): Float {
        val list = attendance.filter { it.studentId == studentId && it.subjectId == subjectId }
        if (list.isEmpty()) return 0f
        val present = list.count { it.status == AttendanceStatus.PRESENT.name || it.status == AttendanceStatus.LATE.name }
        return safePct((present.toFloat() / list.size) * 100f)
    }

    fun studentInternalAvg(studentId: Int): Float {
        val list = marks.filter { it.studentId == studentId }
        return safeAvg(list.map { it.internalPercentage })
    }

    fun studentAcademicAvg(studentId: Int): Float {
        val list = marks.filter { it.studentId == studentId }
        return safeAvg(list.map { it.academicScore })
    }

    fun studentOverallScore(studentId: Int): Float {
        val list = marks.filter { it.studentId == studentId }
        return safeAvg(list.map { it.overallPercentage })
    }

    fun overallAvgAttendance(): Float {
        if (attendance.isEmpty()) return 0f
        val present = attendance.count { it.status == AttendanceStatus.PRESENT.name || it.status == AttendanceStatus.LATE.name }
        return safePct((present.toFloat() / attendance.size) * 100f)
    }

    fun overallAvgPerformance(): Float {
        return safeAvg(marks.map { it.overallPercentage })
    }

    fun placementRate(): Float {
        if (students.isEmpty()) return 0f
        val activeSelected = placements.flatMap { it.selectedIds() }.toSet()
        val placedCount = students.count {
            it.placementStatus.equals("Selected", true) ||
                it.placementStatus.equals("Shortlisted", true) ||
                activeSelected.contains(it.id)
        }
        return safePct((placedCount.toFloat() / students.size) * 100f)
    }

    fun lowAttendanceStudents(threshold: Float = 75f): List<Pair<StudentEntity, Float>> {
        return students.map { it to studentAttendancePct(it.id) }
            .filter { it.second < threshold }
            .sortedBy { it.second }
    }

    fun subjectAverage(subjectId: Int): Float {
        val list = marks.filter { it.subjectId == subjectId }
        return safeAvg(list.map { it.overallPercentage })
    }

    fun departmentPerformance(deptId: Int): Float {
        val deptStudentIds = students.filter { it.departmentId == deptId }.map { it.id }.toSet()
        val deptMarks = marks.filter { deptStudentIds.contains(it.studentId) }
        return safeAvg(deptMarks.map { it.overallPercentage })
    }

    fun departmentAttendance(deptId: Int): Float {
        val deptStudentIds = students.filter { it.departmentId == deptId }.map { it.id }.toSet()
        val deptAtt = attendance.filter { deptStudentIds.contains(it.studentId) }
        if (deptAtt.isEmpty()) return 0f
        val present = deptAtt.count { it.status == AttendanceStatus.PRESENT.name || it.status == AttendanceStatus.LATE.name }
        return safePct((present.toFloat() / deptAtt.size) * 100f)
    }
}

class ProgressViewModel(application: Application) : AndroidViewModel(application) {
    private val db = ProgressViewDatabase.getInstance(application)
    private val repo = ProgressViewRepository(db.dao())
    private val prefs = AppPreferences(application)

    val settings: StateFlow<UserSettings> = prefs.settingsFlow
        .catch { e ->
            Log.e(TAG, "Preferences stream failed; falling back to defaults.", e)
            emit(UserSettings())
        }
        .stateIn(viewModelScope, SharingStarted.Eagerly, UserSettings())

    private val _seeded = MutableStateFlow(false)

    private val _currentUser = MutableStateFlow<UserEntity?>(null)
    val currentUser: StateFlow<UserEntity?> = _currentUser.asStateFlow()

    private val _authLoading = MutableStateFlow(false)
    val authLoading: StateFlow<Boolean> = _authLoading.asStateFlow()

    private val _authError = MutableStateFlow<String?>(null)
    val authError: StateFlow<String?> = _authError.asStateFlow()

    private val _globalError = MutableStateFlow<String?>(null)
    val globalError: StateFlow<String?> = _globalError.asStateFlow()

    private val _debugErrorDetail = MutableStateFlow<String?>(null)
    val debugErrorDetail: StateFlow<String?> = _debugErrorDetail.asStateFlow()

    private val _toast = MutableStateFlow<ToastMessage?>(null)
    val toast: StateFlow<ToastMessage?> = _toast.asStateFlow()

    private val _showSplash = MutableStateFlow(true)
    val showSplash: StateFlow<Boolean> = _showSplash.asStateFlow()

    // Combine entity streams into a single reactive snapshot (nested combines for type safety)
    private val academicPart = combine(
        repo.users,
        repo.departments,
        repo.teachers,
        repo.students,
        repo.subjects
    ) { u, d, t, s, sub -> AcademicPart(u, d, t, s, sub) }

    private val recordsPart = combine(
        repo.attendance,
        repo.marks,
        repo.timetable,
        repo.placements
    ) { att, m, tt, pl -> RecordsPart(att, m, tt, pl) }

    private val metaPart = combine(
        repo.achievements,
        repo.notifications,
        repo.auditLogs,
        _seeded
    ) { ach, notif, logs, ready -> MetaPart(ach, notif, logs, ready) }

    val dataState: StateFlow<AppDataState> = combine(academicPart, recordsPart, metaPart) { a, r, m ->
        AppDataState(
            isReady = m.ready,
            users = a.users,
            departments = a.departments,
            teachers = a.teachers,
            students = a.students,
            subjects = a.subjects,
            attendance = r.attendance,
            marks = r.marks,
            timetable = r.timetable,
            placements = r.placements,
            achievements = m.achievements,
            notifications = m.notifications,
            auditLogs = m.auditLogs
        )
    }.catch { e ->
        Log.e(TAG, "Database observation stream failed", e)
        _debugErrorDetail.value = e.message ?: e::class.java.simpleName
        _globalError.value = "Unable to load academic data from the local database."
        emit(AppDataState(isReady = true))
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AppDataState())

    init {
        initializeDatabase()
    }

    private fun initializeDatabase() {
        viewModelScope.launch(Dispatchers.IO) {
            runCatching { repo.ensureSeeded() }
                .onSuccess {
                    _globalError.value = null
                    _debugErrorDetail.value = null
                }
                .onFailure { e ->
                    Log.e(TAG, "Database seeding failed during startup", e)
                    _debugErrorDetail.value = e.message ?: e::class.java.simpleName
                    _authError.value = "Database initialization warning: tap Sign In or Retry to reload."
                }
            _seeded.value = true
        }
    }

    fun retryInitialization() {
        _globalError.value = null
        _debugErrorDetail.value = null
        _authError.value = null
        _seeded.value = false
        initializeDatabase()
    }

    fun reportRecoveryError(message: String, detail: String? = null) {
        _globalError.value = message
        _debugErrorDetail.value = detail
        _showSplash.value = false
    }

    fun recoverToLogin() {
        _globalError.value = null
        _debugErrorDetail.value = null
        _authError.value = null
        _currentUser.value = null
        _authLoading.value = false
        _showSplash.value = false
    }

    fun completeSplash() {
        _showSplash.value = false
    }

    fun clearAuthError() {
        _authError.value = null
    }

    fun showToast(text: String, isError: Boolean = false) {
        val msg = ToastMessage(text = text, isError = isError)
        _toast.value = msg
        viewModelScope.launch {
            delay(3200)
            if (_toast.value?.id == msg.id) _toast.value = null
        }
    }

    fun dismissToast() {
        _toast.value = null
    }

    // Auth & Demo Mode
    fun login(identifier: String, password: String, role: UserRole, rememberMe: Boolean) {
        if (_authLoading.value) return
        val cleanId = identifier.trim()
        if (cleanId.isEmpty() || password.isEmpty()) {
            _authError.value = "Please enter both username/email and password."
            return
        }
        viewModelScope.launch {
            _authLoading.value = true
            _authError.value = null
            try {
                val res = withContext(Dispatchers.IO) {
                    runCatching { repo.ensureSeeded() }
                        .onFailure { Log.w(TAG, "ensureSeeded failed before login", it) }
                    repo.authenticate(cleanId, password, role)
                }
                when (res) {
                    is AuthResult.Success -> {
                        runCatching {
                            prefs.saveLoginPreference(rememberMe, cleanId, role.name)
                        }.onFailure { e ->
                            Log.w(TAG, "Failed to persist login preferences", e)
                        }
                        _currentUser.value = res.user
                        showToast("Welcome to the ${role.label} Portal, ${res.user.displayName}")
                    }
                    is AuthResult.Error -> {
                        _authError.value = res.message
                    }
                }
            } catch (e: Exception) {
                Log.e(TAG, "Unexpected login error for role=${role.name}", e)
                _debugErrorDetail.value = e.message ?: e::class.java.simpleName
                _authError.value = "Sign-in failed unexpectedly. Please try again."
            } finally {
                _authLoading.value = false
            }
        }
    }

    fun quickDemoSwitch(role: UserRole) {
        if (_authLoading.value) return
        val (email, pass) = when (role) {
            UserRole.ADMIN -> DemoDataSeeder.DEMO_ADMIN_EMAIL to DemoDataSeeder.DEMO_ADMIN_PASS
            UserRole.TEACHER -> DemoDataSeeder.DEMO_TEACHER_EMAIL to DemoDataSeeder.DEMO_TEACHER_PASS
            UserRole.STUDENT -> DemoDataSeeder.DEMO_STUDENT_EMAIL to DemoDataSeeder.DEMO_STUDENT_PASS
        }
        login(email, pass, role, true)
    }

    fun registerStudent(
        fullName: String,
        registerNo: String,
        email: String,
        phone: String,
        password: String,
        departmentId: Int,
        semester: Int
    ) {
        if (_authLoading.value) return
        viewModelScope.launch {
            _authLoading.value = true
            _authError.value = null
            try {
                val res = withContext(Dispatchers.IO) {
                    runCatching { repo.ensureSeeded() }
                        .onFailure { Log.w(TAG, "ensureSeeded failed before registration", it) }
                    repo.registerStudentAccount(fullName, registerNo, email, phone, password, departmentId, semester)
                }
                when (res) {
                    is AuthResult.Success -> {
                        runCatching {
                            prefs.saveLoginPreference(true, email.trim(), UserRole.STUDENT.name)
                        }.onFailure { e ->
                            Log.w(TAG, "Failed to persist registration login preference", e)
                        }
                        _currentUser.value = res.user
                        showToast("Account created! Welcome, ${res.user.displayName}")
                    }
                    is AuthResult.Error -> _authError.value = res.message
                }
            } catch (e: Exception) {
                Log.e(TAG, "Unexpected registration error", e)
                _authError.value = "Could not create account right now. Please try again."
            } finally {
                _authLoading.value = false
            }
        }
    }

    fun logout() {
        val actor = _currentUser.value
        _currentUser.value = null
        _authError.value = null
        _authLoading.value = false
        viewModelScope.launch(Dispatchers.IO) {
            runCatching {
                repo.logAction(actor, "LOGOUT", actor?.email ?: "Session", "User signed out.")
            }.onFailure { Log.w(TAG, "Logout audit log failed", it) }
        }
        showToast("Signed out safely.")
    }

    // Settings
    fun setThemeMode(mode: ThemeMode) = viewModelScope.launch {
        runCatching { prefs.setThemeMode(mode) }
            .onFailure { Log.w(TAG, "Failed to save themeMode", it); showToast("Could not save theme preference.", true) }
    }
    fun setAccentPreset(preset: AccentPreset) = viewModelScope.launch {
        runCatching { prefs.setAccentPreset(preset) }
            .onFailure { Log.w(TAG, "Failed to save accentPreset", it); showToast("Could not save accent preference.", true) }
    }
    fun setPerformanceMode(mode: PerformanceMode) = viewModelScope.launch {
        runCatching { prefs.setPerformanceMode(mode) }
            .onFailure { Log.w(TAG, "Failed to save performanceMode", it); showToast("Could not save performance preference.", true) }
    }
    fun setSplashEnabled(enabled: Boolean) = viewModelScope.launch {
        runCatching { prefs.setSplashEnabled(enabled) }
            .onFailure { Log.w(TAG, "Failed to save splashEnabled", it); showToast("Could not save splash setting.", true) }
    }
    fun setReducedMotion(enabled: Boolean) = viewModelScope.launch {
        runCatching { prefs.setReducedMotion(enabled) }
            .onFailure { Log.w(TAG, "Failed to save reducedMotion", it); showToast("Could not save motion setting.", true) }
    }
    fun togglePrepTask(key: String) = viewModelScope.launch {
        runCatching { prefs.togglePrepTask(key) }
            .onFailure { Log.w(TAG, "Failed to save prep checklist", it); showToast("Could not update checklist.", true) }
    }

    fun logTodayStreak() = viewModelScope.launch {
        runCatching { prefs.logTodayStreak() }
            .onSuccess { incremented ->
                if (incremented) showToast("Daily study streak logged! Keep it going.")
                else showToast("Today's study session is already logged.")
            }
            .onFailure { Log.w(TAG, "Failed to log streak", it); showToast("Could not save streak.", true) }
    }

    fun logStudyHours(delta: Int) = viewModelScope.launch {
        runCatching { prefs.logStudyHours(delta.coerceIn(-12, 12)) }
            .onSuccess { showToast("Study hours updated.") }
            .onFailure { Log.w(TAG, "Failed to update study hours", it); showToast("Could not update hours.", true) }
    }

    fun updateGoalTargets(hoursTarget: Int, gradeTarget: Int) = viewModelScope.launch {
        val safeHours = hoursTarget.coerceIn(5, 60)
        val safeGrade = gradeTarget.coerceIn(60, 100)
        runCatching { prefs.updateGoalTargets(safeHours, safeGrade) }
            .onSuccess { showToast("Goal targets saved ($safeHours hrs/wk • $safeGrade% grade).") }
            .onFailure { Log.w(TAG, "Failed to save goal targets", it); showToast("Could not save goal targets.", true) }
    }

    fun updateGuardianInfo(name: String, phone: String) = viewModelScope.launch {
        if (name.isBlank() || phone.isBlank()) {
            showToast("Guardian name and phone are required.", true)
            return@launch
        }
        runCatching { prefs.updateGuardianInfo(name, phone) }
            .onSuccess { showToast("Guardian information updated.") }
            .onFailure { Log.w(TAG, "Failed to save guardian info", it); showToast("Could not save guardian info.", true) }
    }

    fun toggleJoinRoom(roomId: String, roomTitle: String) = viewModelScope.launch {
        runCatching {
            val wasJoined = settings.value.joinedRoomIds.contains(roomId)
            prefs.toggleJoinRoom(roomId)
            wasJoined
        }.onSuccess { wasJoined ->
            showToast(if (wasJoined) "Left $roomTitle." else "Joined $roomTitle!")
        }.onFailure { Log.w(TAG, "Failed to toggle room", it); showToast("Could not update study room.", true) }
    }

    fun createStudyRoom(title: String, subject: String) = viewModelScope.launch {
        if (title.trim().length < 3) {
            showToast("Room title must be at least 3 characters.", true)
            return@launch
        }
        runCatching { prefs.addCustomRoom(title, subject) }
            .onSuccess { showToast("Study room created and joined!") }
            .onFailure { Log.w(TAG, "Failed to create study room", it); showToast("Could not create room.", true) }
    }

    fun toggleVerifyNote(noteId: String, noteTitle: String) = viewModelScope.launch {
        runCatching {
            val wasVerified = settings.value.verifiedNoteIds.contains(noteId)
            prefs.toggleVerifyNote(noteId)
            wasVerified
        }.onSuccess { wasVerified ->
            showToast(if (wasVerified) "Verification removed: $noteTitle" else "Verified for peers: $noteTitle")
        }.onFailure { Log.w(TAG, "Failed to verify note", it); showToast("Could not update note status.", true) }
    }

    fun toggleUpvoteQuestion(questionId: String) = viewModelScope.launch {
        runCatching { prefs.toggleUpvoteQuestion(questionId) }
            .onFailure { Log.w(TAG, "Failed to upvote question", it) }
    }

    fun postPeerQuestion(question: String, author: String) = viewModelScope.launch {
        if (question.trim().length < 6) {
            showToast("Please enter a clearer question (6+ chars).", true)
            return@launch
        }
        runCatching { prefs.addCustomQuestion(question, author) }
            .onSuccess { showToast("Question posted to Peer Lounge!") }
            .onFailure { Log.w(TAG, "Failed to post question", it); showToast("Could not post question.", true) }
    }

    fun sendEarlyWarningAlert(studentName: String, registerNo: String, attendancePct: Int) = viewModelScope.launch {
        postNotification(
            title = "Attendance Alert: $studentName",
            message = "Early warning issued for $registerNo (currently $attendancePct% attendance). Please connect with your faculty advisor.",
            targetRole = "STUDENT",
            priority = "HIGH",
            category = "Attendance"
        )
    }

    fun sendBulkEarlyWarningAlerts(atRiskCount: Int) = viewModelScope.launch {
        if (atRiskCount <= 0) {
            showToast("No students are currently below the 75% threshold.")
            return@launch
        }
        postNotification(
            title = "Bulk Attendance Reminder ($atRiskCount Students)",
            message = "$atRiskCount students are below the 75% attendance requirement. Please review your attendance sheet and meet your mentor this week.",
            targetRole = "STUDENT",
            priority = "HIGH",
            category = "Attendance"
        )
    }

    fun resetDemoData() = viewModelScope.launch {
        runCatching {
            withContext(Dispatchers.IO) {
                repo.resetDemoData(_currentUser.value)
            }
        }.onSuccess {
            showToast("Demo database restored to initial sample records.")
        }.onFailure { e ->
            Log.e(TAG, "Reset demo data failed", e)
            showToast("Unable to reset demo database. Please try again.", true)
        }
    }

    // Admin / Teacher CRUD Actions
    fun saveStudent(student: StudentEntity, isNew: Boolean) = viewModelScope.launch {
        runCatching { repo.saveStudent(student, _currentUser.value, isNew) }
            .onSuccess { showToast(if (isNew) "Student added successfully." else "Student updated successfully.") }
            .onFailure { showToast("Could not save student. Register number or email may already exist.", true) }
    }

    fun deleteStudent(student: StudentEntity) = viewModelScope.launch {
        runCatching { repo.deleteStudent(student, _currentUser.value) }
            .onSuccess { showToast("Student removed.") }
            .onFailure { showToast("Unable to delete student.", true) }
    }

    fun saveTeacher(teacher: TeacherEntity, isNew: Boolean) = viewModelScope.launch {
        runCatching { repo.saveTeacher(teacher, _currentUser.value, isNew) }
            .onSuccess { showToast(if (isNew) "Faculty added successfully." else "Faculty updated successfully.") }
            .onFailure { showToast("Could not save faculty. Check code/email uniqueness.", true) }
    }

    fun deleteTeacher(teacher: TeacherEntity) = viewModelScope.launch {
        runCatching { repo.deleteTeacher(teacher, _currentUser.value) }
            .onSuccess { showToast("Faculty removed.") }
            .onFailure { showToast("Cannot remove faculty assigned to active subjects.", true) }
    }

    fun saveDepartment(dept: DepartmentEntity, isNew: Boolean) = viewModelScope.launch {
        runCatching { repo.saveDepartment(dept, _currentUser.value, isNew) }
            .onSuccess { showToast(if (isNew) "Department created." else "Department updated.") }
            .onFailure { showToast("Department code must be unique.", true) }
    }

    fun deleteDepartment(dept: DepartmentEntity) = viewModelScope.launch {
        runCatching { repo.deleteDepartment(dept, _currentUser.value) }
            .onSuccess { showToast("Department deleted.") }
            .onFailure { showToast("Remove linked students/teachers before deleting department.", true) }
    }

    fun saveSubject(subject: SubjectEntity, isNew: Boolean) = viewModelScope.launch {
        runCatching { repo.saveSubject(subject, _currentUser.value, isNew) }
            .onSuccess { showToast(if (isNew) "Subject added successfully." else "Subject updated.") }
            .onFailure { showToast("Subject code must be unique.", true) }
    }

    fun deleteSubject(subject: SubjectEntity) = viewModelScope.launch {
        runCatching { repo.deleteSubject(subject, _currentUser.value) }
            .onSuccess { showToast("Subject deleted.") }
            .onFailure { showToast("Unable to delete subject.", true) }
    }

    fun saveAttendanceBatch(records: List<AttendanceEntity>, subjectLabel: String) = viewModelScope.launch {
        if (records.isEmpty()) return@launch
        runCatching { repo.saveAttendanceBatch(records, _currentUser.value, subjectLabel) }
            .onSuccess { showToast("Attendance updated successfully.") }
            .onFailure { showToast("Unable to save attendance.", true) }
    }

    fun saveMarks(marks: MarksEntity, label: String) = viewModelScope.launch {
        runCatching { repo.saveMarks(marks, _currentUser.value, label) }
            .onSuccess { showToast("Marks saved successfully.") }
            .onFailure { showToast("Unable to save marks.", true) }
    }

    fun savePlacement(placement: PlacementEntity, isNew: Boolean) = viewModelScope.launch {
        runCatching { repo.savePlacement(placement, _currentUser.value, isNew) }
            .onSuccess { showToast(if (isNew) "Placement drive created." else "Placement drive updated.") }
            .onFailure { showToast("Unable to save placement drive.", true) }
    }

    fun deletePlacement(placement: PlacementEntity) = viewModelScope.launch {
        runCatching { repo.deletePlacement(placement, _currentUser.value) }
            .onSuccess { showToast("Placement drive removed.") }
            .onFailure { showToast("Unable to delete drive.", true) }
    }

    fun togglePlacementApplication(placement: PlacementEntity, studentId: Int) = viewModelScope.launch {
        runCatching { repo.togglePlacementApplication(placement, studentId, _currentUser.value) }
            .onSuccess {
                val nowApplied = !placement.appliedIds().contains(studentId)
                showToast(if (nowApplied) "Applied to ${placement.companyName}!" else "Withdrew application.")
            }
            .onFailure { showToast("Could not update placement application.", true) }
    }

    fun addAchievement(achievement: AchievementEntity) = viewModelScope.launch {
        runCatching { repo.addAchievement(achievement, _currentUser.value) }
            .onSuccess { showToast("Achievement badge awarded!") }
            .onFailure { showToast("Could not add achievement.", true) }
    }

    fun postNotification(title: String, message: String, targetRole: String, priority: String, category: String) =
        viewModelScope.launch {
            if (title.isBlank() || message.isBlank()) {
                showToast("Title and message are required.", true)
                return@launch
            }
            runCatching {
                repo.addNotification(
                    NotificationEntity(
                        title = title.trim(),
                        message = message.trim(),
                        targetRole = targetRole,
                        priority = priority,
                        category = category
                    ),
                    _currentUser.value
                )
            }.onSuccess {
                showToast("Notification broadcast sent.")
            }.onFailure { e ->
                Log.e(TAG, "Failed to post notification", e)
                showToast("Unable to send notification.", true)
            }
        }

    fun markNotificationRead(id: Int) = viewModelScope.launch {
        runCatching { repo.markNotificationRead(id) }
            .onFailure { Log.w(TAG, "Failed to mark notification read: $id", it) }
    }

    fun markAllNotificationsRead() = viewModelScope.launch {
        runCatching { repo.markAllNotificationsRead() }
            .onSuccess { showToast("All notifications marked as read.") }
            .onFailure { e ->
                Log.w(TAG, "Failed to mark all notifications read", e)
                showToast("Unable to update notifications.", true)
            }
    }

    fun toggleUserActive(user: UserEntity) = viewModelScope.launch {
        if (user.id == _currentUser.value?.id) {
            showToast("You cannot disable your own active admin session.", true)
            return@launch
        }
        runCatching { repo.toggleUserActive(user, _currentUser.value) }
            .onSuccess { showToast(if (user.isActive) "User deactivated." else "User activated.") }
            .onFailure { e ->
                Log.e(TAG, "Failed to toggle user status", e)
                showToast("Unable to update user status.", true)
            }
    }

    fun updateStudentProfile(student: StudentEntity, phone: String, address: String) = viewModelScope.launch {
        if (phone.isBlank()) {
            showToast("Phone number cannot be empty.", true)
            return@launch
        }
        runCatching { repo.updateStudentProfile(student, phone, address, _currentUser.value) }
            .onSuccess { showToast("Profile updated successfully.") }
            .onFailure { e ->
                Log.e(TAG, "Failed to update student profile", e)
                showToast("Unable to save profile changes.", true)
            }
    }

    fun saveTimetableEntry(entry: TimetableEntity) = viewModelScope.launch {
        runCatching { repo.saveTimetableEntry(entry, _currentUser.value) }
            .onSuccess { showToast("Timetable slot saved.") }
            .onFailure { e ->
                Log.e(TAG, "Failed to save timetable entry", e)
                showToast("Unable to save timetable slot.", true)
            }
    }

    fun deleteTimetableEntry(entry: TimetableEntity) = viewModelScope.launch {
        runCatching { repo.deleteTimetableEntry(entry, _currentUser.value) }
            .onSuccess { showToast("Timetable slot removed.") }
            .onFailure { e ->
                Log.e(TAG, "Failed to delete timetable entry", e)
                showToast("Unable to delete timetable slot.", true)
            }
    }

    fun exportReport(context: Context, title: String, subtitle: String, headers: List<String>, rows: List<List<String>>, asPdf: Boolean) {
        viewModelScope.launch {
            val fileResult = withContext(Dispatchers.IO) {
                if (asPdf) {
                    ReportExporter.generatePdf(context.applicationContext, title, subtitle, headers, rows)
                } else {
                    ReportExporter.generateCsv(context.applicationContext, title, headers, rows)
                }
            }
            fileResult.onSuccess { file ->
                val shareResult = runCatching {
                    val mime = if (asPdf) "application/pdf" else "text/csv"
                    val label = if (asPdf) "Share $title PDF" else "Share $title CSV"
                    ReportExporter.shareFile(context, file, mime, label)
                }
                shareResult.onSuccess {
                    withContext(Dispatchers.IO) {
                        repo.logAction(_currentUser.value, if (asPdf) "EXPORT_PDF" else "EXPORT_CSV", title, "Exported ${rows.size} rows.")
                    }
                    showToast("Report generated successfully.")
                }.onFailure { e ->
                    Log.w(TAG, "Report share intent failed", e)
                    showToast(e.message ?: "No app available to share this report.", true)
                }
            }.onFailure { e ->
                Log.e(TAG, "Report generation failed", e)
                showToast("Unable to generate report on this device.", true)
            }
        }
    }

    companion object {
        private const val TAG = "ProgressViewVM"
    }

    private data class AcademicPart(
        val users: List<UserEntity>,
        val departments: List<DepartmentEntity>,
        val teachers: List<TeacherEntity>,
        val students: List<StudentEntity>,
        val subjects: List<SubjectEntity>
    )

    private data class RecordsPart(
        val attendance: List<AttendanceEntity>,
        val marks: List<MarksEntity>,
        val timetable: List<TimetableEntity>,
        val placements: List<PlacementEntity>
    )

    private data class MetaPart(
        val achievements: List<AchievementEntity>,
        val notifications: List<NotificationEntity>,
        val auditLogs: List<AuditLogEntity>,
        val ready: Boolean
    )
}
