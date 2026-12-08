package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        UserEntity::class,
        UniversityEntity::class,
        AcademicTrackConfigEntity::class,
        CourseEntity::class,
        LessonUnitEntity::class,
        QuizQuestionEntity::class,
        QuizAttemptEntity::class,
        GpaCourseEntryEntity::class,
        ChatThreadEntity::class,
        ChatMessageEntity::class,
        PaymentTransactionEntity::class,
        NotificationEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class StudentHubDatabase : RoomDatabase() {
    abstract fun dao(): StudentHubDao

    companion object {
        @Volatile
        private var INSTANCE: StudentHubDatabase? = null

        fun getInstance(context: Context): StudentHubDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    StudentHubDatabase::class.java,
                    "student_hub_ethiopia.db"
                )
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
