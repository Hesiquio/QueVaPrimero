package com.quevaprimero.app

import com.quevaprimero.app.data.seed.FullBibleCatalog
import com.quevaprimero.app.data.seed.StudyPlanCatalog
import com.quevaprimero.app.data.seed.Testament
import org.junit.Assert.assertEquals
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
    fun all18MedalsHavePromiseVersesAndHopeNotes() {
        assertEquals(18, StudyPlanCatalog.medals.size)
        for (medal in StudyPlanCatalog.medals) {
            assertTrue(medal.promiseRef.isNotBlank())
            assertTrue(medal.promiseText.isNotBlank())
            assertTrue(medal.hopeNote.isNotBlank())
            assertNotNull(FullBibleCatalog.byId[medal.promiseBookId])
        }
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
}
