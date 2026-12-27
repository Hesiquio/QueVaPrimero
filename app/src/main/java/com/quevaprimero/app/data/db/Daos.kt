package com.quevaprimero.app.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface VerseDao {
    @Query("SELECT COUNT(*) FROM verses")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(verses: List<VerseEntity>)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAllIgnore(verses: List<VerseEntity>)

    @Query("SELECT * FROM verses WHERE bookId = :bookId AND chapter = :chapter ORDER BY verse ASC")
    suspend fun getChapterVerses(bookId: String, chapter: Int): List<VerseEntity>

    @Query("SELECT * FROM verses WHERE bookId = :bookId AND chapter = :chapter ORDER BY verse ASC")
    fun observeChapterVerses(bookId: String, chapter: Int): Flow<List<VerseEntity>>

    @Query("SELECT * FROM verses WHERE bookId = :bookId AND chapter = :chapter AND verse BETWEEN :startVerse AND :endVerse ORDER BY verse ASC")
    suspend fun getVerseRange(bookId: String, chapter: Int, startVerse: Int, endVerse: Int): List<VerseEntity>

    @Query("SELECT COUNT(*) FROM verses WHERE bookId = :bookId AND chapter = :chapter")
    suspend fun getChapterVerseCount(bookId: String, chapter: Int): Int

    @Query("""
        SELECT verses.* FROM verses
        JOIN verses_fts ON verses.id = verses_fts.rowid
        WHERE verses_fts MATCH :ftsQuery
        LIMIT 120
    """)
    suspend fun searchVersesFts(ftsQuery: String): List<VerseEntity>

    @Query("SELECT * FROM verses WHERE text LIKE '%' || :query || '%' LIMIT 120")
    suspend fun searchVersesLike(query: String): List<VerseEntity>
}

@Dao
interface UserDataDao {
    // Highlights
    @Query("SELECT * FROM highlights ORDER BY createdAt DESC")
    fun observeAllHighlights(): Flow<List<HighlightEntity>>

    @Query("SELECT * FROM highlights WHERE bookId = :bookId AND chapter = :chapter")
    fun observeChapterHighlights(bookId: String, chapter: Int): Flow<List<HighlightEntity>>

    @Query("SELECT * FROM highlights ORDER BY createdAt DESC")
    suspend fun getAllHighlightsSync(): List<HighlightEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertHighlight(highlight: HighlightEntity)

    @Query("DELETE FROM highlights WHERE verseKey = :verseKey")
    suspend fun deleteHighlight(verseKey: String)

    // Notes
    @Query("SELECT * FROM notes ORDER BY updatedAt DESC")
    fun observeAllNotes(): Flow<List<NoteEntity>>

    @Query("SELECT * FROM notes WHERE bookId = :bookId AND chapter = :chapter ORDER BY verse ASC, updatedAt DESC")
    fun observeChapterNotes(bookId: String, chapter: Int): Flow<List<NoteEntity>>

    @Query("SELECT * FROM notes WHERE content LIKE '%' || :query || '%' ORDER BY updatedAt DESC LIMIT 80")
    suspend fun searchNotes(query: String): List<NoteEntity>

    @Query("SELECT * FROM notes ORDER BY updatedAt DESC")
    suspend fun getAllNotesSync(): List<NoteEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertNote(note: NoteEntity): Long

    @Query("DELETE FROM notes WHERE id = :noteId")
    suspend fun deleteNote(noteId: Long)

    // Quick Thoughts (ADHD capture)
    @Query("SELECT * FROM quick_thoughts ORDER BY createdAt DESC")
    fun observeQuickThoughts(): Flow<List<QuickThoughtEntity>>

    @Query("SELECT * FROM quick_thoughts ORDER BY createdAt DESC")
    suspend fun getAllQuickThoughtsSync(): List<QuickThoughtEntity>

    @Query("SELECT * FROM quick_thoughts WHERE content LIKE '%' || :query || '%' ORDER BY createdAt DESC LIMIT 60")
    suspend fun searchQuickThoughts(query: String): List<QuickThoughtEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuickThought(thought: QuickThoughtEntity): Long

    @Query("DELETE FROM quick_thoughts WHERE id = :id")
    suspend fun deleteQuickThought(id: Long)

    // Reading Progress
    @Query("SELECT * FROM reading_progress ORDER BY completedAt ASC")
    fun observeReadingProgress(): Flow<List<ReadingProgressEntity>>

    @Query("SELECT * FROM reading_progress")
    suspend fun getAllProgressSync(): List<ReadingProgressEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProgress(progress: ReadingProgressEntity)

    @Query("DELETE FROM reading_progress WHERE unitId = :unitId")
    suspend fun deleteProgress(unitId: String)

    // Reflection Answers
    @Query("SELECT * FROM reflection_answers ORDER BY updatedAt DESC")
    fun observeReflections(): Flow<List<ReflectionAnswerEntity>>

    @Query("SELECT * FROM reflection_answers WHERE bookId = :bookId AND chapter = :chapter")
    fun observeChapterReflections(bookId: String, chapter: Int): Flow<List<ReflectionAnswerEntity>>

    @Query("SELECT * FROM reflection_answers WHERE answer LIKE '%' || :query || '%' OR question LIKE '%' || :query || '%' ORDER BY updatedAt DESC LIMIT 60")
    suspend fun searchReflections(query: String): List<ReflectionAnswerEntity>

    @Query("SELECT * FROM reflection_answers ORDER BY updatedAt DESC")
    suspend fun getAllReflectionsSync(): List<ReflectionAnswerEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertReflection(answer: ReflectionAnswerEntity)

    // Quiz Answers
    @Query("SELECT * FROM quiz_answers")
    fun observeQuizAnswers(): Flow<List<QuizAnswerEntity>>

    @Query("SELECT * FROM quiz_answers")
    suspend fun getAllQuizAnswersSync(): List<QuizAnswerEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertQuizAnswer(answer: QuizAnswerEntity)

    // Activity Days
    @Query("SELECT * FROM activity_days ORDER BY epochDay DESC")
    fun observeActivityDays(): Flow<List<ActivityDayEntity>>

    @Query("SELECT * FROM activity_days ORDER BY epochDay ASC")
    suspend fun getAllActivityDaysSync(): List<ActivityDayEntity>

    @Query("SELECT * FROM activity_days WHERE epochDay = :epochDay")
    suspend fun getActivityDay(epochDay: Long): ActivityDayEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertActivityDay(day: ActivityDayEntity)

    // Medals
    @Query("SELECT * FROM unlocked_medals ORDER BY unlockedAt DESC")
    fun observeUnlockedMedals(): Flow<List<UnlockedMedalEntity>>

    @Query("SELECT * FROM unlocked_medals")
    suspend fun getUnlockedMedalsSync(): List<UnlockedMedalEntity>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertMedal(medal: UnlockedMedalEntity): Long

    // Glossary Lookups
    @Query("SELECT * FROM glossary_lookups")
    fun observeGlossaryLookups(): Flow<List<GlossaryLookupEntity>>

    @Query("SELECT * FROM glossary_lookups")
    suspend fun getGlossaryLookupsSync(): List<GlossaryLookupEntity>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertGlossaryLookup(lookup: GlossaryLookupEntity)

    // Bulk replace helpers for .qvp.json Restore
    @Query("DELETE FROM highlights")
    suspend fun clearHighlights()

    @Query("DELETE FROM notes")
    suspend fun clearNotes()

    @Query("DELETE FROM quick_thoughts")
    suspend fun clearQuickThoughts()

    @Query("DELETE FROM reading_progress")
    suspend fun clearProgress()

    @Query("DELETE FROM reflection_answers")
    suspend fun clearReflections()

    @Query("DELETE FROM quiz_answers")
    suspend fun clearQuizAnswers()

    @Query("DELETE FROM activity_days")
    suspend fun clearActivityDays()

    @Query("DELETE FROM unlocked_medals")
    suspend fun clearMedals()

    @Query("DELETE FROM glossary_lookups")
    suspend fun clearGlossaryLookups()

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHighlights(items: List<HighlightEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotes(items: List<NoteEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuickThoughts(items: List<QuickThoughtEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProgressList(items: List<ReadingProgressEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReflections(items: List<ReflectionAnswerEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuizAnswers(items: List<QuizAnswerEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertActivityDays(items: List<ActivityDayEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMedals(items: List<UnlockedMedalEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGlossaryLookups(items: List<GlossaryLookupEntity>)

    // Studies & Sermons (Exégesis, Hermenéutica y Homilética)
    @Query("SELECT * FROM studies ORDER BY updatedAt DESC")
    fun observeStudies(): Flow<List<StudyEntity>>

    @Query("SELECT * FROM studies ORDER BY updatedAt DESC")
    suspend fun getAllStudiesSync(): List<StudyEntity>

    @Query("SELECT * FROM studies WHERE id = :id")
    suspend fun getStudyById(id: Long): StudyEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertStudy(study: StudyEntity): Long

    @Query("DELETE FROM studies WHERE id = :id")
    suspend fun deleteStudy(id: Long)

    @Query("DELETE FROM studies")
    suspend fun clearStudies()

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStudies(items: List<StudyEntity>)
}
