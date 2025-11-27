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
    private val context: Context,
    private val scope: CoroutineScope
) : TextToSpeech.OnInitListener {
    private val _ttsState = MutableStateFlow<TtsState>(TtsState.Idle)
    val ttsState = _ttsState.asStateFlow()

    private val _speechRate = MutableStateFlow(0.5f)
    val speechRate = _speechRate.asStateFlow()

    private val _pitchValue = MutableStateFlow(0.5f)
    val pitchValue = _pitchValue.asStateFlow()

    private var tts: TextToSpeech? = null
    private var initializaed = false

    private var chapterText: String? = ""
    private var currentOffset = 0

    init {
        tts = TextToSpeech(context, this)
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            initializaed = true
            tts?.language = Locale.ENGLISH
            tts?.setSpeechRate(_speechRate.value)
            tts?.setPitch(_pitchValue.value)
        } else {
            println("TextToSpeech initialization failed.")
            _ttsState.value = TtsState.Error
        }
    }

    suspend fun prepareChapter(html: String) {
        _ttsState.value = TtsState.Preparing

        chapterText = Jsoup.parse(html).text()
        currentOffset = 0

        _ttsState.value = TtsState.Paused
    }

    fun play() {
        if (!initializaed || chapterText.isEmpty()) {
            return
        }

        _ttsState.value = TtsState.Playing
        speakChunk()
    }

    private fun speakChunk() {
        val chunk = chapterText.drop(currentOffset).take(1200)
        if (chunk.isEmpty()) {
            _ttsState.value = TtsState.Stopped
            return
        }

        val id = UUID.randomUUID().toString()
        tts?.speak(chunk, TextToSpeech.QUEUE_FLUSH, null, id)

        tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(utteranceId: String?) {
                scope.launch {
                    _highlight.emit(TextRange(currentOffset, currentOffset + chunk.length))
                }
            }

            override fun onDone(utteranceId: String?) {
                currentOffset = chunk.length
                speakChunk()
            }

            override fun onError(utteranceId: String?) {
                _ttsState.value = TtsState.Error
            }
        })
    }
}