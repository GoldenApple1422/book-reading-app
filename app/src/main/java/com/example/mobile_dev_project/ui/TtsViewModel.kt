package com.example.mobile_dev_project.ui

import android.util.Log
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mobile_dev_project.data.repository.TtsRepository
import com.example.mobile_dev_project.data.repository.TtsState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

private const val TAG = "TtsViewModel"

@HiltViewModel
open class TtsViewModel @Inject constructor(
    private val repository: TtsRepository
) : ViewModel() {
    var ttsMenuExpanded = mutableStateOf(false)
    var rateSlider = mutableFloatStateOf(1.0f)
    var pitchSlider = mutableFloatStateOf(1.0f)

    fun play(chapterIndex: Int, html: String) {
        val currentState = repository.ttsState.value
        Log.d(
            TAG,
            "play() called for chapter $chapterIndex, HTML length: ${html.length}, current state: $currentState"
        )
        if (currentState == TtsState.Paused) {
            Log.d(TAG, "TTS is paused, resuming from current position")
            viewModelScope.launch {
                repository.play()
                Log.d(TAG, "TTS play() resuming")
            }
        } else {
            Log.d(TAG, "TTS is not paused (state: $currentState), preparing chapter from start")
            viewModelScope.launch {
                repository.prepareChapter(chapterIndex, html)
                repository.play()
                Log.d(TAG, "TTS play() initiated")
            }
        }
    }

    fun pause() = repository.pause()

    fun stop() = repository.stop()

    fun updateRate(rate: Float) {
        rateSlider.floatValue = rate
        repository.setRate(rate)
    }

    fun updatePitch(pitch: Float) {
        pitchSlider.floatValue = pitch
        repository.setPitch(pitch)
    }
}