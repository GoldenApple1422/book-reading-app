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

sealed class TtsState {
    object Idle : TtsState()
    object Preparing : TtsState()
    data class Playing(val chapter: Int, val offset: Int) : TtsState()
    object Paused : TtsState()
    object Stopped : TtsState()
    data class Error(val message: String) : TtsState()
}

class TtsRepository(
    private val context: Context, private val scope: CoroutineScope
) : TextToSpeech.OnInitListener {
    private val _ttsState = MutableStateFlow<TtsState>(TtsState.Idle)
    val ttsState = _ttsState.asStateFlow()

    private var _speechRate = MutableStateFlow(0.5f)
    val speechRate = _speechRate.asStateFlow()

    private var _pitchValue = MutableStateFlow(0.5f)
    val pitchValue = _pitchValue.asStateFlow()

    private val _highlight = MutableStateFlow<TextRange?>(null)
    val highlight = _highlight.asStateFlow()

    private var tts: TextToSpeech? = null
    private var initialized = false

    private var chapterText: String = ""
    private var currentChapter: Int = 0
    private var currentOffset: Int = 0
    private var lastChunkLength: Int = 0

    init {
        tts = TextToSpeech(context, this)
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            initialized = true
            tts?.language = Locale.ENGLISH
            tts?.setSpeechRate(_speechRate.value)
            tts?.setPitch(_pitchValue.value)

            tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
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

                override fun onDone(utteranceId: String?) {
                    currentOffset += lastChunkLength
                    speakChunk()
                }

                override fun onError(utteranceId: String?) {
                    _ttsState.value = TtsState.Error("Playback error")
                }
            })
        } else {
            _ttsState.value = TtsState.Error("TTS initialization failed")
        }
    }

    suspend fun prepareChapter(chapter: Int, html: String) {
        _ttsState.value = TtsState.Preparing

        currentChapter = chapter
        chapterText = Jsoup.parse(html).text()
        currentOffset = 0

        _ttsState.value = TtsState.Paused
    }

    fun play() {
        if (!initialized || chapterText.isEmpty()) return
        speakChunk()
    }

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

    fun pause() {
        tts?.stop()
        _ttsState.value = TtsState.Paused
    }

    fun stop() {
        tts?.stop()
        currentOffset = 0
        _ttsState.value = TtsState.Stopped
    }

    fun seekTo(position: Int) {
        currentOffset = position.coerceIn(0, chapterText.length)
        _ttsState.value = TtsState.Paused
    }

    fun setRate(value: Float) {
        _speechRate.value = value
        tts?.setSpeechRate(value)
    }

    fun setPitch(value: Float) {
        _pitchValue.value = value
        tts?.setPitch(value)
    }
}