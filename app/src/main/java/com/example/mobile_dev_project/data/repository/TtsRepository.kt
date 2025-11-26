package com.example.mobile_dev_project.data.repository

import android.content.Context
import android.speech.tts.TextToSpeech
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

sealed class TtsState {
    object Idle : TtsState()
    object Preparing : TtsState()
    object Playing : TtsState(chapter, offset)
    object Paused : TtsState()
    object Stopped : TtsState()
    object Error : TtsState()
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
}