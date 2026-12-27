package com.quevaprimero.app.tts

import android.content.Context
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import com.quevaprimero.app.data.db.VerseEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale

data class TtsUiState(
    val isReady: Boolean = false,
    val isPlaying: Boolean = false,
    val currentVerseNumber: Int? = null,
    val speed: Float = 1.0f
)

class BibleTtsController(context: Context) {
    private val _state = MutableStateFlow(TtsUiState())
    val state: StateFlow<TtsUiState> = _state.asStateFlow()

    private var tts: TextToSpeech? = null
    private var playlist: List<VerseEntity> = emptyList()
    private var currentIndex: Int = 0
    private var activePlayback = false

    init {
        tts = TextToSpeech(context.applicationContext) { status ->
            if (status == TextToSpeech.SUCCESS) {
                val esMx = Locale("es", "MX")
                val esEs = Locale("es", "ES")
                val res = tts?.setLanguage(esMx)
                if (res == TextToSpeech.LANG_MISSING_DATA || res == TextToSpeech.LANG_NOT_SUPPORTED) {
                    tts?.setLanguage(esEs)
                }
                tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                    override fun onStart(utteranceId: String?) {}
                    override fun onError(utteranceId: String?) {
                        stop()
                    }
                    override fun onDone(utteranceId: String?) {
                        if (!activePlayback) return
                        val next = currentIndex + 1
                        if (next < playlist.size) {
                            currentIndex = next
                            speakCurrent()
                        } else {
                            activePlayback = false
                            _state.value = _state.value.copy(isPlaying = false, currentVerseNumber = null)
                        }
                    }
                })
                _state.value = _state.value.copy(isReady = true)
            }
        }
    }

    fun setSpeed(speed: Float) {
        val clamped = speed.coerceIn(0.6f, 1.8f)
        tts?.setSpeechRate(clamped)
        _state.value = _state.value.copy(speed = clamped)
    }

    fun startFrom(verses: List<VerseEntity>, startVerseNumber: Int? = null) {
        if (!_state.value.isReady || verses.isEmpty()) return
        playlist = verses
        currentIndex = if (startVerseNumber != null) {
            verses.indexOfFirst { it.verse == startVerseNumber }.coerceAtLeast(0)
        } else 0
        activePlayback = true
        speakCurrent()
    }

    fun togglePlayPause(verses: List<VerseEntity>, fallbackStartVerse: Int? = null) {
        if (_state.value.isPlaying) {
            stop()
        } else {
            startFrom(verses, _state.value.currentVerseNumber ?: fallbackStartVerse)
        }
    }

    fun nextVerse() {
        if (playlist.isEmpty()) return
        if (currentIndex + 1 < playlist.size) {
            currentIndex++
            activePlayback = true
            speakCurrent()
        }
    }

    fun previousVerse() {
        if (playlist.isEmpty()) return
        if (currentIndex > 0) {
            currentIndex--
            activePlayback = true
            speakCurrent()
        }
    }

    private fun speakCurrent() {
        val v = playlist.getOrNull(currentIndex) ?: return
        _state.value = _state.value.copy(isPlaying = true, currentVerseNumber = v.verse)
        tts?.setSpeechRate(_state.value.speed)
        tts?.speak(v.text, TextToSpeech.QUEUE_FLUSH, null, "v_${v.verse}")
    }

    fun stop() {
        activePlayback = false
        tts?.stop()
        _state.value = _state.value.copy(isPlaying = false, currentVerseNumber = null)
    }

    fun shutdown() {
        activePlayback = false
        tts?.stop()
        tts?.shutdown()
        tts = null
    }
}
