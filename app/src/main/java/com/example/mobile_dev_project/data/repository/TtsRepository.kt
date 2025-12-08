package com.example.mobile_dev_project.data.repository

import android.content.Context
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.util.Log
import androidx.compose.ui.text.TextRange
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.jsoup.Jsoup
import java.util.Locale
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

private const val TAG = "TtsRepository"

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
 */
@Singleton
class TtsRepository @Inject constructor(
    @ApplicationContext private val context: Context
) : TextToSpeech.OnInitListener {
    /** StateFlow emitting the current TTS playback state */
    private val _ttsState = MutableStateFlow<TtsState>(TtsState.Idle)
    val ttsState = _ttsState.asStateFlow()

    /** StateFlow emitting the current speech rate */
    private var _speechRate = MutableStateFlow(1.0f)
    val speechRate = _speechRate.asStateFlow()

    /** StateFlow emitting the current pitch value */
    private var _pitchValue = MutableStateFlow(1.0f)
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
            Log.d(TAG, "TTS initialized successfully. Rate: ${_speechRate.value}, Pitch: ${_pitchValue.value}")

            tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                /**
                 * Called when TTS begins speaking an utterance.
                 * Updates the highlight range and playback state.
                 */
                override fun onStart(utteranceId: String?) {
                    _highlight.value = TextRange(
                        currentOffset,
                        currentOffset + lastChunkLength
                    )
                    _ttsState.value = TtsState.Playing(currentChapter, currentOffset)
                }

                /**
                 * Called when TTS finishes speaking an utterance.
                 * Advances the offset and speaks the next chunk only if still playing.
                 */
                override fun onDone(utteranceId: String?) {
                    // Only continue if we're in a Playing state
                    val currentState = _ttsState.value
                    if (currentState is TtsState.Playing) {
                        currentOffset += lastChunkLength
                        speakChunk()
                    } else {
                        Log.d(TAG, "onDone called but state is $currentState, not continuing")
                    }
                }

                /**
                 * Called when an error occurs during utterance playback.
                 */
                override fun onError(utteranceId: String?) {
                    _ttsState.value = TtsState.Error("Playback error")
                }
            })
        } else {
            Log.e(TAG, "TTS initialization failed with status: $status")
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

        Log.d(TAG, "Prepared chapter $chapter. Text length: ${chapterText.length} characters")
        Log.d(TAG, "First 100 chars: ${chapterText.take(100)}")

        _ttsState.value = TtsState.Paused
    }

    /**
     * Starts or resumes TTS playback from the current offset.
     * Does nothing if TTS is not initialized or no chapter text is loaded.
     */
    fun play() {
        Log.d(TAG, "play() called. initialized=$initialized, chapterText.length=${chapterText.length}")
        if (!initialized) {
            Log.e(TAG, "Cannot play: TTS not initialized")
            return
        }
        if (chapterText.isEmpty()) {
            Log.e(TAG, "Cannot play: No chapter text loaded")
            return
        }
        speakChunk()
    }

    /**
     * Speaks the next chunk of text starting from the current offset.
     * Text is split by sentences (". ") to maintain better position tracking.
     * When no more text remains, playback is marked as stopped.
     */
    private fun speakChunk() {
        // Get remaining text from current offset
        val remainingText = chapterText.drop(currentOffset)

        if (remainingText.isEmpty()) {
            Log.d(TAG, "No more text to speak. Stopping playback.")
            _ttsState.value = TtsState.Stopped
            return
        }

        // Find the next sentence boundary (". " or end of text)
        val sentenceEndIndex = remainingText.indexOf(". ")
        val chunk = if (sentenceEndIndex != -1) {
            // Include the period and space
            remainingText.substring(0, sentenceEndIndex + 2)
        } else {
            // No more sentences, take remaining text
            remainingText
        }

        lastChunkLength = chunk.length

        val id = UUID.randomUUID().toString()
        Log.d(TAG, "Speaking chunk (${chunk.length} chars): ${chunk.take(50)}...")
        val result = tts?.speak(chunk, TextToSpeech.QUEUE_FLUSH, null, id)
        Log.d(TAG, "TTS speak() returned: $result")
    }

    /**
     * Pauses TTS playback while maintaining the current position.
     * Can be resumed with [play].
     */
    fun pause() {
        Log.d(TAG, "TTS pause()")
        _ttsState.value = TtsState.Paused
        tts?.stop()
    }

    /**
     * Stops TTS playback and resets the position to the beginning of the chapter.
     */
    fun stop() {
        Log.d(TAG, "TTS stop()")
        _ttsState.value = TtsState.Stopped
        tts?.stop()
        currentOffset = 0
    }

    /**
     * Seeks to a specific character position within the chapter.
     * Position is clamped to valid range [0, chapterText.length].
     *
     * @param position The character offset to seek to
     */
    fun seekTo(position: Int) {
        Log.d(TAG, "TTS seekTo() $position")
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
        Log.d(TAG, "TTS setRate(${value})")
        tts?.setSpeechRate(value)
    }

    /**
     * Sets the pitch for TTS playback.
     *
     * @param value Pitch multiplier
     */
    fun setPitch(value: Float) {
        _pitchValue.value = value
        Log.d(TAG, "TTS setPitch(${value})")
        tts?.setPitch(value)
    }
}