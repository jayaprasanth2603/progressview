package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        UserEntity::class,
        DepartmentEntity::class,
        TeacherEntity::class,
        StudentEntity::class,
        SubjectEntity::class,
        AttendanceEntity::class,
        MarksEntity::class,
        TimetableEntity::class,
        PlacementEntity::class,
        AchievementEntity::class,
        NotificationEntity::class,
        AuditLogEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class ProgressViewDatabase : RoomDatabase() {
    abstract fun dao(): ProgressViewDao

    companion object {
        @Volatile
        private var INSTANCE: ProgressViewDatabase? = null

        fun getInstance(context: Context): ProgressViewDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    ProgressViewDatabase::class.java,
                    "progressview_3d.db"
                )
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
