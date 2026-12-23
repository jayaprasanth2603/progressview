package com.example.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface ProgressViewDao {

    // Users & Auth
    @Query("SELECT * FROM users ORDER BY role ASC, displayName ASC")
    fun observeUsers(): Flow<List<UserEntity>>

    @Query("SELECT * FROM users WHERE (LOWER(email) = LOWER(:identifier) OR LOWER(username) = LOWER(:identifier)) LIMIT 1")
    suspend fun findUserByIdentifier(identifier: String): UserEntity?

    @Query("SELECT * FROM users WHERE id = :id LIMIT 1")
    suspend fun findUserById(id: Int): UserEntity?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertUser(user: UserEntity): Long

    @Update
    suspend fun updateUser(user: UserEntity)

    @Query("DELETE FROM users WHERE id = :id")
    suspend fun deleteUserById(id: Int)

    @Query("SELECT COUNT(*) FROM users")
    suspend fun countUsers(): Int

    // Departments
    @Query("SELECT * FROM departments ORDER BY code ASC")
    fun observeDepartments(): Flow<List<DepartmentEntity>>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertDepartment(dept: DepartmentEntity): Long

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertDepartments(depts: List<DepartmentEntity>): List<Long>

    @Update
    suspend fun updateDepartment(dept: DepartmentEntity)

    @Delete
    suspend fun deleteDepartment(dept: DepartmentEntity)

    // Teachers
    @Query("SELECT * FROM teachers ORDER BY name ASC")
    fun observeTeachers(): Flow<List<TeacherEntity>>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertTeacher(teacher: TeacherEntity): Long

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertTeachers(teachers: List<TeacherEntity>): List<Long>

    @Update
    suspend fun updateTeacher(teacher: TeacherEntity)

    @Delete
    suspend fun deleteTeacher(teacher: TeacherEntity)

    // Students
    @Query("SELECT * FROM students ORDER BY name ASC")
    fun observeStudents(): Flow<List<StudentEntity>>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertStudent(student: StudentEntity): Long

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertStudents(students: List<StudentEntity>): List<Long>

    @Update
    suspend fun updateStudent(student: StudentEntity)

    @Delete
    suspend fun deleteStudent(student: StudentEntity)

    // Subjects
    @Query("SELECT * FROM subjects ORDER BY semester ASC, code ASC")
    fun observeSubjects(): Flow<List<SubjectEntity>>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertSubject(subject: SubjectEntity): Long

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertSubjects(subjects: List<SubjectEntity>): List<Long>

    @Update
    suspend fun updateSubject(subject: SubjectEntity)

    @Delete
    suspend fun deleteSubject(subject: SubjectEntity)

    // Attendance
    @Query("SELECT * FROM attendance_records ORDER BY date DESC, period ASC")
    fun observeAttendance(): Flow<List<AttendanceEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAttendance(record: AttendanceEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAttendanceBatch(records: List<AttendanceEntity>)

    // Marks
    @Query("SELECT * FROM marks_records ORDER BY subjectId ASC")
    fun observeMarks(): Flow<List<MarksEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMarks(marks: MarksEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMarksBatch(marksList: List<MarksEntity>)

    @Delete
    suspend fun deleteMarks(marks: MarksEntity)

    // Timetable
    @Query("SELECT * FROM timetable_entries ORDER BY period ASC")
    fun observeTimetable(): Flow<List<TimetableEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTimetableEntry(entry: TimetableEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTimetableBatch(entries: List<TimetableEntity>)

    @Delete
    suspend fun deleteTimetableEntry(entry: TimetableEntity)

    // Placements
    @Query("SELECT * FROM placements ORDER BY driveDate ASC")
    fun observePlacements(): Flow<List<PlacementEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPlacement(placement: PlacementEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPlacements(placements: List<PlacementEntity>)

    @Update
    suspend fun updatePlacement(placement: PlacementEntity)

    @Delete
    suspend fun deletePlacement(placement: PlacementEntity)

    // Achievements
    @Query("SELECT * FROM achievements ORDER BY earnedDate DESC")
    fun observeAchievements(): Flow<List<AchievementEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAchievement(achievement: AchievementEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAchievements(achievements: List<AchievementEntity>)

    @Delete
    suspend fun deleteAchievement(achievement: AchievementEntity)

    // Notifications
    @Query("SELECT * FROM notifications ORDER BY timestamp DESC")
    fun observeNotifications(): Flow<List<NotificationEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotification(notification: NotificationEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotifications(notifications: List<NotificationEntity>)

    @Query("UPDATE notifications SET isRead = 1 WHERE id = :id")
    suspend fun markNotificationRead(id: Int)

    @Query("UPDATE notifications SET isRead = 1")
    suspend fun markAllNotificationsRead()

    @Delete
    suspend fun deleteNotification(notification: NotificationEntity)

    // Audit logs
    @Query("SELECT * FROM audit_logs ORDER BY timestamp DESC LIMIT 200")
    fun observeAuditLogs(): Flow<List<AuditLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAuditLog(log: AuditLogEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAuditLogs(logs: List<AuditLogEntity>)

    @Query("SELECT COUNT(*) FROM departments")
    suspend fun countDepartments(): Int

    // Clear helpers for Demo Reset (delete child tables before parent tables)
    @Query("DELETE FROM audit_logs") suspend fun clearAuditLogs()
    @Query("DELETE FROM notifications") suspend fun clearNotifications()
    @Query("DELETE FROM achievements") suspend fun clearAchievements()
    @Query("DELETE FROM placements") suspend fun clearPlacements()
    @Query("DELETE FROM timetable_entries") suspend fun clearTimetable()
    @Query("DELETE FROM marks_records") suspend fun clearMarks()
    @Query("DELETE FROM attendance_records") suspend fun clearAttendance()
    @Query("DELETE FROM subjects") suspend fun clearSubjects()
    @Query("DELETE FROM students") suspend fun clearStudents()
    @Query("DELETE FROM teachers") suspend fun clearTeachers()
    @Query("DELETE FROM departments") suspend fun clearDepartments()
    @Query("DELETE FROM users") suspend fun clearUsers()
}
