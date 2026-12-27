package com.quevaprimero.app.audio

import kotlinx.serialization.Serializable
import java.net.URLEncoder
import java.security.MessageDigest

enum class MusicCategory(
    val id: String,
    val emoji: String,
    val title: String,
    val subtitle: String
) {
    HYMNS("hymns", "🎻", "Himnos y Música Sacra", "Clásicos instrumentales de fe y adoración"),
    GUITAR("guitar", "🎸", "Guitarra Acústica Serena", "Cuerdas cálidas para leer sin distracciones"),
    PIANO("piano", "🎹", "Piano de Oración", "Melodías suaves de piano contemplativo"),
    WORSHIP_CALM("calm", "✨", "Quietud y Adoración", "Colección completa Calming (13 pistas serenas)"),
    NATURE("nature", "🌧️", "Naturaleza y Lluvia", "Lluvia suave en bucle continuo para enfocarse")
}

enum class MusicPlaybackMode(val key: String, val label: String, val emoji: String) {
    PLAYLIST("PLAYLIST", "Lista continua", "🔁"),
    REPEAT_ONE("REPEAT_ONE", "Repetir pista", "🔂"),
    SHUFFLE("SHUFFLE", "Aleatorio", "🔀");

    fun next(): MusicPlaybackMode = when (this) {
        PLAYLIST -> REPEAT_ONE
        REPEAT_ONE -> SHUFFLE
        SHUFFLE -> PLAYLIST
    }

    companion object {
        fun fromKey(key: String?): MusicPlaybackMode =
            entries.firstOrNull { it.key == key } ?: PLAYLIST
    }
}

data class CatalogTrack(
    val id: String,
    val title: String,
    val subtitle: String,
    val artist: String,
    val license: String,
    val durationLabel: String,
    val sizeLabel: String,
    val category: MusicCategory,
    val wikimediaFileName: String
) {
    val fileExtension: String
        get() = wikimediaFileName.substringAfterLast('.', "ogg").lowercase()
}

@Serializable
data class LocalAudioTrack(
    val id: String,
    val title: String,
    val uriString: String,
    val folderName: String = "Tu teléfono"
)

object AmbientMusicCatalog {

    val tracks: List<CatalogTrack> = listOf(
        // 1. Himnos y Música Sacra (6 pistas)
        CatalogTrack(
            id = "hymn_amazing_grace_strings",
            title = "Sublime Gracia (Cuerdas)",
            subtitle = "Versión instrumental de cuerdas del himno clásico",
            artist = "USAF Band Strolling Strings",
            license = "Dominio Público",
            durationLabel = "2:05",
            sizeLabel = "2.3 MB",
            category = MusicCategory.HYMNS,
            wikimediaFileName = "Amazing_Grace_(USAFB_strings).ogg"
        ),
        CatalogTrack(
            id = "hymn_amazing_grace_piano",
            title = "Sublime Gracia (Piano y Orquesta)",
            subtitle = "Arreglo contemplativo de Sublime Gracia",
            artist = "Kevin MacLeod (Incompetech)",
            license = "CC BY 3.0",
            durationLabel = "3:09",
            sizeLabel = "7.2 MB",
            category = MusicCategory.HYMNS,
            wikimediaFileName = "Amazing_Grace_2011_(ISRC_USUAN1100820).mp3"
        ),
        CatalogTrack(
            id = "hymn_jesu_joy",
            title = "Jesús, Alegría de los Hombres",
            subtitle = "Cantata BWV 147 de J. S. Bach en piano, órgano y arpa",
            artist = "J. S. Bach · arr. Kevin MacLeod",
            license = "CC BY 2.0",
            durationLabel = "3:14",
            sizeLabel = "2.7 MB",
            category = MusicCategory.HYMNS,
            wikimediaFileName = "Jesu,_Joy_of_Man's_Desiring2.ogg"
        ),
        CatalogTrack(
            id = "hymn_a_little_faith",
            title = "Un Poco de Fe",
            subtitle = "Melodía instrumental serena y reverente",
            artist = "Kevin MacLeod (Incompetech)",
            license = "CC BY 3.0",
            durationLabel = "1:28",
            sizeLabel = "1.5 MB",
            category = MusicCategory.HYMNS,
            wikimediaFileName = "Kevin_MacLeod_-_A_Little_Faith.ogg"
        ),
        CatalogTrack(
            id = "hymn_bach_air",
            title = "Aria en Sol (J. S. Bach)",
            subtitle = "Suite Orquestal N.º 3, serena y majestuosa",
            artist = "J. S. Bach · USAF Band",
            license = "Dominio Público",
            durationLabel = "3:03",
            sizeLabel = "3.6 MB",
            category = MusicCategory.HYMNS,
            wikimediaFileName = "Air.ogg"
        ),
        CatalogTrack(
            id = "hymn_canon_d",
            title = "Canon en Re Mayor",
            subtitle = "Clásico instrumental de paz y gratitud",
            artist = "J. Pachelbel · Kevin MacLeod",
            license = "CC BY 3.0",
            durationLabel = "5:56",
            sizeLabel = "5.3 MB",
            category = MusicCategory.HYMNS,
            wikimediaFileName = "Kevin_MacLeod_-_Canon_in_D_Major.ogg"
        ),

        // 2. Guitarra Acústica Serena (4 pistas)
        CatalogTrack(
            id = "guitar_solo_acoustic",
            title = "Guitarra Acústica de Quietud",
            subtitle = "Arpegios cálidos de guitarra sola para leer en paz",
            artist = "Jason Shaw (Audionautix)",
            license = "CC BY 3.0",
            durationLabel = "3:12",
            sizeLabel = "3.0 MB",
            category = MusicCategory.GUITAR,
            wikimediaFileName = "Jason_Shaw_-_SOLO_ACOUSTIC_GUITAR.ogg"
        ),
        CatalogTrack(
            id = "guitar_canon_d",
            title = "Canon en Re (Guitarra Clásica)",
            subtitle = "Arreglo suave en guitarra acústica de Pachelbel",
            artist = "Aitua",
            license = "CC BY-SA 4.0",
            durationLabel = "3:22",
            sizeLabel = "2.2 MB",
            category = MusicCategory.GUITAR,
            wikimediaFileName = "Pachelbel_-_Canon_in_D_major,_P._37_(Guitar).ogg"
        ),
        CatalogTrack(
            id = "guitar_upon_mountain",
            title = "Sobre Esta Montaña",
            subtitle = "Guitarra acústica folk en afinación abierta",
            artist = "Liam Riley (The Fitzcarraldos)",
            license = "CC BY-SA 3.0",
            durationLabel = "1:12",
            sizeLabel = "1.4 MB",
            category = MusicCategory.GUITAR,
            wikimediaFileName = "Upon_This_Mountain_-_Liam_Riley-_The_Fitzcarraldos.ogg"
        ),
        CatalogTrack(
            id = "guitar_windswept",
            title = "Brisa Acústica (Windswept)",
            subtitle = "Cuerdas suaves y acústica relajante",
            artist = "Kevin MacLeod (Incompetech)",
            license = "CC BY 3.0",
            durationLabel = "3:28",
            sizeLabel = "4.6 MB",
            category = MusicCategory.GUITAR,
            wikimediaFileName = "Kevin_MacLeod_-_Windswept.ogg"
        ),

        // 3. Piano de Oración y Quietud (7 pistas)
        CatalogTrack(
            id = "piano_clean_soul",
            title = "Alma Serena (Clean Soul)",
            subtitle = "Piano cálido y fondo suave de oración",
            artist = "Kevin MacLeod (Incompetech)",
            license = "CC BY 3.0",
            durationLabel = "5:07",
            sizeLabel = "4.8 MB",
            category = MusicCategory.PIANO,
            wikimediaFileName = "Kevin_MacLeod_-_Clean_Soul.ogg"
        ),
        CatalogTrack(
            id = "piano_calmant",
            title = "Calma en Su Presencia (Calmant)",
            subtitle = "Piano lento y delicado para lectura profunda",
            artist = "Kevin MacLeod (Incompetech)",
            license = "CC BY 3.0",
            durationLabel = "3:24",
            sizeLabel = "3.7 MB",
            category = MusicCategory.PIANO,
            wikimediaFileName = "Kevin_MacLeod_-_Calmant.ogg"
        ),
        CatalogTrack(
            id = "piano_gymnopedie_1",
            title = "Piano Contemplativo I (Gymnopédie 1)",
            subtitle = "Piano solo tranquilo y luminoso",
            artist = "Erik Satie · Kevin MacLeod",
            license = "CC BY 3.0",
            durationLabel = "3:07",
            sizeLabel = "3.4 MB",
            category = MusicCategory.PIANO,
            wikimediaFileName = "Kevin_MacLeod_-_Erik_Satie_Gymnopedie_No_1.ogg"
        ),
        CatalogTrack(
            id = "piano_gymnopedie_2",
            title = "Piano Contemplativo II (Gymnopédie 2)",
            subtitle = "Notas suaves de piano para meditar la Palabra",
            artist = "Erik Satie · Kevin MacLeod",
            license = "CC BY 3.0",
            durationLabel = "2:39",
            sizeLabel = "2.8 MB",
            category = MusicCategory.PIANO,
            wikimediaFileName = "Kevin_MacLeod_-_Erik_Satie_Gymnopedie_No_2.ogg"
        ),
        CatalogTrack(
            id = "piano_gymnopedie_3",
            title = "Piano Contemplativo III (Gymnopédie 3)",
            subtitle = "Melodía introspectiva en piano solo",
            artist = "Erik Satie · Kevin MacLeod",
            license = "CC BY 3.0",
            durationLabel = "2:25",
            sizeLabel = "2.6 MB",
            category = MusicCategory.PIANO,
            wikimediaFileName = "Kevin_MacLeod_-_Erik_Satie_Gymnopedie_No_3.ogg"
        ),
        CatalogTrack(
            id = "piano_autumn_day",
            title = "Tarde de Otoño",
            subtitle = "Piano apacible con armonía cálida",
            artist = "Kevin MacLeod (Incompetech)",
            license = "CC BY 3.0",
            durationLabel = "3:05",
            sizeLabel = "4.2 MB",
            category = MusicCategory.PIANO,
            wikimediaFileName = "Kevin_MacLeod_-_Autumn_Day.ogg"
        ),
        CatalogTrack(
            id = "piano_winter_reflections",
            title = "Reflexiones Serenas",
            subtitle = "Piano suave para escribir notas y devocionales",
            artist = "Kevin MacLeod (Incompetech)",
            license = "CC BY 3.0",
            durationLabel = "2:22",
            sizeLabel = "2.9 MB",
            category = MusicCategory.PIANO,
            wikimediaFileName = "Kevin_MacLeod_-_Winter_Reflections.ogg"
        ),

        // 4. Quietud y Adoración — Colección Calming (13 pistas)
        CatalogTrack(
            id = "calm_bathed_in_light",
            title = "Bañado en Su Luz",
            subtitle = "Ambiente luminoso y sereno de oración",
            artist = "Kevin MacLeod (Incompetech)",
            license = "CC BY 3.0",
            durationLabel = "2:46",
            sizeLabel = "3.4 MB",
            category = MusicCategory.WORSHIP_CALM,
            wikimediaFileName = "Kevin_MacLeod_-_Bathed_in_the_Light.ogg"
        ),
        CatalogTrack(
            id = "calm_silver_blue_light",
            title = "Luz Azul Serena",
            subtitle = "Pad ambiental profundo de adoración quieta",
            artist = "Kevin MacLeod (Incompetech)",
            license = "CC BY 3.0",
            durationLabel = "5:50",
            sizeLabel = "7.1 MB",
            category = MusicCategory.WORSHIP_CALM,
            wikimediaFileName = "Kevin_MacLeod_-_Silver_Blue_Light.ogg"
        ),
        CatalogTrack(
            id = "calm_meditation_1",
            title = "Meditación Instrumental I",
            subtitle = "Acordes reposados para leer sin prisa",
            artist = "Kevin MacLeod (Incompetech)",
            license = "CC BY 3.0",
            durationLabel = "3:33",
            sizeLabel = "3.7 MB",
            category = MusicCategory.WORSHIP_CALM,
            wikimediaFileName = "Kevin_MacLeod_-_01_-_Meditation_Impromptu_01.ogg"
        ),
        CatalogTrack(
            id = "calm_meditation_2",
            title = "Meditación Instrumental II",
            subtitle = "Armonía tranquila de reflexión bíblica",
            artist = "Kevin MacLeod (Incompetech)",
            license = "CC BY 3.0",
            durationLabel = "4:09",
            sizeLabel = "4.3 MB",
            category = MusicCategory.WORSHIP_CALM,
            wikimediaFileName = "Kevin_MacLeod_-_02_-_Meditation_Impromptu_02.ogg"
        ),
        CatalogTrack(
            id = "calm_meditation_3",
            title = "Meditación Instrumental III",
            subtitle = "Fondo musical suave para estudio y notas",
            artist = "Kevin MacLeod (Incompetech)",
            license = "CC BY 3.0",
            durationLabel = "4:15",
            sizeLabel = "4.4 MB",
            category = MusicCategory.WORSHIP_CALM,
            wikimediaFileName = "Kevin_MacLeod_-_03_-_Meditation_Impromptu_03.ogg"
        ),
        CatalogTrack(
            id = "calm_dream_culture",
            title = "Descanso del Alma",
            subtitle = "Texturas suaves para silenciar la mente",
            artist = "Kevin MacLeod (Incompetech)",
            license = "CC BY 3.0",
            durationLabel = "3:34",
            sizeLabel = "4.3 MB",
            category = MusicCategory.WORSHIP_CALM,
            wikimediaFileName = "Kevin_MacLeod_-_Dream_Culture.ogg"
        ),
        CatalogTrack(
            id = "calm_enchanted_journey",
            title = "Camino de Paz",
            subtitle = "Viaje instrumental sereno y contemplativo",
            artist = "Kevin MacLeod (Incompetech)",
            license = "CC BY 3.0",
            durationLabel = "4:30",
            sizeLabel = "5.8 MB",
            category = MusicCategory.WORSHIP_CALM,
            wikimediaFileName = "Kevin_MacLeod_-_Enchanted_Journey.ogg"
        ),
        CatalogTrack(
            id = "calm_inner_light",
            title = "Luz Interior (9 min)",
            subtitle = "Sesión larga de quietud y enfoque devocional",
            artist = "Kevin MacLeod (Incompetech)",
            license = "CC BY 3.0",
            durationLabel = "9:36",
            sizeLabel = "13.5 MB",
            category = MusicCategory.WORSHIP_CALM,
            wikimediaFileName = "Kevin_MacLeod_-_Inner_Light.ogg"
        ),
        CatalogTrack(
            id = "calm_passing_of_time",
            title = "En Su Tiempo Perfecto",
            subtitle = "Cadencia suave de esperanza y reposo",
            artist = "Kevin MacLeod (Incompetech)",
            license = "CC BY 3.0",
            durationLabel = "3:45",
            sizeLabel = "3.9 MB",
            category = MusicCategory.WORSHIP_CALM,
            wikimediaFileName = "Kevin_MacLeod_-_On_the_Passing_of_Time.ogg"
        ),
        CatalogTrack(
            id = "calm_sovereign_quarter",
            title = "Soberano",
            subtitle = "Cuerdas solemnes y atmósfera de reverencia",
            artist = "Kevin MacLeod (Incompetech)",
            license = "CC BY 3.0",
            durationLabel = "4:51",
            sizeLabel = "5.5 MB",
            category = MusicCategory.WORSHIP_CALM,
            wikimediaFileName = "Kevin_MacLeod_-_Sovereign_Quarter.ogg"
        ),
        CatalogTrack(
            id = "calm_smoother_move",
            title = "Paso Sereno",
            subtitle = "Fluir tranquilo para lecturas prolongadas",
            artist = "Kevin MacLeod (Incompetech)",
            license = "CC BY 3.0",
            durationLabel = "4:38",
            sizeLabel = "5.1 MB",
            category = MusicCategory.WORSHIP_CALM,
            wikimediaFileName = "Kevin_MacLeod_-_Smoother_Move.ogg"
        ),
        CatalogTrack(
            id = "calm_danse_morialta",
            title = "Alabanza Suave (Arpa y Flauta)",
            subtitle = "Arpa delicada con aire pastoral",
            artist = "Kevin MacLeod (Incompetech)",
            license = "CC BY 3.0",
            durationLabel = "3:56",
            sizeLabel = "4.8 MB",
            category = MusicCategory.WORSHIP_CALM,
            wikimediaFileName = "Kevin_MacLeod_-_Danse_Morialta.ogg"
        ),
        CatalogTrack(
            id = "calm_tranquility",
            title = "Tranquilidad Profunda (16 min)",
            subtitle = "Pista extendida para oración y estudio largo",
            artist = "Kevin MacLeod (Incompetech)",
            license = "CC BY 3.0",
            durationLabel = "16:27",
            sizeLabel = "17.4 MB",
            category = MusicCategory.WORSHIP_CALM,
            wikimediaFileName = "Kevin_MacLeod_-_Tranquility.ogg"
        ),

        // 5. Naturaleza y Lluvia (2 pistas)
        CatalogTrack(
            id = "nature_rain_window",
            title = "Lluvia en la Ventana",
            subtitle = "Lluvia natural en bucle continuo para concentrarse",
            artist = "Cori Samuel (PDSounds)",
            license = "Dominio Público",
            durationLabel = "1:22",
            sizeLabel = "1.2 MB",
            category = MusicCategory.NATURE,
            wikimediaFileName = "Rain_against_the_window.ogg"
        ),
        CatalogTrack(
            id = "nature_rain_soft",
            title = "Lluvia Suave (Malkosh)",
            subtitle = "Lluvia tranquila y constante de fondo",
            artist = "Effib (Wikimedia Commons)",
            license = "CC BY-SA 3.0",
            durationLabel = "0:26",
            sizeLabel = "0.4 MB",
            category = MusicCategory.NATURE,
            wikimediaFileName = "Sound_of_rain.ogg"
        )
    )

    val byId: Map<String, CatalogTrack> = tracks.associateBy { it.id }

    fun tracksForCategory(category: MusicCategory): List<CatalogTrack> =
        tracks.filter { it.category == category }

    /**
     * Builds direct Wikimedia Commons CDN URL using the deterministic MD5 hash path,
     * plus Special:FilePath fallback URL.
     */
    fun buildWikimediaUrls(fileName: String): List<String> {
        val canonical = fileName.trim().replace(' ', '_')
        val digest = MessageDigest.getInstance("MD5")
            .digest(canonical.toByteArray(Charsets.UTF_8))
        val hex = digest.joinToString("") { "%02x".format(it) }
        val encoded = URLEncoder.encode(canonical, "UTF-8")
            .replace("+", "%20")
            .replace("%28", "(")
            .replace("%29", ")")
            .replace("%2C", ",")
            .replace("%27", "%27")
        val directCdn = "https://upload.wikimedia.org/wikipedia/commons/${hex.substring(0, 1)}/${hex.substring(0, 2)}/$encoded"
        val specialPath = "https://commons.wikimedia.org/wiki/Special:FilePath/$encoded"
        return listOf(directCdn, specialPath)
    }
}
