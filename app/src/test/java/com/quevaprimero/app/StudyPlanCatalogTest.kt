package com.quevaprimero.app

import com.quevaprimero.app.data.db.StudyEntity
import com.quevaprimero.app.data.seed.FullBibleCatalog
import com.quevaprimero.app.data.seed.StudyPlanCatalog
import com.quevaprimero.app.data.seed.Testament
import com.quevaprimero.app.data.study.SavedOriginalWord
import com.quevaprimero.app.data.study.SermonPoint
import com.quevaprimero.app.data.study.SpanishOriginalLexicon
import com.quevaprimero.app.data.study.StudyExporter
import com.quevaprimero.app.data.study.StudyJsonCodec
import com.quevaprimero.app.data.update.UpdateChecker
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class StudyPlanCatalogTest {

    @Test
    fun readingPlanHas4Stages8BooksAnd124Chapters() {
        assertEquals(4, StudyPlanCatalog.stages.size)
        assertEquals(8, StudyPlanCatalog.books.size)
        assertEquals(124, StudyPlanCatalog.books.sumOf { it.chapters })
    }

    @Test
    fun fullBibleCatalogHasAll66BooksAnd1189Chapters() {
        assertEquals(66, FullBibleCatalog.allBooks.size)
        assertEquals(39, FullBibleCatalog.allBooks.count { it.testament == Testament.OLD })
        assertEquals(27, FullBibleCatalog.allBooks.count { it.testament == Testament.NEW })
        assertEquals(1189, FullBibleCatalog.allBooks.sumOf { it.chapters })
    }

    @Test
    fun scriptureReferenceParserHandlesSpanishRefs() {
        val ps23 = FullBibleCatalog.parseReference("Salmos 23")
        assertNotNull(ps23)
        assertEquals("PSA", ps23!!.book.id)
        assertEquals(23, ps23.chapter)

        val jn316 = FullBibleCatalog.parseReference("Juan 3:16")
        assertNotNull(jn316)
        assertEquals("JHN", jn316!!.book.id)
        assertEquals(3, jn316.chapter)
        assertEquals(16, jn316.verse)

        val firstJn = FullBibleCatalog.parseReference("1 juan 4:8")
        assertNotNull(firstJn)
        assertEquals("1JN", firstJn!!.book.id)
        assertEquals(4, firstJn.chapter)
        assertEquals(8, firstJn.verse)

        val rom = FullBibleCatalog.parseReference("rom 8:28")
        assertNotNull(rom)
        assertEquals("ROM", rom!!.book.id)
        assertEquals(8, rom.chapter)
        assertEquals(28, rom.verse)
    }

    @Test
    fun all20MedalsHavePromiseVersesAndHopeNotes() {
        assertEquals(20, StudyPlanCatalog.medals.size)
        for (medal in StudyPlanCatalog.medals) {
            assertTrue(medal.promiseRef.isNotBlank())
            assertTrue(medal.promiseText.isNotBlank())
            assertTrue(medal.hopeNote.isNotBlank())
            assertNotNull(FullBibleCatalog.byId[medal.promiseBookId])
        }
    }

    @Test
    fun spanishOriginalLexiconNormalizesAndResolvesKeyTerms() {
        val logos = SpanishOriginalLexicon.lookup("G3056")
        assertNotNull(logos)
        assertEquals("lógos", logos!!.transliteration)

        val agape = SpanishOriginalLexicon.lookup("G26")
        assertNotNull(agape)
        assertEquals("G0026", agape!!.strongs)

        val hesed = SpanishOriginalLexicon.lookup("H2617")
        assertNotNull(hesed)
        assertTrue(hesed!!.spanishMeaning.contains("Amor fiel"))
    }

    @Test
    fun studyCodecAndExportersFormatProperly() {
        val words = listOf(SavedOriginalWord("G3056", "λόγος", "lógos", "Sustantivo", "Palabra viva"))
        val points = listOf(SermonPoint("Jesús es la Luz", "Juan 1:4-5", "La oscuridad no puede vencerla", "Una vela en un cuarto oscuro"))
        val study = StudyEntity(
            title = "La Palabra hecha carne",
            passageRef = "Juan 1:1-14",
            passageText = "En el principio ya existía la Palabra",
            centralIdea = "Jesús revela plenamente al Padre",
            originalWordsJson = StudyJsonCodec.encodeWords(words),
            outlinePointsJson = StudyJsonCodec.encodePoints(points)
        )

        val wa = StudyExporter.buildWhatsAppText(study)
        assertTrue(wa.contains("La Palabra hecha carne"))
        assertTrue(wa.contains("G3056"))
        assertTrue(wa.contains("Jesús es la Luz"))

        val md = StudyExporter.buildMarkdown(study)
        assertTrue(md.contains("# La Palabra hecha carne"))
        assertTrue(md.contains("## 1. Exégesis"))
        assertTrue(md.contains("## 2. Hermenéutica"))
        assertTrue(md.contains("## 3. Homilética"))

        val jsonRoundTrip = StudyJsonCodec.decodeShareable(
            StudyJsonCodec.encodeShareable(StudyExporter.toShareablePackage(study))
        )
        assertEquals("La Palabra hecha carne", jsonRoundTrip.title)
        assertEquals(1, jsonRoundTrip.originalWords.size)
        assertEquals(1, jsonRoundTrip.outlinePoints.size)
    }

    @Test
    fun all124ChaptersHaveStudyGuidesWithValidQuizzes() {
        for (book in StudyPlanCatalog.books) {
            for (ch in 1..book.chapters) {
                val guide = StudyPlanCatalog.getStudyGuide(book.id, ch)
                assertTrue(guide.title.isNotBlank())
                assertTrue(guide.quiz.options.size == 3)
                assertTrue(guide.quiz.correctIndex in 0..2)
                assertTrue(guide.reflectionPrompt.isNotBlank())
            }
        }
    }

    @Test
    fun microBlockSplitterChunksLongChaptersCleanly() {
        val longUnits = StudyPlanCatalog.buildUnitsForChapter("LUK", 1, 80, microBlocksEnabled = true)
        assertEquals(4, longUnits.size)
        assertEquals(1, longUnits.first().startVerse)
        assertEquals(80, longUnits.last().endVerse)

        val shortUnits = StudyPlanCatalog.buildUnitsForChapter("1JN", 1, 10, microBlocksEnabled = true)
        assertEquals(1, shortUnits.size)

        val fullChapter = StudyPlanCatalog.buildUnitsForChapter("LUK", 1, 80, microBlocksEnabled = false)
        assertEquals(1, fullChapter.size)
        assertEquals(80, fullChapter.first().endVerse)
    }

    @Test
    fun glossaryDetectsTermsInSpanishPassage() {
        val found = StudyPlanCatalog.findTermsInText("En el principio era la Palabra y la luz resplandece con gracia y vida eterna.")
        val ids = found.map { it.id }.toSet()
        assertTrue("verbo" in ids)
        assertTrue("luz" in ids)
        assertTrue("gracia" in ids)
        assertTrue("vida_eterna" in ids)
    }

    @Test
    fun updateCheckerComparesSemanticVersionsCorrectly() {
        assertTrue(UpdateChecker.isNewerVersion("v1.3.1", "1.3.0"))
        assertTrue(UpdateChecker.isNewerVersion("v2.0.0", "1.3.0"))
        assertTrue(UpdateChecker.isNewerVersion("1.10.0", "1.9.9"))
        assertFalse(UpdateChecker.isNewerVersion("v1.3.0", "1.3.0"))
        assertFalse(UpdateChecker.isNewerVersion("v1.2.2", "1.3.0"))
        assertFalse(UpdateChecker.isNewerVersion("v0.9.9", "1.3.0"))
    }

    @Test
    fun ambientMusicCatalogHas32ValidTracksAndValidWikimediaUrls() {
        val tracks = com.quevaprimero.app.audio.AmbientMusicCatalog.tracks
        assertEquals(32, tracks.size)
        assertEquals(tracks.size, tracks.map { it.id }.toSet().size)
        for (cat in com.quevaprimero.app.audio.MusicCategory.entries) {
            assertTrue(com.quevaprimero.app.audio.AmbientMusicCatalog.tracksForCategory(cat).isNotEmpty())
        }
        for (track in tracks) {
            val urls = com.quevaprimero.app.audio.AmbientMusicCatalog.buildWikimediaUrls(track.wikimediaFileName)
            assertEquals(2, urls.size)
            assertTrue(urls[0].startsWith("https://upload.wikimedia.org/wikipedia/commons/"))
            assertTrue(urls[1].startsWith("https://commons.wikimedia.org/wiki/Special:FilePath/"))
        }
        assertTrue(com.quevaprimero.app.audio.AmbientMusicManager.isSupportedAudioFile("Alabanza.mp3", ""))
        assertTrue(com.quevaprimero.app.audio.AmbientMusicManager.isSupportedAudioFile("cancion.m4a", ""))
        assertFalse(com.quevaprimero.app.audio.AmbientMusicManager.isSupportedAudioFile("foto.jpg", "image/jpeg"))
        assertEquals("Sublime Gracia", com.quevaprimero.app.audio.AmbientMusicManager.stripAudioExtension("Sublime Gracia.mp3"))
    }

    @Test
    fun nextUncompletedTargetAdvancesAcrossChaptersBooksAndMicroBlocks() {
        // Sequential chapter advance: 1 Juan 1 -> 1 Juan 2
        val after1Jn1 = StudyPlanCatalog.nextUncompletedTarget(
            fromBookId = "1JN",
            fromChapter = 1,
            fromUnitIndex = 0,
            totalUnitsInChapter = 1,
            completedUnitIds = setOf("1JN:1:0"),
            completedChapters = setOf("1JN:1")
        )
        assertEquals("1JN", after1Jn1?.bookId)
        assertEquals(2, after1Jn1?.chapter)
        assertEquals(0, after1Jn1?.unitIndex)

        // Book boundary transition: 1 Juan 5 -> 2 Juan 1
        val after1Jn5 = StudyPlanCatalog.nextUncompletedTarget(
            fromBookId = "1JN",
            fromChapter = 5,
            fromUnitIndex = 0,
            totalUnitsInChapter = 1,
            completedUnitIds = setOf("1JN:5:0"),
            completedChapters = setOf("1JN:1", "1JN:2", "1JN:3", "1JN:4", "1JN:5")
        )
        assertEquals("2JN", after1Jn5?.bookId)
        assertEquals(1, after1Jn5?.chapter)

        // Micro-block advance within same chapter: Juan 1 Part 1 -> Juan 1 Part 2
        val nextMicroBlock = StudyPlanCatalog.nextUncompletedTarget(
            fromBookId = "JHN",
            fromChapter = 1,
            fromUnitIndex = 0,
            totalUnitsInChapter = 3,
            completedUnitIds = setOf("JHN:1:0"),
            completedChapters = setOf("JHN:1")
        )
        assertEquals("JHN", nextMicroBlock?.bookId)
        assertEquals(1, nextMicroBlock?.chapter)
        assertEquals(1, nextMicroBlock?.unitIndex)

        // Skips already-completed chapters (1 Juan 2 already done -> jump to 1 Juan 3)
        val skipAlreadyDone = StudyPlanCatalog.nextUncompletedTarget(
            fromBookId = "1JN",
            fromChapter = 1,
            fromUnitIndex = 0,
            totalUnitsInChapter = 1,
            completedUnitIds = setOf("1JN:1:0", "1JN:2:0"),
            completedChapters = setOf("1JN:1", "1JN:2")
        )
        assertEquals("1JN", skipAlreadyDone?.bookId)
        assertEquals(3, skipAlreadyDone?.chapter)

        // All 124 chapters completed -> returns null
        val allChapters = StudyPlanCatalog.books.flatMap { b -> (1..b.chapters).map { "${b.id}:$it" } }.toSet()
        val allDone = StudyPlanCatalog.nextUncompletedTarget(
            fromBookId = "ACT",
            fromChapter = 28,
            fromUnitIndex = 0,
            totalUnitsInChapter = 1,
            completedUnitIds = setOf("ACT:28:0"),
            completedChapters = allChapters
        )
        assertEquals(null, allDone)
    }
}

