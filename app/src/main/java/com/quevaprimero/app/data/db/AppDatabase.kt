package com.quevaprimero.app.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        VerseEntity::class,
        VerseFtsEntity::class,
        HighlightEntity::class,
        NoteEntity::class,
        QuickThoughtEntity::class,
        ReadingProgressEntity::class,
        ReflectionAnswerEntity::class,
        QuizAnswerEntity::class,
        ActivityDayEntity::class,
        UnlockedMedalEntity::class,
        GlossaryLookupEntity::class,
        StudyEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun verseDao(): VerseDao
    abstract fun userDataDao(): UserDataDao

    companion object {
        const val DB_NAME = "quevaprimero.db"

        /** Non-destructive migration from v1 (v1.0/v1.1) to v2 (v1.2): adds studies table preserving all user data. */
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `studies` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `title` TEXT NOT NULL,
                        `passageRef` TEXT NOT NULL,
                        `passageText` TEXT NOT NULL,
                        `authorAndAudience` TEXT NOT NULL,
                        `historicalContext` TEXT NOT NULL,
                        `originalWordsJson` TEXT NOT NULL,
                        `crossReferences` TEXT NOT NULL,
                        `centralIdea` TEXT NOT NULL,
                        `aboutGod` TEXT NOT NULL,
                        `timelessPrinciple` TEXT NOT NULL,
                        `introduction` TEXT NOT NULL,
                        `outlinePointsJson` TEXT NOT NULL,
                        `application` TEXT NOT NULL,
                        `prayerCall` TEXT NOT NULL,
                        `targetMinutes` INTEGER NOT NULL,
                        `createdAt` INTEGER NOT NULL,
                        `updatedAt` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
            }
        }

        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    DB_NAME
                )
                    // TRUNCATE journal mode keeps all data in the single quevaprimero.db file,
                    // ensuring clean Android Auto Backup to Google Drive without stray WAL files.
                    .setJournalMode(JournalMode.TRUNCATE)
                    .addMigrations(MIGRATION_1_2)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
