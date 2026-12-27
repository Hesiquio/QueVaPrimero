package com.quevaprimero.app

import com.quevaprimero.app.data.seed.StudyPlanCatalog
import org.junit.Assert.assertEquals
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
