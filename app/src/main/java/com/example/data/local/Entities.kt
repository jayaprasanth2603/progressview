package com.example.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

enum class UserRole(val label: String) {
    ADMIN("Admin"),
    TEACHER("Teacher"),
    STUDENT("Student")
}

enum class AttendanceStatus(val label: String, val shortCode: String) {
    PRESENT("Present", "P"),
    ABSENT("Absent", "A"),
    LATE("Late", "L")
}

enum class NotificationPriority(val label: String) {
    NORMAL("Normal"),
    IMPORTANT("Important"),
    URGENT("Urgent")
}

@Entity(
    tableName = "users",
    indices = [Index(value = ["username"], unique = true), Index(value = ["email"], unique = true)]
)
data class UserEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val username: String,
    val email: String,
    val passwordHash: String,
    val salt: String,
    val role: String, // ADMIN, TEACHER, STUDENT
    val displayName: String,
    val linkedEntityId: Int? = null,
    val isActive: Boolean = true,
    val lastLoginAt: Long = 0L
)

@Entity(
    tableName = "departments",
    indices = [Index(value = ["code"], unique = true)]
)
data class DepartmentEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val code: String,
    val name: String,
    val hodName: String,
    val totalSeats: Int = 60,
    val establishedYear: Int = 2010
)

@Entity(
    tableName = "teachers",
    foreignKeys = [
        ForeignKey(
            entity = DepartmentEntity::class,
            parentColumns = ["id"],
            childColumns = ["departmentId"],
            onDelete = ForeignKey.RESTRICT
        )
    ],
    indices = [Index("departmentId"), Index(value = ["teacherCode"], unique = true), Index(value = ["email"], unique = true)]
)
data class TeacherEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val teacherCode: String,
    val name: String,
    val email: String,
    val phone: String,
    val departmentId: Int,
    val designation: String,
    val officeRoom: String,
    val experienceYears: Int = 5
)

@Entity(
    tableName = "students",
    foreignKeys = [
        ForeignKey(
            entity = DepartmentEntity::class,
            parentColumns = ["id"],
            childColumns = ["departmentId"],
            onDelete = ForeignKey.RESTRICT
        )
    ],
    indices = [Index("departmentId"), Index(value = ["registerNo"], unique = true), Index(value = ["email"], unique = true)]
)
data class StudentEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val registerNo: String,
    val name: String,
    val dob: String,
    val gender: String,
    val departmentId: Int,
    val semester: Int,
    val section: String,
    val email: String,
    val phone: String,
    val address: String,
    val admissionYear: Int,
    val academicStatus: String = "Active",
    val placementStatus: String = "Eligible"
)

@Entity(
    tableName = "subjects",
    foreignKeys = [
        ForeignKey(
            entity = DepartmentEntity::class,
            parentColumns = ["id"],
            childColumns = ["departmentId"],
            onDelete = ForeignKey.RESTRICT
        ),
        ForeignKey(
            entity = TeacherEntity::class,
            parentColumns = ["id"],
            childColumns = ["teacherId"],
            onDelete = ForeignKey.RESTRICT
        )
    ],
    indices = [Index("departmentId"), Index("teacherId"), Index(value = ["code"], unique = true)]
)
data class SubjectEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val code: String,
    val name: String,
    val departmentId: Int,
    val semester: Int,
    val credits: Int = 4,
    val teacherId: Int,
    val maxMarks: Int = 100,
    val internalMaxMarks: Int = 25,
    val minAttendancePct: Int = 75
)

@Entity(
    tableName = "attendance_records",
    foreignKeys = [
        ForeignKey(
            entity = StudentEntity::class,
            parentColumns = ["id"],
            childColumns = ["studentId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = SubjectEntity::class,
            parentColumns = ["id"],
            childColumns = ["subjectId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("studentId"), Index("subjectId"), Index(value = ["studentId", "subjectId", "date", "period"], unique = true)]
)
data class AttendanceEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val studentId: Int,
    val subjectId: Int,
    val date: String, // YYYY-MM-DD
    val period: Int,
    val status: String // PRESENT, ABSENT, LATE
)

@Entity(
    tableName = "marks_records",
    foreignKeys = [
        ForeignKey(
            entity = StudentEntity::class,
            parentColumns = ["id"],
            childColumns = ["studentId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = SubjectEntity::class,
            parentColumns = ["id"],
            childColumns = ["subjectId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("studentId"), Index("subjectId"), Index(value = ["studentId", "subjectId"], unique = true)]
)
data class MarksEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val studentId: Int,
    val subjectId: Int,
    val internal1: Int = 0,      // out of 25
    val internal2: Int = 0,      // out of 25
    val modelExam: Int = 0,      // out of 75
    val universityExam: Int = 0, // out of 75
    val assignment: Int = 0,     // out of 10
    val practical: Int = 0,      // out of 50
    val project: Int = 0,        // out of 50
    val updatedAt: Long = System.currentTimeMillis()
) {
    /** Computed internal score percentage (Internal 1 + Internal 2 avg + assignment normalized) */
    val internalPercentage: Float
        get() {
            val score = (internal1 + internal2) / 50f * 80f + (assignment / 10f) * 20f
            return score.coerceIn(0f, 100f)
        }

    /** Computed overall subject percentage combining internals, model, university & practical */
    val overallPercentage: Float
        get() {
            val totalEarned = internal1 + internal2 + modelExam + universityExam + assignment + practical + project
            val totalPossible = 25 + 25 + 75 + 75 + 10 + 50 + 50 // 310
            return ((totalEarned.toFloat() / totalPossible) * 100f).coerceIn(0f, 100f)
        }

    /** University + Internal normalized out of 100 */
    val academicScore: Float
        get() {
            val intAvg = (internal1 + internal2) / 2f // out of 25
            val univNorm = universityExam // out of 75
            return (intAvg + univNorm).coerceIn(0f, 100f)
        }

    val grade: String
        get() = when {
            overallPercentage >= 90f -> "O"
            overallPercentage >= 80f -> "A+"
            overallPercentage >= 70f -> "A"
            overallPercentage >= 60f -> "B+"
            overallPercentage >= 50f -> "B"
            overallPercentage >= 40f -> "C"
            else -> "RA"
        }

    val status: String
        get() = if (overallPercentage >= 45f && universityExam >= 27) "Pass" else "Needs Attention"
}

@Entity(
    tableName = "timetable_entries",
    foreignKeys = [
        ForeignKey(
            entity = DepartmentEntity::class,
            parentColumns = ["id"],
            childColumns = ["departmentId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = SubjectEntity::class,
            parentColumns = ["id"],
            childColumns = ["subjectId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = TeacherEntity::class,
            parentColumns = ["id"],
            childColumns = ["teacherId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("departmentId"), Index("subjectId"), Index("teacherId")]
)
data class TimetableEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val departmentId: Int,
    val semester: Int,
    val section: String,
    val dayOfWeek: String, // Monday .. Saturday
    val period: Int,
    val startTime: String,
    val endTime: String,
    val subjectId: Int,
    val teacherId: Int,
    val room: String
)

@Entity(tableName = "placements")
data class PlacementEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val companyName: String,
    val roleTitle: String,
    val packageLpa: String,
    val minPctRequired: Int,
    val minAttendanceRequired: Int,
    val driveDate: String,
    val location: String,
    val description: String,
    val interviewDate: String,
    val appliedStudentIdsCsv: String = "",
    val selectedStudentIdsCsv: String = ""
) {
    fun appliedIds(): Set<Int> =
        appliedStudentIdsCsv.split(",").mapNotNull { it.trim().toIntOrNull() }.toSet()

    fun selectedIds(): Set<Int> =
        selectedStudentIdsCsv.split(",").mapNotNull { it.trim().toIntOrNull() }.toSet()
}

@Entity(
    tableName = "achievements",
    foreignKeys = [
        ForeignKey(
            entity = StudentEntity::class,
            parentColumns = ["id"],
            childColumns = ["studentId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("studentId")]
)
data class AchievementEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val studentId: Int,
    val title: String,
    val category: String,
    val description: String,
    val badgeType: String, // ACADEMIC, ATTENDANCE, CODING, COMPETITION, CERTIFICATION, PROJECT
    val earnedDate: String,
    val points: Int = 100
)

@Entity(tableName = "notifications")
data class NotificationEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val message: String,
    val targetRole: String, // ALL, ADMIN, TEACHER, STUDENT
    val priority: String,   // NORMAL, IMPORTANT, URGENT
    val category: String,
    val timestamp: Long = System.currentTimeMillis(),
    val isRead: Boolean = false
)

@Entity(tableName = "audit_logs")
data class AuditLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val actorName: String,
    val actorRole: String,
    val action: String,
    val targetEntity: String,
    val details: String,
    val timestamp: Long = System.currentTimeMillis()
)
