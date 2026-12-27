package com.quevaprimero.app.data.seed

import android.content.Context
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.text.Normalizer

enum class Testament(val label: String) {
    OLD("Antiguo Testamento"),
    NEW("Nuevo Testamento")
}

data class BibleBookInfo(
    val order: Int,
    val id: String,
    val name: String,
    val chapters: Int,
    val testament: Testament,
    val category: String,
    val aliases: List<String> = emptyList()
)

data class ParsedScriptureRef(
    val book: BibleBookInfo,
    val chapter: Int,
    val verse: Int? = null
) {
    val label: String
        get() = if (verse != null) "${book.name} $chapter:$verse" else "${book.name} $chapter"
}

@Serializable
data class DailyVerseItem(
    val b: String,
    val n: String,
    val c: Int,
    val v: Int,
    val t: String,
    val g: String
) {
    val reference: String get() = "$n $c:$v"
}

object FullBibleCatalog {

    val allBooks: List<BibleBookInfo> = listOf(
        // Antiguo Testamento (39 libros)
        BibleBookInfo(1, "GEN", "Génesis", 50, Testament.OLD, "Pentateuco", listOf("gen", "gn")),
        BibleBookInfo(2, "EXO", "Éxodo", 40, Testament.OLD, "Pentateuco", listOf("exo", "ex")),
        BibleBookInfo(3, "LEV", "Levítico", 27, Testament.OLD, "Pentateuco", listOf("lev", "lv")),
        BibleBookInfo(4, "NUM", "Números", 36, Testament.OLD, "Pentateuco", listOf("num", "nm")),
        BibleBookInfo(5, "DEU", "Deuteronomio", 34, Testament.OLD, "Pentateuco", listOf("deut", "deu", "dt")),
        BibleBookInfo(6, "JOS", "Josué", 24, Testament.OLD, "Históricos", listOf("jos")),
        BibleBookInfo(7, "JDG", "Jueces", 21, Testament.OLD, "Históricos", listOf("jue", "jueces")),
        BibleBookInfo(8, "RUT", "Rut", 4, Testament.OLD, "Históricos", listOf("rut")),
        BibleBookInfo(9, "1SA", "1 Samuel", 31, Testament.OLD, "Históricos", listOf("1 sam", "1sam", "1s")),
        BibleBookInfo(10, "2SA", "2 Samuel", 24, Testament.OLD, "Históricos", listOf("2 sam", "2sam", "2s")),
        BibleBookInfo(11, "1KI", "1 Reyes", 22, Testament.OLD, "Históricos", listOf("1 rey", "1rey", "1r")),
        BibleBookInfo(12, "2KI", "2 Reyes", 25, Testament.OLD, "Históricos", listOf("2 rey", "2rey", "2r")),
        BibleBookInfo(13, "1CH", "1 Crónicas", 29, Testament.OLD, "Históricos", listOf("1 cro", "1cro", "1cr")),
        BibleBookInfo(14, "2CH", "2 Crónicas", 36, Testament.OLD, "Históricos", listOf("2 cro", "2cro", "2cr")),
        BibleBookInfo(15, "EZR", "Esdras", 10, Testament.OLD, "Históricos", listOf("esd")),
        BibleBookInfo(16, "NEH", "Nehemías", 13, Testament.OLD, "Históricos", listOf("neh")),
        BibleBookInfo(17, "EST", "Ester", 10, Testament.OLD, "Históricos", listOf("est")),
        BibleBookInfo(18, "JOB", "Job", 42, Testament.OLD, "Poéticos y Sabiduría", listOf("job")),
        BibleBookInfo(19, "PSA", "Salmos", 150, Testament.OLD, "Poéticos y Sabiduría", listOf("salmo", "sal", "ps")),
        BibleBookInfo(20, "PRO", "Proverbios", 31, Testament.OLD, "Poéticos y Sabiduría", listOf("prov", "pro", "pr")),
        BibleBookInfo(21, "ECC", "Eclesiastés", 12, Testament.OLD, "Poéticos y Sabiduría", listOf("ecl", "ecles")),
        BibleBookInfo(22, "SNG", "Cantar de los Cantares", 8, Testament.OLD, "Poéticos y Sabiduría", listOf("cantares", "cant", "cnt")),
        BibleBookInfo(23, "ISA", "Isaías", 66, Testament.OLD, "Profetas Mayores", listOf("isa", "is")),
        BibleBookInfo(24, "JER", "Jeremías", 52, Testament.OLD, "Profetas Mayores", listOf("jer")),
        BibleBookInfo(25, "LAM", "Lamentaciones", 5, Testament.OLD, "Profetas Mayores", listOf("lam")),
        BibleBookInfo(26, "EZK", "Ezequiel", 48, Testament.OLD, "Profetas Mayores", listOf("eze", "ez")),
        BibleBookInfo(27, "DAN", "Daniel", 12, Testament.OLD, "Profetas Mayores", listOf("dan", "dn")),
        BibleBookInfo(28, "HOS", "Oseas", 14, Testament.OLD, "Profetas Menores", listOf("os", "ose")),
        BibleBookInfo(29, "JOL", "Joel", 3, Testament.OLD, "Profetas Menores", listOf("jl")),
        BibleBookInfo(30, "AMO", "Amós", 9, Testament.OLD, "Profetas Menores", listOf("am")),
        BibleBookInfo(31, "OBA", "Abdías", 1, Testament.OLD, "Profetas Menores", listOf("abd")),
        BibleBookInfo(32, "JON", "Jonás", 4, Testament.OLD, "Profetas Menores", listOf("jon")),
        BibleBookInfo(33, "MIC", "Miqueas", 7, Testament.OLD, "Profetas Menores", listOf("miq")),
        BibleBookInfo(34, "NAM", "Nahúm", 3, Testament.OLD, "Profetas Menores", listOf("nah")),
        BibleBookInfo(35, "HAB", "Habacuc", 3, Testament.OLD, "Profetas Menores", listOf("hab")),
        BibleBookInfo(36, "ZEP", "Sofonías", 3, Testament.OLD, "Profetas Menores", listOf("sof")),
        BibleBookInfo(37, "HAG", "Ageo", 2, Testament.OLD, "Profetas Menores", listOf("hag", "ag")),
        BibleBookInfo(38, "ZEC", "Zacarías", 14, Testament.OLD, "Profetas Menores", listOf("zac")),
        BibleBookInfo(39, "MAL", "Malaquías", 4, Testament.OLD, "Profetas Menores", listOf("mal")),

        // Nuevo Testamento (27 libros)
        BibleBookInfo(40, "MAT", "Mateo", 28, Testament.NEW, "Evangelios", listOf("mt", "mat")),
        BibleBookInfo(41, "MRK", "Marcos", 16, Testament.NEW, "Evangelios", listOf("mc", "mr", "mar")),
        BibleBookInfo(42, "LUK", "Lucas", 24, Testament.NEW, "Evangelios", listOf("lc", "luc")),
        BibleBookInfo(43, "JHN", "Juan", 21, Testament.NEW, "Evangelios", listOf("jn", "jhn")),
        BibleBookInfo(44, "ACT", "Hechos", 28, Testament.NEW, "Historia", listOf("hch", "hech", "act")),
        BibleBookInfo(45, "ROM", "Romanos", 16, Testament.NEW, "Cartas de Pablo", listOf("rom", "ro", "rm")),
        BibleBookInfo(46, "1CO", "1 Corintios", 16, Testament.NEW, "Cartas de Pablo", listOf("1 cor", "1cor", "1co")),
        BibleBookInfo(47, "2CO", "2 Corintios", 13, Testament.NEW, "Cartas de Pablo", listOf("2 cor", "2cor", "2co")),
        BibleBookInfo(48, "GAL", "Gálatas", 6, Testament.NEW, "Cartas de Pablo", listOf("gal", "ga")),
        BibleBookInfo(49, "EPH", "Efesios", 6, Testament.NEW, "Cartas de Pablo", listOf("ef", "efe", "eph")),
        BibleBookInfo(50, "PHP", "Filipenses", 4, Testament.NEW, "Cartas de Pablo", listOf("fil", "flp", "php")),
        BibleBookInfo(51, "COL", "Colosenses", 4, Testament.NEW, "Cartas de Pablo", listOf("col")),
        BibleBookInfo(52, "1TH", "1 Tesalonicenses", 5, Testament.NEW, "Cartas de Pablo", listOf("1 tes", "1tes", "1ts")),
        BibleBookInfo(53, "2TH", "2 Tesalonicenses", 3, Testament.NEW, "Cartas de Pablo", listOf("2 tes", "2tes", "2ts")),
        BibleBookInfo(54, "1TI", "1 Timoteo", 6, Testament.NEW, "Cartas de Pablo", listOf("1 tim", "1tim", "1ti")),
        BibleBookInfo(55, "2TI", "2 Timoteo", 4, Testament.NEW, "Cartas de Pablo", listOf("2 tim", "2tim", "2ti")),
        BibleBookInfo(56, "TIT", "Tito", 3, Testament.NEW, "Cartas de Pablo", listOf("tit")),
        BibleBookInfo(57, "PHM", "Filemón", 1, Testament.NEW, "Cartas de Pablo", listOf("flm", "filem")),
        BibleBookInfo(58, "HEB", "Hebreos", 13, Testament.NEW, "Cartas Generales", listOf("heb")),
        BibleBookInfo(59, "JAS", "Santiago", 5, Testament.NEW, "Cartas Generales", listOf("stg", "sant", "jas")),
        BibleBookInfo(60, "1PE", "1 Pedro", 5, Testament.NEW, "Cartas Generales", listOf("1 ped", "1ped", "1pe", "1p")),
        BibleBookInfo(61, "2PE", "2 Pedro", 3, Testament.NEW, "Cartas Generales", listOf("2 ped", "2ped", "2pe", "2p")),
        BibleBookInfo(62, "1JN", "1 Juan", 5, Testament.NEW, "Cartas Generales", listOf("1 jn", "1jn", "1juan")),
        BibleBookInfo(63, "2JN", "2 Juan", 1, Testament.NEW, "Cartas Generales", listOf("2 jn", "2jn", "2juan")),
        BibleBookInfo(64, "3JN", "3 Juan", 1, Testament.NEW, "Cartas Generales", listOf("3 jn", "3jn", "3juan")),
        BibleBookInfo(65, "JUD", "Judas", 1, Testament.NEW, "Cartas Generales", listOf("jud")),
        BibleBookInfo(66, "REV", "Apocalipsis", 22, Testament.NEW, "Profecía", listOf("ap", "apoc", "rev"))
    )

    val byId: Map<String, BibleBookInfo> = allBooks.associateBy { it.id }

    val oldTestamentIds: Set<String> = allBooks.filter { it.testament == Testament.OLD }.map { it.id }.toSet()
    val newTestamentIds: Set<String> = allBooks.filter { it.testament == Testament.NEW }.map { it.id }.toSet()

    fun getBookOrDefault(bookId: String): BibleBookInfo = byId[bookId] ?: byId.getValue("1JN")

    fun normalize(input: String): String {
        val decomposed = Normalizer.normalize(input.lowercase().trim(), Normalizer.Form.NFD)
        return decomposed.replace(Regex("\\p{InCombiningDiacriticalMarks}+"), "")
            .replace(Regex("\\s+"), " ")
    }

    /**
     * Parses direct scripture references such as:
     * "Salmos 23", "sal 23:1", "Juan 3:16", "1 Juan 4:8", "rom 8 28", "Génesis 1"
     */
    fun parseReference(rawQuery: String): ParsedScriptureRef? {
        val cleaned = normalize(rawQuery)
        if (cleaned.length < 2) return null

        val match = Regex("^([1-3]?\\s?[a-z]+(?:\\s+de\\s+los\\s+[a-z]+)?)\\s+(\\d+)(?:[:.,\\s]+(\\d+))?$")
            .find(cleaned) ?: return null

        val rawBook = match.groupValues[1].trim()
        val chapter = match.groupValues[2].toIntOrNull() ?: return null
        val verse = match.groupValues[3].takeIf { it.isNotEmpty() }?.toIntOrNull()

        val book = allBooks.firstOrNull { b ->
            val normName = normalize(b.name)
            normName == rawBook ||
                normName.startsWith(rawBook) ||
                b.aliases.any { normalize(it) == rawBook || normalize(it).replace(" ", "") == rawBook.replace(" ", "") } ||
                b.id.lowercase() == rawBook
        } ?: return null

        if (chapter !in 1..book.chapters) return null
        return ParsedScriptureRef(book = book, chapter = chapter, verse = verse)
    }

    private val json = Json { ignoreUnknownKeys = true }
    @Volatile
    private var cachedDailyVerses: List<DailyVerseItem>? = null

    fun loadDailyVerses(context: Context): List<DailyVerseItem> {
        cachedDailyVerses?.let { return it }
        val loaded = runCatching {
            val raw = context.assets.open("daily_verses.json").bufferedReader(Charsets.UTF_8).use { it.readText() }
            json.decodeFromString<List<DailyVerseItem>>(raw)
        }.getOrDefault(
            listOf(
                DailyVerseItem(
                    b = "MAT",
                    n = "Mateo",
                    c = 6,
                    v = 33,
                    t = "Busquen su reino en primer lugar, y su senda de justicia, y todo se les dará.",
                    g = "QueVaPrimero"
                )
            )
        )
        cachedDailyVerses = loaded
        return loaded
    }
}
