package com.example.data.repository

import android.util.Log
import com.example.data.local.AchievementEntity
import com.example.data.local.AttendanceEntity
import com.example.data.local.AuditLogEntity
import com.example.data.local.DemoDataSeeder
import com.example.data.local.DepartmentEntity
import com.example.data.local.MarksEntity
import com.example.data.local.NotificationEntity
import com.example.data.local.PlacementEntity
import com.example.data.local.ProgressViewDao
import com.example.data.local.StudentEntity
import com.example.data.local.SubjectEntity
import com.example.data.local.TeacherEntity
import com.example.data.local.TimetableEntity
import com.example.data.local.UserEntity
import com.example.data.local.UserRole
import com.example.data.security.PasswordHasher
import kotlinx.coroutines.flow.Flow

sealed interface AuthResult {
    data class Success(val user: UserEntity) : AuthResult
    data class Error(val message: String) : AuthResult
}

class ProgressViewRepository(private val dao: ProgressViewDao) {
    val users: Flow<List<UserEntity>> = dao.observeUsers()
    val departments: Flow<List<DepartmentEntity>> = dao.observeDepartments()
    val teachers: Flow<List<TeacherEntity>> = dao.observeTeachers()
    val students: Flow<List<StudentEntity>> = dao.observeStudents()
    val subjects: Flow<List<SubjectEntity>> = dao.observeSubjects()
    val attendance: Flow<List<AttendanceEntity>> = dao.observeAttendance()
    val marks: Flow<List<MarksEntity>> = dao.observeMarks()
    val timetable: Flow<List<TimetableEntity>> = dao.observeTimetable()
    val placements: Flow<List<PlacementEntity>> = dao.observePlacements()
    val achievements: Flow<List<AchievementEntity>> = dao.observeAchievements()
    val notifications: Flow<List<NotificationEntity>> = dao.observeNotifications()
    val auditLogs: Flow<List<AuditLogEntity>> = dao.observeAuditLogs()

    suspend fun ensureSeeded() {
        DemoDataSeeder.seedIfEmpty(dao)
    }

    suspend fun resetDemoData(actor: UserEntity?) {
        DemoDataSeeder.resetAndSeed(dao)
        logAction(actor, "RESET_DEMO_DATA", "Database", "Restored sample academic dataset to defaults.")
    }

    suspend fun authenticate(identifier: String, password: String, expectedRole: UserRole): AuthResult {
        val cleanId = identifier.trim()
        if (cleanId.isEmpty() || password.isEmpty()) {
            return AuthResult.Error("Please enter both username/email and password.")
        }
        return try {
            val user = dao.findUserByIdentifier(cleanId)
            if (user == null) {
                logAction(null, "LOGIN_FAILED", cleanId, "Unknown account identifier.")
                return AuthResult.Error("Invalid login credentials.")
            }
            if (!user.isActive) {
                logAction(user, "LOGIN_BLOCKED", user.email, "Account is deactivated.")
                return AuthResult.Error("This account is currently disabled. Contact Admin.")
            }
            if (user.role != expectedRole.name) {
                logAction(user, "ROLE_MISMATCH", user.email, "Attempted ${expectedRole.name} portal with ${user.role} account.")
                return AuthResult.Error("Permission denied: This account belongs to the ${user.role.lowercase().replaceFirstChar { it.uppercase() }} portal.")
            }
            if (!PasswordHasher.verify(password, user.salt, user.passwordHash)) {
                logAction(user, "LOGIN_FAILED", user.email, "Incorrect password attempt.")
                return AuthResult.Error("Invalid login credentials.")
            }
            val updated = user.copy(lastLoginAt = System.currentTimeMillis())
            runCatching { dao.updateUser(updated) }
                .onFailure { Log.w(TAG, "Unable to update lastLoginAt for user ${updated.id}", it) }
            logAction(updated, "LOGIN_SUCCESS", updated.email, "Signed into ${expectedRole.label} portal.")
            AuthResult.Success(updated)
        } catch (e: Exception) {
            Log.e(TAG, "Authentication DB error for role=${expectedRole.name}", e)
            AuthResult.Error("Unable to access the local database. Please try again.")
        }
    }

    suspend fun registerStudentAccount(
        fullName: String,
        registerNo: String,
        email: String,
        phone: String,
        password: String,
        departmentId: Int,
        semester: Int
    ): AuthResult {
        val cleanName = fullName.trim()
        val cleanEmail = email.trim().lowercase()
        val cleanReg = registerNo.trim().uppercase()
        if (cleanName.length < 2) return AuthResult.Error("Please enter your full name.")
        if (cleanReg.length < 4) return AuthResult.Error("Enter a valid register number.")
        if (!PasswordHasher.isValidEmail(cleanEmail)) return AuthResult.Error("Enter a valid email address.")
        if (!PasswordHasher.isValidPassword(password)) return AuthResult.Error("Password must be at least 6 characters.")
        if (departmentId <= 0) return AuthResult.Error("Please select a valid department.")
        return try {
            if (dao.findUserByIdentifier(cleanEmail) != null) {
                return AuthResult.Error("An account with this email already exists.")
            }
            val studentId = dao.insertStudent(
                StudentEntity(
                    registerNo = cleanReg,
                    name = cleanName,
                    dob = "2005-01-01",
                    gender = "Not Specified",
                    departmentId = departmentId,
                    semester = semester.coerceIn(1, 8),
                    section = "A",
                    email = cleanEmail,
                    phone = phone.ifBlank { "+91 90000 00000" },
                    address = "Update in Profile",
                    admissionYear = 2026
                )
            ).toInt()
            val salt = PasswordHasher.generateSalt()
            val user = UserEntity(
                username = cleanEmail.substringBefore("@").ifBlank { cleanReg.lowercase() },
                email = cleanEmail,
                passwordHash = PasswordHasher.hashPassword(password, salt),
                salt = salt,
                role = UserRole.STUDENT.name,
                displayName = cleanName,
                linkedEntityId = studentId,
                lastLoginAt = System.currentTimeMillis()
            )
            val userId = dao.insertUser(user).toInt()
            val saved = user.copy(id = userId)
            logAction(saved, "REGISTER_STUDENT", cleanReg, "Created new student portal account.")
            AuthResult.Success(saved)
        } catch (e: Exception) {
            Log.e(TAG, "Student registration failed", e)
            AuthResult.Error("Could not create account. Register number or email may already be in use.")
        }
    }

    // Audit logging (non-fatal so logging failures never crash user workflows)
    suspend fun logAction(actor: UserEntity?, action: String, target: String, details: String) {
        try {
            dao.insertAuditLog(
                AuditLogEntity(
                    actorName = actor?.displayName ?: "Anonymous",
                    actorRole = actor?.role ?: "GUEST",
                    action = action,
                    targetEntity = target,
                    details = details,
                    timestamp = System.currentTimeMillis()
                )
            )
        } catch (e: Exception) {
            Log.w(TAG, "Audit log write failed for action=$action", e)
        }
    }

    companion object {
        private const val TAG = "ProgressViewRepo"
    }

    // CRUD Operations
    suspend fun saveStudent(student: StudentEntity, actor: UserEntity?, isNew: Boolean) {
        if (isNew) {
            dao.insertStudent(student)
            logAction(actor, "STUDENT_ADD", student.registerNo, "Added student ${student.name}.")
        } else {
            dao.updateStudent(student)
            logAction(actor, "STUDENT_EDIT", student.registerNo, "Updated student ${student.name}.")
        }
    }

    suspend fun deleteStudent(student: StudentEntity, actor: UserEntity?) {
        dao.deleteStudent(student)
        logAction(actor, "STUDENT_DELETE", student.registerNo, "Removed student ${student.name}.")
    }

    suspend fun saveTeacher(teacher: TeacherEntity, actor: UserEntity?, isNew: Boolean) {
        if (isNew) {
            dao.insertTeacher(teacher)
            logAction(actor, "TEACHER_ADD", teacher.teacherCode, "Added faculty ${teacher.name}.")
        } else {
            dao.updateTeacher(teacher)
            logAction(actor, "TEACHER_EDIT", teacher.teacherCode, "Updated faculty ${teacher.name}.")
        }
    }

    suspend fun deleteTeacher(teacher: TeacherEntity, actor: UserEntity?) {
        dao.deleteTeacher(teacher)
        logAction(actor, "TEACHER_DELETE", teacher.teacherCode, "Removed faculty ${teacher.name}.")
    }

    suspend fun saveDepartment(dept: DepartmentEntity, actor: UserEntity?, isNew: Boolean) {
        if (isNew) {
            dao.insertDepartment(dept)
            logAction(actor, "DEPT_ADD", dept.code, "Added department ${dept.name}.")
        } else {
            dao.updateDepartment(dept)
            logAction(actor, "DEPT_EDIT", dept.code, "Updated department ${dept.name}.")
        }
    }

    suspend fun deleteDepartment(dept: DepartmentEntity, actor: UserEntity?) {
        dao.deleteDepartment(dept)
        logAction(actor, "DEPT_DELETE", dept.code, "Deleted department ${dept.name}.")
    }

    suspend fun saveSubject(subject: SubjectEntity, actor: UserEntity?, isNew: Boolean) {
        if (isNew) {
            dao.insertSubject(subject)
            logAction(actor, "SUBJECT_ADD", subject.code, "Added subject ${subject.name}.")
        } else {
            dao.updateSubject(subject)
            logAction(actor, "SUBJECT_EDIT", subject.code, "Updated subject ${subject.name}.")
        }
    }

    suspend fun deleteSubject(subject: SubjectEntity, actor: UserEntity?) {
        dao.deleteSubject(subject)
        logAction(actor, "SUBJECT_DELETE", subject.code, "Removed subject ${subject.name}.")
    }

    suspend fun saveAttendanceBatch(records: List<AttendanceEntity>, actor: UserEntity?, subjectLabel: String) {
        dao.upsertAttendanceBatch(records)
        logAction(actor, "ATTENDANCE_SAVE", subjectLabel, "Saved ${records.size} attendance entries.")
    }

    suspend fun saveMarks(marks: MarksEntity, actor: UserEntity?, label: String) {
        dao.upsertMarks(marks.copy(updatedAt = System.currentTimeMillis()))
        val pct = marks.overallPercentage.takeIf { it.isFinite() }?.toInt() ?: 0
        logAction(actor, "MARKS_SAVE", label, "Updated marks (Overall $pct%, Grade ${marks.grade}).")
    }

    suspend fun saveTimetableEntry(entry: TimetableEntity, actor: UserEntity?) {
        dao.insertTimetableEntry(entry)
        logAction(actor, "TIMETABLE_SAVE", "${entry.dayOfWeek} P${entry.period}", "Scheduled room ${entry.room}.")
    }

    suspend fun deleteTimetableEntry(entry: TimetableEntity, actor: UserEntity?) {
        dao.deleteTimetableEntry(entry)
        logAction(actor, "TIMETABLE_DELETE", "${entry.dayOfWeek} P${entry.period}", "Removed timetable slot.")
    }

    suspend fun savePlacement(placement: PlacementEntity, actor: UserEntity?, isNew: Boolean) {
        if (isNew) {
            dao.insertPlacement(placement)
            logAction(actor, "PLACEMENT_ADD", placement.companyName, "Created drive for ${placement.roleTitle}.")
        } else {
            dao.updatePlacement(placement)
            logAction(actor, "PLACEMENT_EDIT", placement.companyName, "Updated drive details.")
        }
    }

    suspend fun deletePlacement(placement: PlacementEntity, actor: UserEntity?) {
        dao.deletePlacement(placement)
        logAction(actor, "PLACEMENT_DELETE", placement.companyName, "Removed placement drive.")
    }

    suspend fun togglePlacementApplication(placement: PlacementEntity, studentId: Int, actor: UserEntity?) {
        val current = placement.appliedIds().toMutableSet()
        val applied = if (current.contains(studentId)) {
            current.remove(studentId)
            false
        } else {
            current.add(studentId)
            true
        }
        dao.updatePlacement(placement.copy(appliedStudentIdsCsv = current.sorted().joinToString(",")))
        logAction(
            actor,
            if (applied) "PLACEMENT_APPLY" else "PLACEMENT_WITHDRAW",
            placement.companyName,
            if (applied) "Applied to ${placement.roleTitle}." else "Withdrew application for ${placement.roleTitle}."
        )
    }

    suspend fun addAchievement(achievement: AchievementEntity, actor: UserEntity?) {
        dao.insertAchievement(achievement)
        logAction(actor, "ACHIEVEMENT_ADD", achievement.title, "Awarded ${achievement.points} pts.")
    }

    suspend fun addNotification(notification: NotificationEntity, actor: UserEntity?) {
        dao.insertNotification(notification)
        logAction(actor, "NOTIFICATION_POST", notification.title, "Sent to ${notification.targetRole} (${notification.priority}).")
    }

    suspend fun markNotificationRead(id: Int) = dao.markNotificationRead(id)
    suspend fun markAllNotificationsRead() = dao.markAllNotificationsRead()
    suspend fun toggleUserActive(user: UserEntity, actor: UserEntity?) {
        val updated = user.copy(isActive = !user.isActive)
        dao.updateUser(updated)
        logAction(actor, "USER_STATUS", user.email, if (updated.isActive) "Activated account." else "Disabled account.")
    }

    suspend fun updateStudentProfile(student: StudentEntity, phone: String, address: String, actor: UserEntity?) {
        dao.updateStudent(student.copy(phone = phone.trim(), address = address.trim()))
        logAction(actor, "PROFILE_UPDATE", student.registerNo, "Updated contact information.")
    }
}
