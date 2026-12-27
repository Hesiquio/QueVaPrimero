package com.quevaprimero.app.data.study

data class SpanishLexiconEntry(
    val strongs: String,
    val original: String,
    val transliteration: String,
    val language: String,
    val spanishMeaning: String,
    val theologicalNote: String
)

/**
 * Curated 100% offline Spanish theological mini-lexicon for the most studied
 * Greek (NT) and Hebrew (OT) Strong's terms. Enriches downloaded STEPBible entries
 * with clear Spanish definitions and also works completely offline.
 */
object SpanishOriginalLexicon {

    private val entries: Map<String, SpanishLexiconEntry> = listOf(
        // Griego Koiné (Nuevo Testamento)
        SpanishLexiconEntry("G3056", "λόγος", "lógos", "Griego", "Palabra, razón, expresión viva, mensaje", "En Juan 1:1 designa a Jesús como la revelación eterna y personal de Dios."),
        SpanishLexiconEntry("G0026", "ἀγάπη", "agápē", "Griego", "Amor incondicional, entregado y fiel", "Amor que busca el bien del otro por decisión, reflejo del carácter mismo de Dios (1 Juan 4:8)."),
        SpanishLexiconEntry("G0025", "ἀγαπάω", "agapáō", "Griego", "Amar con entrega y fidelidad", "Verbo de amor comprometido (Juan 3:16: 'De tal manera amó Dios al mundo')."),
        SpanishLexiconEntry("G5485", "χάρις", "cháris", "Griego", "Gracia, favor inmerecido, don gratuito", "Bondad libre de Dios que salva y capacita al creyente sin depender de méritos."),
        SpanishLexiconEntry("G4102", "πίστις", "pístis", "Griego", "Fe, confianza firme, fidelidad", "Más que asentimiento intelectual: poner el peso de la vida en las manos de Jesús."),
        SpanishLexiconEntry("G4100", "πιστεύω", "pisteúō", "Griego", "Creer, confiar, entregarse a alguien", "En Juan siempre aparece como verbo activo: una confianza viva y continua."),
        SpanishLexiconEntry("G3341", "μετάνοια", "metánoia", "Griego", "Arrepentimiento, cambio profundo de mente y dirección", "Literalmente 'pensar de nuevo' para volverse hacia Dios."),
        SpanishLexiconEntry("G4151", "πνεῦμα", "pneûma", "Griego", "Espíritu, aliento, viento", "Usado para el Espíritu Santo que da vida, guía y fortalece a la Iglesia."),
        SpanishLexiconEntry("G5457", "φῶς", "phōs", "Griego", "Luz, claridad, verdad revelada", "Símbolo central en Juan y 1 Juan: pureza, vida y dirección en Cristo."),
        SpanishLexiconEntry("G2222", "ζωή", "zōḗ", "Griego", "Vida plena, vida espiritual y eterna", "No solo existencia biológica (bíos), sino la vida abundante en comunión con Dios."),
        SpanishLexiconEntry("G0166", "αἰώνιος", "aiṓnios", "Griego", "Eterno, perteneciente a la era venidera de Dios", "Describe la calidad y duración sin fin de la vida en Cristo."),
        SpanishLexiconEntry("G0225", "ἀλήθεια", "alḗtheia", "Griego", "Verdad, realidad sin velo, fidelidad", "No es solo una idea exacta, sino una persona: Jesús es la Verdad (Juan 14:6)."),
        SpanishLexiconEntry("G1515", "εἰρήνη", "eirḗnē", "Griego", "Paz, bienestar integral, reconciliación", "Eco del 'shalom' hebreo: armonía con Dios y sosiego interior (Juan 14:27)."),
        SpanishLexiconEntry("G5479", "χαρά", "chará", "Griego", "Gozo, alegría profunda", "Alegría que brota de la presencia de Dios más allá de las circunstancias."),
        SpanishLexiconEntry("G1680", "ἐλπίς", "elpís", "Griego", "Esperanza firme, expectativa confiada", "En la Biblia no es 'ojalá pase', sino espera segura en las promesas fieles de Dios."),
        SpanishLexiconEntry("G0932", "βασιλεία", "basileía", "Griego", "Reino, reinado, soberanía", "El gobierno amoroso y justo de Dios inaugurado por Jesús (Mateo 6:33)."),
        SpanishLexiconEntry("G1343", "δικαιοσύνη", "dikaiosýnē", "Griego", "Justicia, rectitud, estar a cuentas con Dios", "Rectitud que Dios concede por fe y que se refleja en relaciones justas."),
        SpanishLexiconEntry("G4991", "σωτηρία", "sōtēría", "Griego", "Salvación, rescate, liberación integral", "Liberación del pecado y restauración a la comunión con Dios."),
        SpanishLexiconEntry("G2098", "εὐαγγέλιον", "euangélion", "Griego", "Evangelio, buena noticia", "Anuncio alegre de victoria y rescate logrado por Jesucristo."),
        SpanishLexiconEntry("G1577", "ἐκκλησία", "ekklēsía", "Griego", "Iglesia, asamblea de los llamados", "Comunidad de personas reunidas en torno a Jesús, nunca un edificio."),
        SpanishLexiconEntry("G3101", "μαθητής", "mathētḗs", "Griego", "Discípulo, aprendiz", "Quien camina de cerca con Jesús para aprender a vivir como Él."),
        SpanishLexiconEntry("G0652", "ἀπόστολος", "apóstolos", "Griego", "Apóstol, enviado con una misión", "Mensajero comisionado por Jesús para dar testimonio del evangelio."),
        SpanishLexiconEntry("G3875", "παράκλητος", "paráklētos", "Griego", "Consolador, Defensor, Ayudador", "Usado por Jesús para el Espíritu Santo (Juan 14) y por Juan para Jesús (1 Juan 2:1)."),
        SpanishLexiconEntry("G2842", "κοινωνία", "koinōnía", "Griego", "Comunión, compañerismo profundo, compartir juntos", "Vínculo íntimo con Dios y entre hermanos (1 Juan 1:3, Hechos 2:42)."),
        SpanishLexiconEntry("G1411", "δύναμις", "dýnamis", "Griego", "Poder, capacidad, fuerza efectiva", "Poder del Espíritu Santo para ser testigos (Hechos 1:8)."),
        SpanishLexiconEntry("G3306", "μένω", "ménō", "Griego", "Permanecer, morar, quedarse firme", "Verbo favorito de Juan (Juan 15): vivir conectado a Jesús día tras día."),
        SpanishLexiconEntry("G4697", "σπλαγχνίζομαι", "splanchnízomai", "Griego", "Conmoverse profundamente con compasión", "Compasión que se siente en las entrañas y mueve a Jesús a actuar."),
        SpanishLexiconEntry("G0859", "ἄφεσις", "áphesis", "Griego", "Perdón, liberación, soltar una deuda", "Dejar ir la culpa y liberar al oprimido."),
        SpanishLexiconEntry("G2316", "θεός", "theós", "Griego", "Dios", "El único Dios verdadero, Creador y Padre."),
        SpanishLexiconEntry("G2962", "κύριος", "kýrios", "Griego", "Señor, dueño, soberano", "En la Septuaginta traduce YHWH; confesar a Jesús como Kyrios reconoce su divinidad."),
        SpanishLexiconEntry("G5547", "Χριστός", "Christós", "Griego", "Cristo, el Ungido, Mesías", "Equivalente griego del hebreo Mashiach: el Rey y Salvador prometido."),
        SpanishLexiconEntry("G2424", "Ἰησοῦς", "Iēsoûs", "Griego", "Jesús ('El Señor salva')", "Forma griega de Yeshúa/Josué: su nombre mismo resume su misión salvadora."),
        SpanishLexiconEntry("G0746", "ἀρχή", "archḗ", "Griego", "Principio, origen, fundamento", "Eco directo de Génesis 1:1 en Juan 1:1 y 1 Juan 1:1."),
        SpanishLexiconEntry("G4561", "σάρξ", "sárx", "Griego", "Carne, naturaleza humana", "En Juan 1:14 celebra la encarnación real de Jesús; en Pablo a veces señala la tendencia egoísta."),
        SpanishLexiconEntry("G4716", "σταυρός", "staurós", "Griego", "Cruz", "Instrumento romano de ejecución convertido en símbolo máximo del amor redentor."),
        SpanishLexiconEntry("G0386", "ἀνάστασις", "anástasis", "Griego", "Resurrección, levantarse de entre los muertos", "Victoria histórica de Jesús sobre la muerte y garantía de nuestra esperanza."),
        SpanishLexiconEntry("G1242", "διαθήκη", "diathḗkē", "Griego", "Pacto, alianza, testamento", "Compromiso soberano de gracia sellado por la sangre de Jesús."),
        SpanishLexiconEntry("G4335", "προσευχή", "proseuchḗ", "Griego", "Oración dirigida a Dios", "Diálogo confiado y cercano con el Padre."),
        SpanishLexiconEntry("G5281", "ὑπομονή", "hypomonḗ", "Griego", "Perseverancia firme, aguante con esperanza", "Permanecer bajo presión sin soltar la confianza en Dios."),

        // Hebreo (Antiguo Testamento)
        SpanishLexiconEntry("H3068", "יְהוָה", "YHWH (Yahvé / El Señor)", "Hebreo", "El Señor, el Dios eterno del pacto", "Nombre personal de Dios revelado a Moisés: 'Yo Soy el que Soy' (Éxodo 3:14)."),
        SpanishLexiconEntry("H0430", "אֱלֹהִים", "Elohím", "Hebreo", "Dios, el Creador poderoso", "Primer nombre de Dios en Génesis 1:1; expresa majestad y plenitud."),
        SpanishLexiconEntry("H2617", "חֶסֶד", "chésed", "Hebreo", "Amor fiel, misericordia leal del pacto", "Una de las palabras más ricas del AT: amor inquebrantable que nunca abandona (Salmos 23, Lamentaciones 3:22)."),
        SpanishLexiconEntry("H7965", "שָׁלוֹם", "shalóm", "Hebreo", "Paz plena, integridad, bienestar completo", "Mucho más que ausencia de conflicto: vida restaurada en armonía con Dios y el prójimo."),
        SpanishLexiconEntry("H7307", "רוּחַ", "rúach", "Hebreo", "Espíritu, aliento, viento", "El Espíritu creador de Dios en Génesis 1:2 que da vida y renueva fuerzas."),
        SpanishLexiconEntry("H1697", "דָּבָר", "davár", "Hebreo", "Palabra, asunto, promesa cumplida", "La palabra de Dios no es vacía: crea y cumple lo que anuncia."),
        SpanishLexiconEntry("H0571", "אֱמֶת", "emét", "Hebreo", "Verdad, fidelidad sólida, confiabilidad", "Firmeza en la que uno puede apoyarse sin temor a caer."),
        SpanishLexiconEntry("H0539", "אָמַן", "amán", "Hebreo", "Confiar, apoyarse firmemente (raíz de 'Amén')", "Creer en hebreo es descansar el peso en la fidelidad de Dios."),
        SpanishLexiconEntry("H1285", "בְּרִית", "berít", "Hebreo", "Pacto, alianza solemne", "Relación de compromiso fiel que Dios establece con su pueblo."),
        SpanishLexiconEntry("H3444", "יְשׁוּעָה", "yeshuá", "Hebreo", "Salvación, liberación, rescate", "Raíz del nombre Jesús (Yeshúa): Dios que acude a rescatar."),
        SpanishLexiconEntry("H6666", "צְדָקָה", "tsedaká", "Hebreo", "Justicia, rectitud fiel", "Vivir en relaciones rectas con Dios y con los necesitados."),
        SpanishLexiconEntry("H2451", "חָכְמָה", "chokmá", "Hebreo", "Sabiduría práctica para vivir bien", "En Proverbios, destreza de vida que comienza con reverencia hacia el Señor."),
        SpanishLexiconEntry("H3820", "לֵב", "lev", "Hebreo", "Corazón, mente, voluntad y emociones", "En la Biblia el corazón es el centro completo de pensamientos y decisiones."),
        SpanishLexiconEntry("H5315", "נֶפֶשׁ", "néfesh", "Hebreo", "Alma, ser completo, vida", "Toda la persona viva con sus anhelos y sed de Dios (Salmo 42)."),
        SpanishLexiconEntry("H7462", "רָעָה", "ra'á", "Hebreo", "Pastorear, cuidar, alimentar", "Imagen del Señor como Pastor cercano y atento en Salmos 23:1."),
        SpanishLexiconEntry("H0216", "אוֹר", "or", "Hebreo", "Luz", "Primera obra de la creación (Génesis 1:3) y símbolo de la salvación del Señor (Salmos 27:1)."),
        SpanishLexiconEntry("H8451", "תּוֹרָה", "torá", "Hebreo", "Instrucción, enseñanza, guía de vida", "Más que reglas frías: dirección amorosa de un Padre que enseña a caminar."),
        SpanishLexiconEntry("H7356", "רַחֲמִים", "rachamím", "Hebreo", "Compasión tierna, misericordia maternal", "Relacionada con 'vientre materno': ternura profunda de Dios hacia sus hijos."),
        SpanishLexiconEntry("H4268", "מַחֲסֶה", "machasé", "Hebreo", "Refugio, abrigo seguro en la tormenta", "Salmos 46:1: Dios es nuestro refugio y fortaleza.")
    ).associateBy { normalizeCode(it.strongs) }

    fun normalizeCode(code: String): String {
        val trimmed = code.trim().uppercase()
        if (trimmed.length < 2) return trimmed
        val prefix = trimmed.first()
        val num = trimmed.drop(1).filter { it.isDigit() }.toIntOrNull() ?: return trimmed
        return "$prefix${num.toString().padStart(4, '0')}"
    }

    fun lookup(strongsCode: String): SpanishLexiconEntry? = entries[normalizeCode(strongsCode)]

    fun allEntries(): List<SpanishLexiconEntry> = entries.values.toList()
}
