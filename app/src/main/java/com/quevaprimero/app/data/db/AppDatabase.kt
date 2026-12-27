package com.quevaprimero.app.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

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
        GlossaryLookupEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun verseDao(): VerseDao
    abstract fun userDataDao(): UserDataDao

    companion object {
        const val DB_NAME = "quevaprimero.db"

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
                    .fallbackToDestructiveMigration()
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
