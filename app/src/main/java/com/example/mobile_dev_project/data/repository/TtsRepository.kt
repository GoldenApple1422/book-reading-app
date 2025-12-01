package com.example.mobile_dev_project.data.repository

import android.content.Context
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import androidx.compose.ui.text.TextRange
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.jsoup.Jsoup
import java.util.Locale
import java.util.UUID

/**
 * Represents the various states of the Text-to-Speech engine.
 */
sealed class TtsState {
    /** Initial state before any TTS operations */
    object Idle : TtsState()

    /** TTS is preparing a chapter for playback */
    object Preparing : TtsState()

    /**
     * TTS is actively playing audio
     * @param chapter The current chapter being read
     * @param offset The character offset within the chapter text
     */
    data class Playing(val chapter: Int, val offset: Int) : TtsState()

    /** Playback is paused and can be resumed */
    object Paused : TtsState()

    /** Playback has been stopped and reset to beginning */
    object Stopped : TtsState()

    /**
     * An error occurred during TTS operations
     * @param message Description of the error
     */
    data class Error(val message: String) : TtsState()
}

/**
 * Repository for managing Text-to-Speech functionality for ebook reading.
 * Handles TTS initialization, playback control, and text highlighting synchronization.
 *
 * @param context Android context for TTS initialization
 * @param scope CoroutineScope for managing asynchronous state updates
 */
class TtsRepository(
    private val context: Context, private val scope: CoroutineScope
) : TextToSpeech.OnInitListener {
    /** StateFlow emitting the current TTS playback state */
    private val _ttsState = MutableStateFlow<TtsState>(TtsState.Idle)
    val ttsState = _ttsState.asStateFlow()

    /** StateFlow emitting the current speech rate (0.5 = normal speed) */
    private var _speechRate = MutableStateFlow(0.5f)
    val speechRate = _speechRate.asStateFlow()

    /** StateFlow emitting the current pitch value (0.5 = normal pitch) */
    private var _pitchValue = MutableStateFlow(0.5f)
    val pitchValue = _pitchValue.asStateFlow()

    /** StateFlow emitting the current text highlight range for visual synchronization */
    private val _highlight = MutableStateFlow<TextRange?>(null)
    val highlight = _highlight.asStateFlow()

    /** The Android TextToSpeech engine instance */
    private var tts: TextToSpeech? = null

    /** Flag indicating whether TTS has been successfully initialized */
    private var initialized = false

    /** The full text content of the current chapter */
    internal var chapterText: String = ""

    /** The index of the current chapter being read */
    internal var currentChapter: Int = 0

    /** The current character offset within the chapter text */
    internal var currentOffset: Int = 0

    /** Length of the last spoken chunk, used for offset tracking */
    private var lastChunkLength: Int = 0

    init {
        tts = TextToSpeech(context, this)
    }

    /**
     * Callback invoked when the TextToSpeech engine is initialized.
     * Sets up the TTS language, speech parameters, and utterance progress listener.
     *
     * @param status SUCCESS if initialization succeeded, ERROR otherwise
     */
    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            initialized = true
            tts?.language = Locale.ENGLISH
            tts?.setSpeechRate(_speechRate.value)
            tts?.setPitch(_pitchValue.value)

            tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                /**
                 * Called when TTS begins speaking an utterance.
                 * Updates the highlight range and playback state.
                 */
                override fun onStart(utteranceId: String?) {
                    scope.launch {
                        _highlight.emit(
                            TextRange(
                                currentOffset,
                                currentOffset + lastChunkLength
                            )
                        )
                        _ttsState.emit(TtsState.Playing(currentChapter, currentOffset))
                    }
                }

                /**
                 * Called when TTS finishes speaking an utterance.
                 * Advances the offset and speaks the next chunk.
                 */
                override fun onDone(utteranceId: String?) {
                    currentOffset += lastChunkLength
                    speakChunk()
                }

                /**
                 * Called when an error occurs during utterance playback.
                 */
                override fun onError(utteranceId: String?) {
                    _ttsState.value = TtsState.Error("Playback error")
                }
            })
        } else {
            _ttsState.value = TtsState.Error("TTS initialization failed")
        }
    }

    /**
     * Prepares a chapter for TTS playback.
     * Parses HTML content to extract plain text and resets playback position.
     *
     * @param chapter The chapter index
     * @param html The HTML content of the chapter
     */
    suspend fun prepareChapter(chapter: Int, html: String) {
        _ttsState.value = TtsState.Preparing

        currentChapter = chapter
        chapterText = Jsoup.parse(html).text()
        currentOffset = 0

        _ttsState.value = TtsState.Paused
    }

    /**
     * Starts or resumes TTS playback from the current offset.
     * Does nothing if TTS is not initialized or no chapter text is loaded.
     */
    fun play() {
        if (!initialized || chapterText.isEmpty()) return
        speakChunk()
    }

    /**
     * Speaks the next chunk of text starting from the current offset.
     * Text is split into chunks of 1200 characters to work within TTS engine limits.
     * When the chunk is empty, playback is marked as stopped.
     */
    private fun speakChunk() {
        val chunk = chapterText.drop(currentOffset).take(1200)
        lastChunkLength = chunk.length

        if (chunk.isEmpty()) {
            _ttsState.value = TtsState.Stopped
            return
        }

        val id = UUID.randomUUID().toString()
        tts?.speak(chunk, TextToSpeech.QUEUE_FLUSH, null, id)
    }

    /**
     * Pauses TTS playback while maintaining the current position.
     * Can be resumed with [play].
     */
    fun pause() {
        tts?.stop()
        _ttsState.value = TtsState.Paused
    }

    /**
     * Stops TTS playback and resets the position to the beginning of the chapter.
     */
    fun stop() {
        tts?.stop()
        currentOffset = 0
        _ttsState.value = TtsState.Stopped
    }

    /**
     * Seeks to a specific character position within the chapter.
     * Position is clamped to valid range [0, chapterText.length].
     *
     * @param position The character offset to seek to
     */
    fun seekTo(position: Int) {
        currentOffset = position.coerceIn(0, chapterText.length)
        _ttsState.value = TtsState.Paused
    }

    /**
     * Sets the speech rate for TTS playback.
     *
     * @param value Speech rate multiplier
     */
    fun setRate(value: Float) {
        _speechRate.value = value
        tts?.setSpeechRate(value)
    }

    /**
     * Sets the pitch for TTS playback.
     *
     * @param value Pitch multiplier
     */
    fun setPitch(value: Float) {
        _pitchValue.value = value
        tts?.setPitch(value)
    }
}