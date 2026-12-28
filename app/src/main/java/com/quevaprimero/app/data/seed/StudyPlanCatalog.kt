package com.quevaprimero.app.data.seed

data class PlanStage(
    val number: Int,
    val id: String,
    val title: String,
    val subtitle: String,
    val description: String,
    val bookIds: List<String>
)

data class PlanBook(
    val id: String,
    val name: String,
    val stageNumber: Int,
    val chapters: Int,
    val tagline: String,
    val whyNow: String,
    val keyFocus: String
)

data class QuizQuestion(
    val key: String,
    val question: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String
)

data class CrossConnection(
    val title: String,
    val targetBookId: String,
    val targetChapter: Int,
    val targetRef: String,
    val note: String
)

data class ChapterStudyGuide(
    val bookId: String,
    val chapter: Int,
    val title: String,
    val contextSummary: String,
    val whereWereWe: String,
    val quiz: QuizQuestion,
    val reflectionPrompt: String,
    val connection: CrossConnection? = null
)

data class ReadingUnit(
    val unitId: String,
    val bookId: String,
    val bookName: String,
    val stageNumber: Int,
    val chapter: Int,
    val unitIndex: Int,
    val totalUnitsInChapter: Int,
    val startVerse: Int,
    val endVerse: Int,
    val estimatedMinutes: Int
) {
    val label: String
        get() = if (totalUnitsInChapter > 1) {
            "$bookName $chapter:$startVerse-$endVerse (Parte ${unitIndex + 1}/$totalUnitsInChapter)"
        } else {
            "$bookName $chapter"
        }
}

data class GlossaryTerm(
    val id: String,
    val term: String,
    val aliases: List<String>,
    val shortDefinition: String,
    val deeperContext: String,
    val sampleRef: String
)

enum class MedalCategory(val title: String) {
    STAGES("Etapas del Plan"),
    HABITS("Hábito QueVaPrimero"),
    DEPTH("Profundidad y Estudio")
}

data class MedalDefinition(
    val id: String,
    val title: String,
    val subtitle: String,
    val category: MedalCategory,
    val emoji: String,
    val targetCount: Int,
    val promiseRef: String,
    val promiseBookId: String,
    val promiseChapter: Int,
    val promiseVerse: Int,
    val promiseText: String,
    val hopeNote: String
)

object StudyPlanCatalog {

    val mottoPhrases = listOf(
        "Dios antes que todo.",
        "Respira. Lo más importante va primero.",
        "Unos minutos con Jesús cambian todo el día.",
        "Sin prisa, sin culpa: solo Su Palabra primero.",
        "Busquen primero el reino de Dios (Mateo 6:33).",
        "En el principio ya existía la Palabra (Juan 1:1)."
    )

    val stages: List<PlanStage> = listOf(
        PlanStage(
            number = 1,
            id = "stage_1",
            title = "Fundamentos de la Fe",
            subtitle = "1, 2 y 3 Juan · 7 capítulos",
            description = "Cartas cortas y directas centradas en el amor de Dios, la luz, la verdad y quién es Jesús. La base ideal para empezar sin abrumarse.",
            bookIds = listOf("1JN", "2JN", "3JN")
        ),
        PlanStage(
            number = 2,
            id = "stage_2",
            title = "Identidad Profunda de Jesús",
            subtitle = "Evangelio de Juan · 21 capítulos",
            description = "Escrito por el mismo apóstol que las cartas anteriores. Descubre los grandes 'Yo Soy' de Jesús, su divinidad y el don de la vida eterna.",
            bookIds = listOf("JHN")
        ),
        PlanStage(
            number = 3,
            id = "stage_3",
            title = "Vida y Obra Histórica de Jesús",
            subtitle = "Marcos, Mateo y Lucas · 68 capítulos",
            description = "Los Evangelios Sinópticos: la acción directa en Marcos, el Mesías prometido en Mateo y la compasión detallada en Lucas.",
            bookIds = listOf("MRK", "MAT", "LUK")
        ),
        PlanStage(
            number = 4,
            id = "stage_4",
            title = "Impacto de Jesús en el Mundo",
            subtitle = "Hechos de los Apóstoles · 28 capítulos",
            description = "La continuación de Lucas: cómo el Espíritu Santo impulsó a la iglesia primitiva a llevar el mensaje de Jesús hasta los confines de la tierra.",
            bookIds = listOf("ACT")
        )
    )

    val books: List<PlanBook> = listOf(
        PlanBook(
            id = "1JN",
            name = "1 Juan",
            stageNumber = 1,
            chapters = 5,
            tagline = "Amor, luz y seguridad en Cristo",
            whyNow = "Es corta, profunda y aclara desde el día uno lo esencial del cristianismo: Dios es luz y Dios es amor.",
            keyFocus = "Caminar en la luz, amar en la práctica y tener certeza de la vida eterna."
        ),
        PlanBook(
            id = "2JN",
            name = "2 Juan",
            stageNumber = 1,
            chapters = 1,
            tagline = "Caminar en la verdad y el amor",
            whyNow = "Solo 13 versículos que unen dos pilares inseparables: amar de verdad sin soltar la enseñanza de Jesús.",
            keyFocus = "Equilibrio entre amor genuino y discernimiento espiritual."
        ),
        PlanBook(
            id = "3JN",
            name = "3 Juan",
            stageNumber = 1,
            chapters = 1,
            tagline = "Hospitalidad y fidelidad diaria",
            whyNow = "Una postal íntima de la iglesia primitiva que muestra cómo se vive la fe en lo cotidiano.",
            keyFocus = "Imitar lo bueno y servir con generosidad."
        ),
        PlanBook(
            id = "JHN",
            name = "Juan",
            stageNumber = 2,
            chapters = 21,
            tagline = "El Verbo hecho carne y los 'Yo Soy'",
            whyNow = "Mismo autor y vocabulario que 1–3 Juan (luz, vida, amor, creer). Profundiza en quién es Jesús antes de ver toda la narrativa histórica.",
            keyFocus = "Siete señales milagrosas y siete declaraciones 'Yo Soy' para que creas y tengas vida."
        ),
        PlanBook(
            id = "MRK",
            name = "Marcos",
            stageNumber = 3,
            chapters = 16,
            tagline = "El Siervo en acción inmediata",
            whyNow = "El evangelio más corto y ágil — perfecto para el ritmo dinámico: Jesús en movimiento, sanando, sirviendo y entregándose.",
            keyFocus = "La autoridad de Jesús en sus hechos y el camino de la cruz."
        ),
        PlanBook(
            id = "MAT",
            name = "Mateo",
            stageNumber = 3,
            chapters = 28,
            tagline = "El Mesías y el Reino de los Cielos",
            whyNow = "Conecta a Jesús con las promesas antiguas y reúne sus grandes discursos, empezando por el Sermón del Monte.",
            keyFocus = "El carácter del Reino, las parábolas y la Gran Comisión."
        ),
        PlanBook(
            id = "LUK",
            name = "Lucas",
            stageNumber = 3,
            chapters = 24,
            tagline = "La compasión y humanidad de Jesús",
            whyNow = "Un relato ordenado e histórico con énfasis en la oración, la alegría y la cercanía de Jesús con los marginados.",
            keyFocus = "El Salvador que busca lo perdido y prepara el puente hacia Hechos."
        ),
        PlanBook(
            id = "ACT",
            name = "Hechos",
            stageNumber = 4,
            chapters = 28,
            tagline = "El Espíritu Santo y la Iglesia naciente",
            whyNow = "Escrito por Lucas como segunda parte de su evangelio. Muestra cómo el mensaje de Jesús transforma vidas y naciones.",
            keyFocus = "Pentecostés, comunidad valiente y la expansión del evangelio."
        )
    )

    val booksById: Map<String, PlanBook> = books.associateBy { it.id }

    fun isInGuidedPlan(bookId: String): Boolean = bookId in booksById

    fun getBook(bookId: String): PlanBook = booksById[bookId] ?: run {
        val full = FullBibleCatalog.getBookOrDefault(bookId)
        PlanBook(
            id = full.id,
            name = full.name,
            stageNumber = 0,
            chapters = full.chapters,
            tagline = "${full.testament.label} · ${full.category}",
            whyNow = "Lectura libre de toda la Escritura (Versión Biblia Libre).",
            keyFocus = "Escuchar la voz de Dios en toda la Biblia."
        )
    }

    /**
     * Splits a chapter's verse count into ADHD-friendly micro-blocks (~14-22 verses, 2-4 min)
     * when [microBlocksEnabled] is true, or keeps 1 unit per chapter when false.
     */
    fun buildUnitsForChapter(
        bookId: String,
        chapter: Int,
        verseCount: Int,
        microBlocksEnabled: Boolean
    ): List<ReadingUnit> {
        val book = getBook(bookId)
        val safeCount = verseCount.coerceAtLeast(1)
        if (!microBlocksEnabled || safeCount <= 24) {
            val mins = ((safeCount / 7.5f).toInt()).coerceIn(2, 8)
            return listOf(
                ReadingUnit(
                    unitId = "$bookId:$chapter:0",
                    bookId = bookId,
                    bookName = book.name,
                    stageNumber = book.stageNumber,
                    chapter = chapter,
                    unitIndex = 0,
                    totalUnitsInChapter = 1,
                    startVerse = 1,
                    endVerse = safeCount,
                    estimatedMinutes = mins
                )
            )
        }
        val numChunks = when {
            safeCount <= 44 -> 2
            safeCount <= 66 -> 3
            else -> 4
        }
        val chunkSize = (safeCount + numChunks - 1) / numChunks
        val result = mutableListOf<ReadingUnit>()
        var start = 1
        var idx = 0
        while (start <= safeCount) {
            val end = (start + chunkSize - 1).coerceAtMost(safeCount)
            val count = end - start + 1
            val mins = ((count / 6.5f).toInt()).coerceIn(2, 4)
            result.add(
                ReadingUnit(
                    unitId = "$bookId:$chapter:$idx",
                    bookId = bookId,
                    bookName = book.name,
                    stageNumber = book.stageNumber,
                    chapter = chapter,
                    unitIndex = idx,
                    totalUnitsInChapter = numChunks,
                    startVerse = start,
                    endVerse = end,
                    estimatedMinutes = mins
                )
            )
            start = end + 1
            idx++
        }
        return result
    }

    // Handcrafted highlights and connections for pivotal chapters across all 8 books,
    // plus tailored guides for every remaining chapter so all 124 chapters have meaningful study prompts.
    private val curatedGuides: Map<String, ChapterStudyGuide> = listOf(
        ChapterStudyGuide(
            bookId = "1JN", chapter = 1,
            title = "Caminar en la Luz",
            contextSummary = "Juan inicia como testigo presencial de Jesús ('la Palabra de vida') y nos invita a vivir con honestidad delante de un Dios que es pura luz.",
            whereWereWe = "¡Empieza tu recorrido! Arrancamos con los fundamentos de la fe en 1 Juan.",
            quiz = QuizQuestion(
                key = "1JN:1",
                question = "Según 1 Juan 1, ¿qué sucede cuando confesamos sinceramente nuestros pecados a Dios?",
                options = listOf(
                    "Él es fiel y justo para perdonarnos y limpiarnos",
                    "Debemos esperar un año para volver a acercarnos",
                    "Solo perdona los errores pequeños"
                ),
                correctIndex = 0,
                explanation = "1 Juan 1:9 nos recuerda que Dios es fiel y justo para perdonar nuestros pecados y purificarnos de toda maldad."
            ),
            reflectionPrompt = "¿En qué área de tu vida necesitas hoy dejar de esconderte y caminar con sencillez en la luz de Dios?",
            connection = CrossConnection(
                title = "Conexión temática: La Luz",
                targetBookId = "JHN", targetChapter = 8, targetRef = "Juan 8:12",
                note = "Más adelante en el Evangelio de Juan verás a Jesús declarar: 'Yo soy la luz del mundo'."
            )
        ),
        ChapterStudyGuide(
            bookId = "1JN", chapter = 2,
            title = "Nuestro Defensor y el Nuevo Mandamiento",
            contextSummary = "Jesús es nuestro abogado ante el Padre; conocer a Dios se nota en obedecerle y amar a los demás, no en amar las cosas pasajeras del mundo.",
            whereWereWe = "En 1 Juan 1 vimos que Dios es luz y nos limpia cuando somos honestos con Él.",
            quiz = QuizQuestion(
                key = "1JN:2",
                question = "¿Cómo dice Juan que sabemos realmente que conocemos a Jesús?",
                options = listOf(
                    "Solo por repetir frases religiosas",
                    "Cuando guardamos sus mandamientos y amamos a nuestro prójimo",
                    "Cuando nunca tenemos dudas ni luchas"
                ),
                correctIndex = 1,
                explanation = "En 1 Juan 2:3-6 y 9-10, conocer a Jesús se refleja en vivir como Él vivió y amar a los hermanos."
            ),
            reflectionPrompt = "¿Qué cosa pasajera te roba hoy el primer lugar que le corresponde a Dios?",
            connection = CrossConnection(
                title = "El mandamiento del amor",
                targetBookId = "JHN", targetChapter = 13, targetRef = "Juan 13:34",
                note = "Este 'nuevo mandamiento' nace de las palabras de Jesús en la Última Cena."
            )
        ),
        ChapterStudyGuide(
            bookId = "1JN", chapter = 3,
            title = "Hijos Amados de Dios",
            contextSummary = "El asombro de ser llamados hijos de Dios transforma nuestra manera de vivir: el amor verdadero no se queda en palabras, sino en hechos concretos.",
            whereWereWe = "En 1 Juan 2 aprendimos a permanecer en Cristo y no poner lo pasajero antes que Dios.",
            quiz = QuizQuestion(
                key = "1JN:3",
                question = "¿Cómo define 1 Juan 3:16-18 el amor verdadero?",
                options = listOf(
                    "Un sentimiento pasajero sin acciones",
                    "Entregarse con hechos y verdad, mirando el ejemplo de Jesús",
                    "Evitar cualquier relación difícil"
                ),
                correctIndex = 1,
                explanation = "Conocemos el amor en que Jesús dio su vida por nosotros, y estamos llamados a amar con hechos y en verdad."
            ),
            reflectionPrompt = "¿Qué gesto pequeño y práctico de amor puedes tener hoy con alguien cercano?"
        ),
        ChapterStudyGuide(
            bookId = "1JN", chapter = 4,
            title = "Dios es Amor",
            contextSummary = "Uno de los capítulos más hermosos de toda la Biblia: el amor no empieza en nosotros hacia Dios, sino en que Dios nos amó primero y echó fuera el temor.",
            whereWereWe = "En 1 Juan 3 celebramos ser hijos de Dios llamados a amar en acción.",
            quiz = QuizQuestion(
                key = "1JN:4",
                question = "Según 1 Juan 4:18-19, ¿por qué podemos amar sin miedo?",
                options = listOf(
                    "Porque el amor perfecto de Dios echa fuera el temor y Él nos amó primero",
                    "Porque nunca cometemos errores",
                    "Porque dependemos de nuestra propia fuerza"
                ),
                correctIndex = 0,
                explanation = "Amamos porque Dios nos amó primero; su amor perfecto expulsa el miedo al castigo."
            ),
            reflectionPrompt = "¿Qué miedo te ha estado frenando últimamente que puedes entregarle hoy al amor perfecto de Dios?",
            connection = CrossConnection(
                title = "El origen del amor",
                targetBookId = "JHN", targetChapter = 3, targetRef = "Juan 3:16",
                note = "Juan profundiza esta misma verdad en el famoso diálogo de Jesús con Nicodemo."
            )
        ),
        ChapterStudyGuide(
            bookId = "1JN", chapter = 5,
            title = "Certeza de Vida Eterna",
            contextSummary = "Cierre triunfante de la carta: quien tiene al Hijo tiene la vida, y podemos orar con plena confianza sabiendo que Dios nos escucha.",
            whereWereWe = "En 1 Juan 4 vimos que Dios es amor y nos amó primero.",
            quiz = QuizQuestion(
                key = "1JN:5",
                question = "¿Con qué propósito principal escribió Juan estas cosas (1 Juan 5:13)?",
                options = listOf(
                    "Para generar duda e inseguridad",
                    "Para que los que creen en el Hijo de Dios sepan con certeza que tienen vida eterna",
                    "Solo como un registro histórico"
                ),
                correctIndex = 1,
                explanation = "Juan quiere que descanses en la seguridad de la vida eterna en Jesús."
            ),
            reflectionPrompt = "¿Qué oración confiada quieres presentarle hoy a Dios sabiendo que Él te escucha?"
        ),
        ChapterStudyGuide(
            bookId = "2JN", chapter = 1,
            title = "Verdad y Amor Unidos",
            contextSummary = "Una carta breve y cálida que anima a caminar juntos en la verdad que recibimos de Jesús y a proteger el corazón de enseñanzas engañosas.",
            whereWereWe = "Terminaste 1 Juan con la certeza de la vida eterna. Ahora leemos la breve carta de 2 Juan.",
            quiz = QuizQuestion(
                key = "2JN:1",
                question = "¿Qué dos virtudes mantiene inseparables 2 Juan?",
                options = listOf(
                    "Fama y riqueza",
                    "Amor y verdad",
                    "Prisa y ruido"
                ),
                correctIndex = 1,
                explanation = "Juan repite que el verdadero amor camina de la mano con la verdad de Cristo."
            ),
            reflectionPrompt = "¿Cómo puedes expresar hoy la verdad con un tono más amoroso y paciente?"
        ),
        ChapterStudyGuide(
            bookId = "3JN", chapter = 1,
            title = "Imitar lo Bueno",
            contextSummary = "Juan elogia la hospitalidad fiel de Gayo y anima a imitar siempre lo bueno. Con esto cierras la Etapa 1: Fundamentos de la Fe.",
            whereWereWe = "En 2 Juan vimos la unión de verdad y amor. Ahora cerramos las cartas de Juan.",
            quiz = QuizQuestion(
                key = "3JN:1",
                question = "¿Qué cualidad celebra Juan en Gayo y en Demetrio?",
                options = listOf(
                    "Su orgullo y protagonismo",
                    "Su fidelidad, hospitalidad y buen testimonio",
                    "Su silencio frente a los necesitados"
                ),
                correctIndex = 1,
                explanation = "Gayo apoya generosamente a los servidores del evangelio; Juan nos anima: 'no imites lo malo, sino lo bueno'."
            ),
            reflectionPrompt = "¿De qué manera sencilla puedes bendecir o animar hoy a alguien que sirve a los demás?"
        ),
        ChapterStudyGuide(
            bookId = "JHN", chapter = 1,
            title = "La Palabra se Hizo Carne",
            contextSummary = "¡Bienvenido a la Etapa 2! Juan presenta a Jesús como la Palabra eterna de Dios que vino a habitar entre nosotros llena de gracia y verdad.",
            whereWereWe = "Completaste los fundamentos en 1–3 Juan. Ahora conoces cara a cara al Jesús del que Juan hablaba.",
            quiz = QuizQuestion(
                key = "JHN:1",
                question = "¿Cómo llama Juan Bautista a Jesús al verlo acercarse en Juan 1:29?",
                options = listOf(
                    "El Cordero de Dios que quita el pecado del mundo",
                    "Un simple maestro ambulante",
                    "El gobernador de Judea"
                ),
                correctIndex = 0,
                explanation = "Juan señala directamente la misión redentora de Jesús: el Cordero de Dios."
            ),
            reflectionPrompt = "Jesús les pregunta a los primeros discípulos: '¿Qué buscan?' Si hoy te lo preguntara a ti, ¿qué le responderías?",
            connection = CrossConnection(
                title = "Mismo comienzo que 1 Juan",
                targetBookId = "1JN", targetChapter = 1, targetRef = "1 Juan 1:1",
                note = "Nota el eco exacto: 'En el principio ya existía la Palabra' conecta directo con 'la Palabra de vida que existía desde el principio'."
            )
        ),
        ChapterStudyGuide(
            bookId = "JHN", chapter = 3,
            title = "Nacer de Nuevo y el Amor de Dios",
            contextSummary = "En una conversación nocturna con Nicodemo, Jesús explica el nuevo nacimiento espiritual y pronuncia la síntesis más querida del evangelio: Juan 3:16.",
            whereWereWe = "En Juan 2 vimos la primera señal de Jesús en Caná y su celo por la casa de su Padre.",
            quiz = QuizQuestion(
                key = "JHN:3",
                question = "Según Juan 3:17, ¿para qué envió Dios a su Hijo al mundo?",
                options = listOf(
                    "Para condenar al mundo",
                    "Para salvar al mundo por medio de Él",
                    "Para crear reglas imposibles"
                ),
                correctIndex = 1,
                explanation = "Dios no envió a su Hijo para condenar al mundo, sino para que el mundo sea salvo por medio de Él."
            ),
            reflectionPrompt = "¿Qué significa para ti hoy recordar que Dios no se acerca a condenarte, sino a darte vida nueva?"
        ),
        ChapterStudyGuide(
            bookId = "JHN", chapter = 4,
            title = "Agua Viva junto al Pozo",
            contextSummary = "Jesús rompe barreras culturales y religiosas para conversar con una mujer samaritana y ofrecerle un agua viva que sacia la sed profunda del alma.",
            whereWereWe = "En Juan 3 Jesús habló con un maestro religioso (Nicodemo); ahora habla con una mujer rechazada.",
            quiz = QuizQuestion(
                key = "JHN:4",
                question = "¿Cómo dice Jesús que adoran los verdaderos adoradores al Padre?",
                options = listOf(
                    "Solo en una montaña específica",
                    "En espíritu y en verdad",
                    "Únicamente en días festivos"
                ),
                correctIndex = 1,
                explanation = "La verdadera adoración no depende de un lugar geográfico, sino de un corazón rendido en espíritu y verdad."
            ),
            reflectionPrompt = "¿En qué 'pozos' vacíos buscas descanso que solo el agua viva de Jesús puede darte?"
        ),
        ChapterStudyGuide(
            bookId = "JHN", chapter = 6,
            title = "Yo Soy el Pan de Vida",
            contextSummary = "Tras alimentar a cinco mil personas y caminar sobre el mar, Jesús revela el primero de sus grandes 'Yo Soy': Él mismo es el pan que alimenta el alma.",
            whereWereWe = "En Juan 5 Jesús sanó junto al estanque de Betesda y mostró su unidad con el Padre.",
            quiz = QuizQuestion(
                key = "JHN:6",
                question = "¿Qué responde Pedro cuando Jesús pregunta a los doce si ellos también quieren marcharse?",
                options = listOf(
                    "'Señor, ¿a quién iremos? Tú tienes palabras de vida eterna'",
                    "'Necesitamos pensarlo un mes'",
                    "'Solo queremos ver más milagros'"
                ),
                correctIndex = 0,
                explanation = "Pedro reconoce que solo en Jesús hay palabras de vida eterna."
            ),
            reflectionPrompt = "¿Cómo puedes 'alimentarte' hoy de las palabras de Jesús antes de llenar tu mente de preocupaciones?"
        ),
        ChapterStudyGuide(
            bookId = "JHN", chapter = 8,
            title = "Yo Soy la Luz del Mundo",
            contextSummary = "Jesús muestra misericordia transformadora, se revela como la Luz del mundo y promete que conocer la verdad nos hará verdaderamente libres.",
            whereWereWe = "En Juan 7 Jesús enseñó en la Fiesta de los Tabernáculos sobre ríos de agua viva.",
            quiz = QuizQuestion(
                key = "JHN:8",
                question = "¿Qué promete Jesús a quien le sigue como la Luz del mundo (Juan 8:12)?",
                options = listOf(
                    "Nunca tendrá problemas cotidianos",
                    "Nunca caminará en oscuridad, sino que tendrá la luz que da vida",
                    "Será famoso ante todos"
                ),
                correctIndex = 1,
                explanation = "Seguir a Jesús nos da dirección y luz de vida en medio de la oscuridad."
            ),
            reflectionPrompt = "¿Qué verdad de Jesús te trae libertad interior hoy?",
            connection = CrossConnection(
                title = "Eco con 1 Juan 1:5",
                targetBookId = "1JN", targetChapter = 1, targetRef = "1 Juan 1:5",
                note = "Recuerda lo que leíste al inicio del plan: 'Dios es luz, y en él no hay oscuridad alguna'."
            )
        ),
        ChapterStudyGuide(
            bookId = "JHN", chapter = 10,
            title = "Yo Soy el Buen Pastor",
            contextSummary = "Jesús se describe como la Puerta y el Buen Pastor que conoce a sus ovejas por nombre y da su vida voluntariamente por ellas.",
            whereWereWe = "En Juan 9 Jesús devolvió la vista a un hombre ciego de nacimiento.",
            quiz = QuizQuestion(
                key = "JHN:10",
                question = "¿Para qué vino Jesús según Juan 10:10?",
                options = listOf(
                    "Para que tengamos vida, y vida en abundancia",
                    "Para imponernos cargas pesadas",
                    "Para alejarse de los débiles"
                ),
                correctIndex = 0,
                explanation = "A diferencia del ladrón que destruye, el Buen Pastor vino para dar vida plena."
            ),
            reflectionPrompt = "En medio de tanto ruido diario, ¿qué te ayuda a reconocer hoy la voz tranquila del Buen Pastor?"
        ),
        ChapterStudyGuide(
            bookId = "JHN", chapter = 11,
            title = "Yo Soy la Resurrección y la Vida",
            contextSummary = "Ante la muerte de su amigo Lázaro, Jesús llora con Marta y María y demuestra su poder absoluto sobre la muerte.",
            whereWereWe = "En Juan 10 Jesús prometió que nadie puede arrebatar a sus ovejas de su mano.",
            quiz = QuizQuestion(
                key = "JHN:11",
                question = "¿Qué nos enseña el versículo más corto de la Biblia ('Jesús lloró', Juan 11:35)?",
                options = listOf(
                    "Que Jesús no sabía qué iba a hacer",
                    "Que Jesús comparte genuinamente nuestro dolor con profunda empatía",
                    "Que no debemos mostrar emociones"
                ),
                correctIndex = 1,
                explanation = "Aun sabiendo que resucitaría a Lázaro, Jesús sintió y compartió el dolor de sus amigos."
            ),
            reflectionPrompt = "¿Qué situación que parece 'muerta' o sin salida quieres poner hoy en manos de quien es la Resurrección y la Vida?"
        ),
        ChapterStudyGuide(
            bookId = "JHN", chapter = 14,
            title = "Yo Soy el Camino, la Verdad y la Vida",
            contextSummary = "En la noche antes de la cruz, Jesús consuela a sus discípulos inquietos, promete preparar un lugar y enviar al Espíritu Santo (el Consolador).",
            whereWereWe = "En Juan 13 Jesús lavó los pies de sus discípulos dándoles ejemplo de servicio humilde.",
            quiz = QuizQuestion(
                key = "JHN:14",
                question = "¿Qué tipo de paz deja Jesús a sus seguidores (Juan 14:27)?",
                options = listOf(
                    "Una paz frágil como la del mundo",
                    "Su propia paz, para que el corazón no se angustie ni tenga miedo",
                    "Ausencia total de desafíos"
                ),
                correctIndex = 1,
                explanation = "La paz de Jesús sostiene el corazón incluso cuando alrededor hay tormenta."
            ),
            reflectionPrompt = "¿Qué preocupación concreta puedes soltar ahora mismo para recibir la paz que Jesús promete?"
        ),
        ChapterStudyGuide(
            bookId = "JHN", chapter = 15,
            title = "Yo Soy la Vid Verdadera",
            contextSummary = "Una imagen clave para nuestra app: el fruto no nace del esfuerzo ansioso, sino de permanecer conectados a Jesús cada día.",
            whereWereWe = "En Juan 14 Jesús prometió su paz y la presencia constante del Espíritu Santo.",
            quiz = QuizQuestion(
                key = "JHN:15",
                question = "Según la metáfora de la vid y las ramas (Juan 15:5), ¿cuál es el secreto para dar mucho fruto?",
                options = listOf(
                    "Esforzarse solos y sin descanso",
                    "Permanecer unidos a Jesús",
                    "Compararse constantemente con otras ramas"
                ),
                correctIndex = 1,
                explanation = "Separados de Él nada podemos hacer; permanecer en Jesús produce fruto natural y duradero."
            ),
            reflectionPrompt = "¿Qué pequeño hábito diario te ayuda a permanecer conectado a Jesús sin sentirte presionado?"
        ),
        ChapterStudyGuide(
            bookId = "MRK", chapter = 1,
            title = "El Reino ha Llegado — Jesús en Acción",
            contextSummary = "¡Bienvenido a la Etapa 3 (Sinópticos)! Marcos va directo al grano: bautismo, tentación, llamado a pescadores, milagros y la costumbre de Jesús de levantarse temprano a orar.",
            whereWereWe = "Terminaste el Evangelio de Juan conociendo quién es Jesús. Ahora Marcos te muestra su ritmo diario de servicio y poder.",
            quiz = QuizQuestion(
                key = "MRK:1",
                question = "Después de un día agotador sanando a multitudes, ¿qué hizo Jesús muy temprano antes de amanecer (Marcos 1:35)?",
                options = listOf(
                    "Se fue a un lugar solitario para orar",
                    "Se quedó discutiendo con los escribas",
                    "Organizó una gran fiesta"
                ),
                correctIndex = 0,
                explanation = "¡El espíritu de QueVaPrimero! Incluso Jesús apartaba los primeros momentos del día a solas con el Padre."
            ),
            reflectionPrompt = "Al ver a Jesús buscar un lugar tranquilo para orar antes de la agenda del día, ¿cómo puedes cuidar tus primeros minutos hoy?"
        ),
        ChapterStudyGuide(
            bookId = "MRK", chapter = 4,
            title = "Parábolas y Paz en la Tormenta",
            contextSummary = "Jesús enseña con historias cotidianas como el sembrador y la semilla de mostaza, y luego calma una tormenta feroz con una sola frase.",
            whereWereWe = "En Marcos 3 Jesús eligió a los doce apóstoles y llamó familia a quienes hacen la voluntad de Dios.",
            quiz = QuizQuestion(
                key = "MRK:4",
                question = "En la parábola del sembrador, ¿qué representa la buena tierra?",
                options = listOf(
                    "Quienes oyen la palabra, la aceptan y producen fruto",
                    "Quienes oyen pero la ansiedad ahoga la semilla",
                    "Quienes nunca escuchan"
                ),
                correctIndex = 0,
                explanation = "La semilla es la Palabra; el corazón atento y receptivo produce fruto abundante."
            ),
            reflectionPrompt = "¿Qué 'espinos' o distracciones intentan ahogar hoy la semilla de la Palabra en tu mente?",
            connection = CrossConnection(
                title = "Paralelo Sinóptico",
                targetBookId = "MAT", targetChapter = 13, targetRef = "Mateo 13",
                note = "Mateo 13 y Lucas 8 también narran esta parábola del sembrador con detalles complementarios."
            )
        ),
        ChapterStudyGuide(
            bookId = "MAT", chapter = 5,
            title = "Las Bienaventuranzas y el Sermón del Monte",
            contextSummary = "Jesús abre su enseñanza más célebre volteando los valores del mundo: felices los humildes, los misericordiosos y los que buscan la paz.",
            whereWereWe = "En Mateo 4 Jesús venció la tentación y llamó a sus primeros discípulos.",
            quiz = QuizQuestion(
                key = "MAT:5",
                question = "¿Con qué dos imágenes describe Jesús el impacto de sus discípulos en el mundo (Mateo 5:13-16)?",
                options = listOf(
                    "Espada y escudo",
                    "Sal de la tierra y luz del mundo",
                    "Oro y plata"
                ),
                correctIndex = 1,
                explanation = "Estamos llamados a dar sabor, preservar el bien y reflejar la luz de Dios con nuestras buenas acciones."
            ),
            reflectionPrompt = "¿Cuál de las Bienaventuranzas resonó más fuerte en tu corazón hoy?"
        ),
        ChapterStudyGuide(
            bookId = "MAT", chapter = 6,
            title = "El Padre Nuestro y Qué Va Primero",
            contextSummary = "El versículo lema de nuestra app vive aquí: Jesús enseña a orar con sencillez, a soltar la ansiedad y a buscar primero el Reino de Dios.",
            whereWereWe = "En Mateo 5 escuchamos las Bienaventuranzas y el llamado a ser sal y luz.",
            quiz = QuizQuestion(
                key = "MAT:6",
                question = "¿Cuál es el antídoto que Jesús da contra la preocupación excesiva en Mateo 6:33?",
                options = listOf(
                    "Trabajar sin dormir",
                    "Buscar primero el reino de Dios y su justicia",
                    "Ignorar toda responsabilidad"
                ),
                correctIndex = 1,
                explanation = "'Busquen su reino en primer lugar, y su senda de justicia, y todo se les dará' — ¡Dios antes que todo!"
            ),
            reflectionPrompt = "¿Qué ansiedad de mañana puedes entregar hoy para vivir solo este día con Dios en primer lugar?"
        ),
        ChapterStudyGuide(
            bookId = "LUK", chapter = 15,
            title = "La Alegría de Dios por lo Encontrado",
            contextSummary = "Tres parábolas inolvidables (la oveja perdida, la moneda perdida y el hijo pródigo) que revelan el corazón de un Padre que corre a abrazar al que regresa.",
            whereWereWe = "En Lucas 14 Jesús enseñó sobre la humildad y el banquete del Reino.",
            quiz = QuizQuestion(
                key = "LUK:15",
                question = "¿Cómo reacciona el padre cuando ve volver a su hijo desde lejos?",
                options = listOf(
                    "Se cruza de brazos esperando explicaciones",
                    "Siente profunda compasión, corre hacia él, lo abraza y hace fiesta",
                    "Lo deja esperando afuera varios días"
                ),
                correctIndex = 1,
                explanation = "Dios siempre recibe con brazos abiertos y alegría a quien decide regresar a casa."
            ),
            reflectionPrompt = "¿En qué te pareces hoy más al hijo menor que necesita volver o al hermano mayor que necesita recordar la gracia?"
        ),
        ChapterStudyGuide(
            bookId = "ACT", chapter = 1,
            title = "La Promesa del Espíritu",
            contextSummary = "¡Bienvenido a la Etapa 4! Lucas retoma la historia justo donde terminó su evangelio: Jesús resucitado promete el poder del Espíritu Santo para ser sus testigos.",
            whereWereWe = "Completaste los 4 Evangelios. Ahora verás cómo la vida de Jesús enciende a la Iglesia primitiva.",
            quiz = QuizQuestion(
                key = "ACT:1",
                question = "¿Qué reciben los discípulos cuando viene sobre ellos el Espíritu Santo (Hechos 1:8)?",
                options = listOf(
                    "Poder para ser testigos de Jesús en Jerusalén y hasta lo último de la tierra",
                    "Riquezas materiales inmediatas",
                    "Permiso para aislarse del mundo"
                ),
                correctIndex = 0,
                explanation = "La misión de la Iglesia no depende de fuerza humana, sino del poder del Espíritu Santo."
            ),
            reflectionPrompt = "¿En cuál 'Jerusalén' (tu casa, trabajo o círculo cercano) puedes reflejar hoy el amor de Jesús?",
            connection = CrossConnection(
                title = "Continuación directa de Lucas",
                targetBookId = "LUK", targetChapter = 24, targetRef = "Lucas 24:49-53",
                note = "Hechos 1 enlaza escena por escena con el final del Evangelio de Lucas."
            )
        ),
        ChapterStudyGuide(
            bookId = "ACT", chapter = 2,
            title = "Pentecostés y la Primera Comunidad",
            contextSummary = "El Espíritu Santo desciende en Pentecostés, miles responden al mensaje de Pedro y nace una comunidad unida en la Palabra, el pan, la oración y la generosidad.",
            whereWereWe = "En Hechos 1 los discípulos esperaban orando juntos la promesa del Padre.",
            quiz = QuizQuestion(
                key = "ACT:2",
                question = "¿A qué se dedicaban constantemente los primeros creyentes en Hechos 2:42?",
                options = listOf(
                    "A competir por puestos de poder",
                    "A la enseñanza de los apóstoles, la comunión, el pan y la oración",
                    "A esconderse sin compartir nada"
                ),
                correctIndex = 1,
                explanation = "Esos cuatro pilares sostuvieron una comunidad vibrante y generosa."
            ),
            reflectionPrompt = "¿Cuál de esos cuatro pilares (Palabra, comunidad, mesa compartida, oración) te gustaría fortalecer esta semana?"
        ),
        ChapterStudyGuide(
            bookId = "ACT", chapter = 9,
            title = "Encuentro en el Camino a Damasco",
            contextSummary = "Saulo, perseguidor de la iglesia, es transformado radicalmente por la luz de Jesús resucitado y acogido por un discípulo valiente llamado Ananías.",
            whereWereWe = "En Hechos 8 el evangelio llegó a Samaria y al funcionario etíope.",
            quiz = QuizQuestion(
                key = "ACT:9",
                question = "¿Cómo llama Ananías a Saulo cuando entra a orar por él, a pesar de su pasado?",
                options = listOf(
                    "'Hermano Saulo'",
                    "'Enemigo'",
                    "'Extraño'"
                ),
                correctIndex = 0,
                explanation = "La gracia de Jesús transforma enemigos en hermanos; Ananías obedeció aun con temor."
            ),
            reflectionPrompt = "¿Hay alguien por quien te cuesta creer que Dios puede transformar su vida? Tómate un momento para orar por esa persona.",
            connection = CrossConnection(
                title = "La Luz que transforma",
                targetBookId = "JHN", targetChapter = 8, targetRef = "Juan 8:12",
                note = "La misma luz que Juan anunció en la Etapa 1 y 2 alcanza ahora al perseguidor Saulo."
            )
        ),
        ChapterStudyGuide(
            bookId = "ACT", chapter = 28,
            title = "El Evangelio sin Cadenas",
            contextSummary = "¡Último capítulo del plan! Tras el naufragio en Malta, Pablo llega a Roma y, aunque bajo custodia, predica el Reino de Dios y a Jesús con total libertad.",
            whereWereWe = "En Hechos 27 Pablo animó a todos en medio de la tormenta confiando en la promesa de Dios.",
            quiz = QuizQuestion(
                key = "ACT:28",
                question = "¿Cómo termina el libro de los Hechos (Hechos 28:31)?",
                options = listOf(
                    "Con el evangelio detenido por completo",
                    "Anunciando el Reino de Dios y enseñando acerca del Señor Jesús con valentía y sin impedimento",
                    "Con Pablo rindiéndose"
                ),
                correctIndex = 1,
                explanation = "El final abierto de Hechos nos invita a continuar hoy la historia del evangelio en el mundo."
            ),
            reflectionPrompt = "¡Llegaste al final de los 8 libros! ¿Qué es lo más valioso que descubriste sobre Jesús en todo este recorrido?"
        )
    ).associateBy { "${it.bookId}:${it.chapter}" }

    fun getStudyGuide(bookId: String, chapter: Int): ChapterStudyGuide {
        val exact = curatedGuides["$bookId:$chapter"]
        if (exact != null) return exact

        val book = getBook(bookId)
        val stage = stages.firstOrNull { it.number == book.stageNumber }
        val prevContext = if (stage == null) {
            "Lectura libre en ${book.name} (${book.tagline}). Tómate tu tiempo para subrayar y anotar lo que hable a tu corazón."
        } else if (chapter > 1) {
            "Seguimos avanzando en ${book.name}. En el capítulo ${chapter - 1} profundizamos en ${book.tagline.lowercase()}; ahora damos el siguiente paso."
        } else {
            "Comenzamos ${book.name} dentro de la Etapa ${stage.number} (${stage.title}): ${book.whyNow}"
        }

        val (quizQ, options, correct, explanation, reflection, conn) = when (bookId) {
            "JHN" -> {
                val c = if (chapter in listOf(2, 4, 5, 7, 9, 12, 13, 16, 17, 18, 19, 20, 21)) {
                    CrossConnection(
                        title = "Identidad de Jesús en Juan",
                        targetBookId = "1JN", targetChapter = 4, targetRef = "1 Juan 4:9",
                        note = "Recuerda cómo 1 Juan resume todo este evangelio: Dios envió a su Hijo único para que vivamos por Él."
                    )
                } else null
                StudyFallback(
                    question = "¿Cuál es el enfoque central que mantiene el apóstol Juan en este capítulo de su Evangelio?",
                    options = listOf(
                        "Mostrar quién es Jesús para que creamos y tengamos vida en Él",
                        "Solo dar fechas políticas de Roma",
                        "Ocultar el amor del Padre"
                    ),
                    correctIndex = 0,
                    explanation = "Juan mismo declara en Juan 20:31 que cada señal y conversación fue escrita para que creas que Jesús es el Mesías y tengas vida.",
                    reflection = "¿Qué palabra, gesto o actitud de Jesús en Juan $chapter llamó más tu atención hoy?",
                    connection = c
                )
            }
            "MRK" -> StudyFallback(
                question = "En el estilo directo de Marcos, ¿cómo se manifiesta el liderazgo de Jesús en este pasaje?",
                options = listOf(
                    "Sirviendo con autoridad, compasión y acción concreta",
                    "Buscando aplausos y comodidad",
                    "Evitando a las personas necesitadas"
                ),
                correctIndex = 0,
                explanation = "Marcos retrata a Jesús como el Siervo con autoridad que vino a servir y dar su vida en rescate.",
                reflection = "¿Dónde ves hoy a Jesús actuando con compasión en Marcos $chapter y cómo te inspira en tu día?",
                connection = if (chapter >= 8) CrossConnection(
                    title = "Compara en los Sinópticos",
                    targetBookId = "MAT", targetChapter = (chapter + 8).coerceAtMost(28),
                    targetRef = "Mateo ${(chapter + 8).coerceAtMost(28)}",
                    note = "Cuando llegues a Mateo y Lucas verás muchas de estas escenas desde otra perspectiva."
                ) else null
            )
            "MAT" -> StudyFallback(
                question = "¿Qué aspecto del mensaje de Mateo destaca en este capítulo?",
                options = listOf(
                    "Cómo es el Reino de los Cielos y cómo Jesús cumple las promesas de Dios",
                    "Que el Reino es solo para los perfectos",
                    "Que las enseñanzas de Jesús ya no aplican hoy"
                ),
                correctIndex = 0,
                explanation = "Mateo muestra a Jesús como el Mesías prometido que inaugura un Reino de justicia, misericordia y verdad.",
                reflection = "¿Qué enseñanza de Jesús en Mateo $chapter te invita hoy a cambiar una actitud o decisión?",
                connection = if (chapter in 13..20) CrossConnection(
                    title = "Mirada paralela en Lucas",
                    targetBookId = "LUK", targetChapter = (chapter - 3).coerceIn(1, 24),
                    targetRef = "Lucas ${(chapter - 3).coerceIn(1, 24)}",
                    note = "Lucas complementa los relatos de Mateo destacando la oración y la cercanía de Jesús."
                ) else null
            )
            "LUK" -> StudyFallback(
                question = "¿Qué rasgo característico del Evangelio de Lucas puedes notar al leer este capítulo?",
                options = listOf(
                    "La cercanía humana de Jesús, su compasión y su dependencia en la oración",
                    "Un desinterés por los pobres o marginados",
                    "Un relato sin orden ni propósito"
                ),
                correctIndex = 0,
                explanation = "Lucas investigó todo cuidadosamente para mostrar la misericordia de Jesús hacia toda persona.",
                reflection = "¿A qué persona en Lucas $chapter te sientes más parecido hoy y qué te dice Jesús en esa escena?",
                connection = if (chapter >= 22) CrossConnection(
                    title = "Puente hacia Hechos",
                    targetBookId = "ACT", targetChapter = 1, targetRef = "Hechos 1:1",
                    note = "El cierre de Lucas prepara directamente la historia del Espíritu Santo en Hechos."
                ) else null
            )
            "ACT" -> StudyFallback(
                question = "¿Quién es el protagonista silencioso que impulsa a los creyentes a través de Hechos $chapter?",
                options = listOf(
                    "El Espíritu Santo guiando la misión de Jesús",
                    "La suerte o las circunstancias",
                    "El poder político del imperio"
                ),
                correctIndex = 0,
                explanation = "Hechos muestra cómo Jesús sigue obrando por medio de su Espíritu en personas comunes y valientes.",
                reflection = "¿Qué paso de fe o valentía sencilla te inspira la iglesia primitiva en Hechos $chapter?",
                connection = if (chapter % 5 == 0) CrossConnection(
                    title = "La misión que comenzó en Jesús",
                    targetBookId = "JHN", targetChapter = 15, targetRef = "Juan 15:5",
                    note = "El fruto que ves en Hechos nace de permanecer conectados a Jesús, la Vid verdadera."
                ) else null
            )
            else -> StudyFallback(
                question = "Al leer ${book.name} $chapter, ¿qué actitud nos ayuda más a aprovechar la Escritura?",
                options = listOf(
                    "Leer con atención buscando conocer el carácter fiel de Dios y aplicarlo hoy",
                    "Leer deprisa sin reflexionar",
                    "Olvidar cómo conecta con el resto de la Biblia"
                ),
                correctIndex = 0,
                explanation = "Toda la Escritura nos señala el carácter fiel, justo y amoroso de Dios.",
                reflection = "¿Qué versículo o idea de ${book.name} $chapter habla más a tu corazón hoy?",
                connection = null
            )
        }

        return ChapterStudyGuide(
            bookId = bookId,
            chapter = chapter,
            title = "${book.name} $chapter · ${book.tagline}",
            contextSummary = if (stage != null)
                "Lectura de ${book.name} $chapter. Enfócate en observar quién es Jesús y cómo responde a las personas en este pasaje."
            else
                "Lectura libre de ${book.name} $chapter (${book.tagline}). Puedes subrayar, añadir notas y escuchar en audio offline.",
            whereWereWe = prevContext,
            quiz = QuizQuestion(
                key = "$bookId:$chapter",
                question = quizQ,
                options = options,
                correctIndex = correct,
                explanation = explanation
            ),
            reflectionPrompt = reflection,
            connection = conn
        )
    }

    private data class StudyFallback(
        val question: String,
        val options: List<String>,
        val correctIndex: Int,
        val explanation: String,
        val reflection: String,
        val connection: CrossConnection?
    )

    val glossary: List<GlossaryTerm> = listOf(
        GlossaryTerm("verbo", "Verbo / Palabra", listOf("palabra", "verbo"), "Título para Jesús como la expresión eterna de Dios.", "En griego 'Logos'. Juan lo usa para mostrar que Jesús no es una idea, sino Dios mismo revelándose en persona.", "Juan 1:1, 1 Juan 1:1"),
        GlossaryTerm("mesias", "Mesías / Cristo", listOf("mesías", "cristo", "ungido"), "Significa 'el Ungido', el Salvador prometido por Dios.", "'Mesías' viene del hebreo y 'Cristo' del griego. No es el apellido de Jesús, sino su título real y salvador.", "Juan 1:41, Mateo 16:16"),
        GlossaryTerm("gracia", "Gracia", listOf("gracia"), "El favor y amor inmerecido que Dios regala libremente.", "No se compra ni se gana por perfección; se recibe con gratitud y transforma nuestra manera de vivir.", "Juan 1:14-17, Hechos 15:11"),
        GlossaryTerm("luz", "Luz", listOf("luz", "oscuridad"), "Símbolo de la verdad, pureza y guía de Dios.", "En los escritos de Juan, caminar en la luz significa vivir con transparencia delante de Dios y siguiendo a Jesús.", "1 Juan 1:5, Juan 8:12"),
        GlossaryTerm("vida_eterna", "Vida Eterna", listOf("vida eterna"), "No solo vivir para siempre, sino conocer hoy a Dios en relación viva.", "Jesús la define en Juan 17:3 como conocer al único Dios verdadero y a Jesucristo.", "1 Juan 5:13, Juan 3:16"),
        GlossaryTerm("reino", "Reino de Dios", listOf("reino de dios", "reino de los cielos"), "El gobierno amoroso y justo de Dios donde Jesús es Rey.", "No es un territorio político, sino una realidad espiritual que empieza en el corazón y renovará toda la creación.", "Mateo 6:33, Marcos 1:15"),
        GlossaryTerm("parabola", "Parábola", listOf("parábola", "parábolas"), "Historia sencilla de la vida cotidiana que enseña una verdad profunda.", "Jesús usaba semillas, ovejas, monedas y cenas para que cualquiera pudiera recordar el corazón del Reino.", "Marcos 4:2, Lucas 15:3"),
        GlossaryTerm("fariseos", "Fariseos", listOf("fariseo", "fariseos"), "Grupo religioso muy celoso de la ley y las tradiciones judías.", "Muchos buscaban ser fieles, pero a menudo caían en orgullo o legalismo olvidando la misericordia.", "Mateo 23, Lucas 18:10"),
        GlossaryTerm("saduceos", "Saduceos", listOf("saduceo", "saduceos"), "Líderes religiosos ligados al templo que no creían en la resurrección.", "Tenían gran influencia política y económica en Jerusalén y solían chocar con Jesús y los apóstoles.", "Mateo 22:23, Hechos 4:1"),
        GlossaryTerm("escribas", "Maestros de la ley / Escribas", listOf("escriba", "escribas", "maestros de la ley"), "Expertos dedicados a copiar, estudiar y enseñar las Escrituras.", "La gente se asombraba porque Jesús enseñaba con autoridad viva, diferente a sus debates técnicos.", "Marcos 1:22"),
        GlossaryTerm("sinagoga", "Sinagoga", listOf("sinagoga", "sinagogas"), "Casa local de reunión judía para orar y leer las Escrituras.", "Cada pueblo tenía una sinagoga; tanto Jesús como Pablo solían enseñar allí los sábados.", "Lucas 4:16, Hechos 13:14"),
        GlossaryTerm("espiritu_santo", "Espíritu Santo", listOf("espíritu santo", "consolador", "espíritu"), "Dios mismo viviendo en el creyente para guiar, consolar y dar poder.", "Prometido por Jesús en Juan 14–16 y derramado sobre la Iglesia en Hechos 2.", "Juan 14:26, Hechos 1:8"),
        GlossaryTerm("pentecostes", "Pentecostés", listOf("pentecostés"), "Fiesta celebrada 50 días después de la Pascua; nacimiento de la Iglesia.", "En Hechos 2 el Espíritu Santo descendió sobre los discípulos y miles creyeron ese mismo día.", "Hechos 2:1"),
        GlossaryTerm("apostol", "Apóstol", listOf("apóstol", "apóstoles"), "Significa 'enviado' con una misión especial.", "Jesús eligió a doce apóstoles como testigos directos de su vida y resurrección, y luego llamó también a Pablo.", "Lucas 6:13, Hechos 1:2"),
        GlossaryTerm("discipulo", "Discípulo", listOf("discípulo", "discípulos"), "Aprendiz que camina cerca de Jesús para aprender su modo de vivir.", "No significa ser experto, sino estar dispuesto a seguir aprendiendo cada día junto al Maestro.", "Juan 8:31, Mateo 28:19"),
        GlossaryTerm("evangelio", "Evangelio / Buena Noticia", listOf("evangelio", "buena noticia", "buenas noticias"), "Significa literalmente 'buena noticia'.", "Es el anuncio alegre de que Dios ama al mundo y en Jesús ofrece perdón, paz y vida nueva.", "Marcos 1:1, Hechos 20:24"),
        GlossaryTerm("arrepentimiento", "Arrepentimiento", listOf("arrepentimiento", "arrepiéntanse", "arrepentirse"), "Cambiar de dirección y de manera de pensar para volverse a Dios.", "No es vivir con culpa paralizante, sino dar la vuelta hacia el abrazo del Padre.", "Marcos 1:15, Hechos 3:19"),
        GlossaryTerm("pacto", "Pacto", listOf("pacto", "alianza"), "Compromiso solemne y fiel de amor establecido por Dios.", "En la Última Cena Jesús inaugura el Nuevo Pacto sellado con su propia sangre por amor a nosotros.", "Lucas 22:20"),
        GlossaryTerm("resurreccion", "Resurrección", listOf("resurrección", "resucitó", "resucitar"), "Victoria real y física de Jesús sobre la muerte al tercer día.", "Es el corazón de la esperanza cristiana: la muerte no tiene la última palabra.", "Juan 11:25, Hechos 2:32"),
        GlossaryTerm("hijo_del_hombre", "Hijo del Hombre", listOf("hijo del hombre"), "El título favorito que Jesús usaba para referirse a sí mismo.", "Une su cercanía humana con una profecía del libro de Daniel sobre el Rey eterno.", "Marcos 10:45, Lucas 19:10"),
        GlossaryTerm("gentiles", "Gentiles / No judíos", listOf("gentil", "gentiles", "extranjeros"), "Personas de otras naciones fuera del pueblo de Israel.", "En Hechos Dios muestra claramente que el evangelio y el Espíritu Santo son para toda nación y persona.", "Hechos 10:45, Hechos 11:18"),
        GlossaryTerm("sanedrin", "Sanedrín / Consejo", listOf("sanedrín", "consejo"), "El tribunal religioso supremo de Jerusalén en tiempos de Jesús.", "Estaba formado por 71 líderes, incluidos sumos sacerdotes, escribas y ancianos.", "Mateo 26:59, Hechos 5:27"),
        GlossaryTerm("fe", "Fe / Creer", listOf("fe", "creer", "crean"), "Confianza activa y personal en quién es Jesús.", "No es cerrar los ojos a la razón, sino poner el peso de nuestra vida en las manos fieles de Dios.", "Juan 20:31, 1 Juan 5:4"),
        GlossaryTerm("oracion", "Oración", listOf("orar", "oración", "oraba"), "Conversación honesta y cercana con Dios como Padre.", "En el Nuevo Testamento no requiere palabras complicadas; Jesús enseña a hablar con sencillez y confianza.", "Mateo 6:6-9, Lucas 11:1")
    )

    fun findTermsInText(text: String): List<GlossaryTerm> {
        val lower = text.lowercase()
        return glossary.filter { term ->
            term.aliases.any { alias -> lower.contains(alias) }
        }
    }

    const val PROMISE_HOPE_DISCLAIMER =
        "Las promesas de la Biblia no son fórmulas instantáneas, sino un ancla viva de esperanza en la fidelidad y el tiempo perfecto de Dios."

    val medals: List<MedalDefinition> = listOf(
        // Etapas del Plan
        MedalDefinition(
            id = "first_step", title = "Primer Paso", subtitle = "Completaste tu primera lectura del plan",
            category = MedalCategory.STAGES, emoji = "🌱", targetCount = 1,
            promiseRef = "Filipenses 1:6", promiseBookId = "PHP", promiseChapter = 1, promiseVerse = 6,
            promiseText = "Estoy completamente seguro de que Dios, quien comenzó esta buena obra en ustedes, la continuará y la terminará hasta el día en que vuelva Cristo Jesús.",
            hopeNote = "Quien empezó esta buena obra en tu corazón es fiel para acompañarte en cada etapa."
        ),
        MedalDefinition(
            id = "stage_1", title = "Cimientos", subtitle = "Completaste la Etapa 1: 1, 2 y 3 Juan",
            category = MedalCategory.STAGES, emoji = "🏛️", targetCount = 7,
            promiseRef = "1 Juan 4:19", promiseBookId = "1JN", promiseChapter = 4, promiseVerse = 19,
            promiseText = "Nosotros amamos porque él nos amó primero.",
            hopeNote = "Tu fe descansa sobre un cimiento seguro: el amor de Dios que te buscó primero."
        ),
        MedalDefinition(
            id = "stage_2", title = "Conociendo al 'Yo Soy'", subtitle = "Completaste la Etapa 2: Evangelio de Juan",
            category = MedalCategory.STAGES, emoji = "✨", targetCount = 21,
            promiseRef = "Juan 8:12", promiseBookId = "JHN", promiseChapter = 8, promiseVerse = 12,
            promiseText = "Jesús habló una vez más al pueblo, diciéndoles: “Yo soy la luz del mundo. Si me siguen, no caminarán en la oscuridad, sino que tendrán la luz que da vida”.",
            hopeNote = "En cualquier temporada incierta, Jesús promete ser tu luz paso a paso."
        ),
        MedalDefinition(
            id = "stage_3", title = "Caminando con Él", subtitle = "Completaste la Etapa 3: Marcos, Mateo y Lucas",
            category = MedalCategory.STAGES, emoji = "👣", targetCount = 68,
            promiseRef = "Mateo 11:28", promiseBookId = "MAT", promiseChapter = 11, promiseVerse = 28,
            promiseText = "Vengan a mí todos ustedes que luchan y están cargados. Yo les daré descanso.",
            hopeNote = "Caminar con Jesús no es una carga pesada, sino la esperanza de descanso verdadero para el alma."
        ),
        MedalDefinition(
            id = "stage_4", title = "Iglesia en Marcha", subtitle = "Completaste la Etapa 4: Hechos de los Apóstoles",
            category = MedalCategory.STAGES, emoji = "🔥", targetCount = 28,
            promiseRef = "Isaías 40:31", promiseBookId = "ISA", promiseChapter = 40, promiseVerse = 31,
            promiseText = "Pero los que confían en el Señor verán renovadas sus fuerzas. Volarán alto con alas como las águilas. Correrán sin cansarse; caminarán sin desfallecer.",
            hopeNote = "Cuando tus fuerzas parezcan cortas, su Espíritu sostiene y renueva tu esperanza."
        ),
        MedalDefinition(
            id = "plan_complete", title = "Jesús Primero", subtitle = "Completaste los 8 libros del plan Empezar por Jesús",
            category = MedalCategory.STAGES, emoji = "👑", targetCount = 124,
            promiseRef = "Apocalipsis 21:4", promiseBookId = "REV", promiseChapter = 21, promiseVerse = 4,
            promiseText = "El enjugará toda lágrima de sus ojos, y la muerte no volverá a ocurrir. Y nunca más habrá lamento, llanto, o dolor, pues las cosas pasadas ya no existen.",
            hopeNote = "La gran esperanza de toda la Escritura: un futuro eterno junto a Él donde toda lágrima será enjugada."
        ),

        // Hábito QueVaPrimero (ADHD friendly, sin culpa)
        MedalDefinition(
            id = "early_bird", title = "Dios antes que todo", subtitle = "Leíste 5 días distintos antes de las 9:00 AM",
            category = MedalCategory.HABITS, emoji = "🌅", targetCount = 5,
            promiseRef = "Mateo 6:33", promiseBookId = "MAT", promiseChapter = 6, promiseVerse = 33,
            promiseText = "Busquen su reino en primer lugar, y su senda de justicia, y todo se les dará.",
            hopeNote = "Poner a Dios primero ordena el corazón y nos recuerda que Él cuida de nuestro mañana."
        ),
        MedalDefinition(
            id = "comeback", title = "Volver al Camino", subtitle = "Regresaste a leer tras una pausa de 5+ días. ¡Nunca rendirse!",
            category = MedalCategory.HABITS, emoji = "💛", targetCount = 1,
            promiseRef = "Lamentaciones 3:22", promiseBookId = "LAM", promiseChapter = 3, promiseVerse = 22,
            promiseText = "Es por el amor fiel del Señor que nuestras vidas no están destruidas, pues con sus actos de misericordia nunca nos ha fallado.",
            hopeNote = "Cada mañana es una hoja nueva: Su misericordia siempre te espera con los brazos abiertos."
        ),
        MedalDefinition(
            id = "steady_7", title = "Siete Días con Él", subtitle = "Acumulaste 7 días de lectura (a tu ritmo, sin presión)",
            category = MedalCategory.HABITS, emoji = "📅", targetCount = 7,
            promiseRef = "Salmos 23:1", promiseBookId = "PSA", promiseChapter = 23, promiseVerse = 1,
            promiseText = "El Señor es mi pastor, y por ello tengo todo lo que necesito.",
            hopeNote = "El Buen Pastor camina contigo día tras día, incluso cuando el paso parece pequeño."
        ),
        MedalDefinition(
            id = "steady_30", title = "Ritmo de Vida", subtitle = "Acumulaste 30 días compartiendo tiempo con la Palabra",
            category = MedalCategory.HABITS, emoji = "🌿", targetCount = 30,
            promiseRef = "Jeremías 29:11", promiseBookId = "JER", promiseChapter = 29, promiseVerse = 11,
            promiseText = "Yo sé lo que pienso hacer por ustedes, declara el Señor. Planeo cosas buenas para ti y no malas. Voy a darte un futuro lleno de esperanza.",
            hopeNote = "Aun cuando no veas el mapa completo, Dios teje un futuro lleno de esperanza."
        ),

        // Profundidad y Estudio
        MedalDefinition(
            id = "scribe", title = "Escriba", subtitle = "Escribiste 10 notas personales en tus lecturas",
            category = MedalCategory.DEPTH, emoji = "✍️", targetCount = 10,
            promiseRef = "Salmos 119:105", promiseBookId = "PSA", promiseChapter = 119, promiseVerse = 105,
            promiseText = "Tu palabra es una lámpara que me muestra por dónde caminar. Y es una luz en mi camino.",
            hopeNote = "Guardar la Palabra en tus notas ilumina tus decisiones cuando el camino se vuelve difuso."
        ),
        MedalDefinition(
            id = "rainbow", title = "Ojo Atento", subtitle = "Usaste los 4 colores de subrayado con sentido",
            category = MedalCategory.DEPTH, emoji = "🎨", targetCount = 4,
            promiseRef = "Salmos 37:4", promiseBookId = "PSA", promiseChapter = 37, promiseVerse = 4,
            promiseText = "Encuentra tu felicidad en el Señor, y él te dará lo que más deseas.",
            hopeNote = "Mientras más conoces el corazón de Dios, más alinea Él tus anhelos con Su bien."
        ),
        MedalDefinition(
            id = "reflective", title = "Corazón Reflexivo", subtitle = "Respondiste 15 preguntas de reflexión personal",
            category = MedalCategory.DEPTH, emoji = "🪞", targetCount = 15,
            promiseRef = "Juan 14:27", promiseBookId = "JHN", promiseChapter = 14, promiseVerse = 27,
            promiseText = "“Yo les dejo paz; les estoy dando mi paz. La paz que yo les doy no se asemeja a ninguna cosa que ofrezca el mundo. Así que no estén preocupados, ni tengan miedo”.",
            hopeNote = "Detenerte a reflexionar abre espacio para la paz serena que solo Jesús regala."
        ),
        MedalDefinition(
            id = "explorer", title = "Explorador", subtitle = "Consultaste 10 términos del glosario bíblico",
            category = MedalCategory.DEPTH, emoji = "🧭", targetCount = 10,
            promiseRef = "Proverbios 3:5", promiseBookId = "PRO", promiseChapter = 3, promiseVerse = 5,
            promiseText = "Pon tu confianza totalmente en el Señor, y no te fíes de lo que crees saber.",
            hopeNote = "Buscar entender mejor las Escrituras nos enseña a descansar en la sabiduría de Dios."
        ),
        MedalDefinition(
            id = "quick_mind", title = "Mente Presente", subtitle = "Capturaste 5 pensamientos rápidos sin perder el hilo",
            category = MedalCategory.DEPTH, emoji = "⚡", targetCount = 5,
            promiseRef = "Filipenses 4:6", promiseBookId = "PHP", promiseChapter = 4, promiseVerse = 6,
            promiseText = "No se preocupen por nada, sino oren a Dios por todas las cosas, y explíquenle lo que necesitan, y agradézcanle por todo lo que ha hecho.",
            hopeNote = "Soltar tus pensamientos delante de Dios calma la mente inquieta y trae descanso."
        ),
        MedalDefinition(
            id = "quiz_master", title = "Oído Atento", subtitle = "Completaste 5 cuestionarios de comprensión",
            category = MedalCategory.DEPTH, emoji = "🎯", targetCount = 5,
            promiseRef = "Romanos 8:28", promiseBookId = "ROM", promiseChapter = 8, promiseVerse = 28,
            promiseText = "Sabemos que en todas las cosas Dios obra para el bien de los que le aman, aquellos a quienes él ha llamado para formar parte de su plan.",
            hopeNote = "Ningún detalle de tu historia se desperdicia en las manos amorosas de Dios."
        ),
        MedalDefinition(
            id = "ot_explorer", title = "Raíces Antiguas", subtitle = "Exploraste y marcaste al menos 1 lectura o versículo del Antiguo Testamento",
            category = MedalCategory.DEPTH, emoji = "📜", targetCount = 1,
            promiseRef = "Isaías 41:10", promiseBookId = "ISA", promiseChapter = 41, promiseVerse = 10,
            promiseText = "¡No tengan miedo, porque yo estoy con ustedes! No tengan miedo, porque yo, su Dios, los haré fuertes, y ciertamente los ayudaré. Los sostendré con mi victoriosa mano derecha.",
            hopeNote = "El mismo Dios fiel de las promesas antiguas te sostiene hoy con Su mano fuerte."
        ),
        MedalDefinition(
            id = "full_bible", title = "Toda la Escritura", subtitle = "Exploraste libros adicionales fuera de las 4 etapas del plan",
            category = MedalCategory.DEPTH, emoji = "🌍", targetCount = 3,
            promiseRef = "Josué 1:9", promiseBookId = "JOS", promiseChapter = 1, promiseVerse = 9,
            promiseText = "No te olvides lo que te dije: ¡Sé fuerte! ¡Sé valiente! ¡No tengas miedo! ¡No te desanimes! Porque el Señor tu Dios estará contigo dondequiera que vayas.",
            hopeNote = "Dondequiera que camines, la promesa de Su presencia constante camina contigo."
        ),
        MedalDefinition(
            id = "exegete", title = "Estudiante Fiel", subtitle = "Creaste tu primer estudio de Exégesis, Hermenéutica y Homilética",
            category = MedalCategory.DEPTH, emoji = "🔎", targetCount = 1,
            promiseRef = "Santiago 1:5", promiseBookId = "JAS", promiseChapter = 1, promiseVerse = 5,
            promiseText = "Si alguno de ustedes carece de sabiduría, pídasela a Dios, y él se la dará, pues Dios da a todos generosamente y sin reproche.",
            hopeNote = "Al escudriñar las Escrituras con humildad, Dios promete dar sabiduría generosamente."
        ),
        MedalDefinition(
            id = "preacher", title = "Sembrador de la Palabra", subtitle = "Preparaste 3 estudios o prédicas para compartir con otros",
            category = MedalCategory.DEPTH, emoji = "🎙️", targetCount = 3,
            promiseRef = "Mateo 28:20", promiseBookId = "MAT", promiseChapter = 28, promiseVerse = 20,
            promiseText = "Enséñenles a obedecer todo lo que les he ordenado. Y estén seguros de esto: Yo estaré siempre con ustedes, hasta el fin de los tiempos.",
            hopeNote = "Nunca compartes la Palabra solo: Jesús mismo promete acompañarte siempre."
        )
    )

    /**
     * Finds the next uncompleted reading target in the guided plan starting right after
     * (fromBookId, fromChapter, fromUnitIndex).
     * - First checks remaining micro-block units in the same chapter.
     * - Next scans forward through the remaining chapters/books in [books] for the first
     *   chapter not yet in [completedChapters] ("bookId:chapter").
     * - If all subsequent chapters are already completed, wraps around from the start of
     *   the plan to locate the first uncompleted chapter.
     * - Returns null if all 124 guided plan chapters are completed.
     */
    fun nextUncompletedTarget(
        fromBookId: String,
        fromChapter: Int,
        fromUnitIndex: Int,
        totalUnitsInChapter: Int,
        completedUnitIds: Set<String>,
        completedChapters: Set<String>
    ): GuidedPlanTarget? {
        if (!isInGuidedPlan(fromBookId)) return null

        for (u in (fromUnitIndex + 1) until totalUnitsInChapter) {
            if ("$fromBookId:$fromChapter:$u" !in completedUnitIds) {
                return GuidedPlanTarget(fromBookId, fromChapter, u)
            }
        }

        val orderedChapters = buildList {
            for (book in books) {
                for (ch in 1..book.chapters) {
                    add(book.id to ch)
                }
            }
        }

        val currentIdx = orderedChapters.indexOfFirst { it.first == fromBookId && it.second == fromChapter }
        if (currentIdx >= 0) {
            for (i in (currentIdx + 1) until orderedChapters.size) {
                val (bId, ch) = orderedChapters[i]
                if ("$bId:$ch" !in completedChapters) {
                    return GuidedPlanTarget(bId, ch, 0)
                }
            }
            for (i in 0 until currentIdx) {
                val (bId, ch) = orderedChapters[i]
                if ("$bId:$ch" !in completedChapters) {
                    return GuidedPlanTarget(bId, ch, 0)
                }
            }
        } else {
            val first = orderedChapters.firstOrNull { "${it.first}:${it.second}" !in completedChapters }
            if (first != null) return GuidedPlanTarget(first.first, first.second, 0)
        }
        return null
    }
}

data class GuidedPlanTarget(
    val bookId: String,
    val chapter: Int,
    val unitIndex: Int = 0
)

