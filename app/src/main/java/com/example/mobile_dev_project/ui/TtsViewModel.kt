package com.example.mobile_dev_project.ui

import android.util.Log
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mobile_dev_project.data.repository.TtsRepository
import com.example.mobile_dev_project.data.repository.TtsState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

private const val TAG = "TtsViewModel"

/**
 * ViewModel that handles all the text-to-speech for reading chapters.
 * Basically the middleman between the UI and the TTS repository.
 */
@HiltViewModel
open class TtsViewModel @Inject constructor(
    private val repository: TtsRepository
) : ViewModel() {
    /** Controls whether the TTS settings menu is open or not */
    var ttsMenuExpanded = mutableStateOf(false)

    /** How fast we're talking (1.0 is normal speed) */
    var rateSlider = mutableFloatStateOf(1.0f)

    /** How high or low the voice sounds (1.0 is normal pitch) */
    var pitchSlider = mutableFloatStateOf(1.0f)

    /** Color representing the current state of the tts*/
    var ttsColor = mutableStateOf(Color(0xFF93000A))
    /**
     * Starts reading a chapter out loud! If we were paused, just picks up at the start of the sentence.
     * Otherwise starts fresh from the beginning of the chapter.
     *
     * @param chapterIndex Which chapter number we're reading
     * @param html The actual chapter content to read
     */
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
        ttsColor.value = Color(0xFF84D6C3)

    }

    /** Hit the pause button, remember where we stopped */
    fun pause() {
        repository.pause()
        ttsColor.value = Color(0xFFFFB182)
    }

    /** Complete stop! Resets everything back to the beginning of chapter */
    fun stop() {
        repository.stop()
        ttsColor.value = Color(0xFF93000A)
    }

    /**
     * Changes how fast the narrator speaks.
     * @param rate Speed multiplier, higher = faster, lower = slower
     */
    fun updateRate(rate: Float) {
        rateSlider.floatValue = rate
        repository.setRate(rate)
    }

    /**
     * Adjusts the voice pitch.
     * @param pitch Pitch multiplier, higher = squeakier, lower = deeper
     */
    fun updatePitch(pitch: Float) {
        pitchSlider.floatValue = pitch
        repository.setPitch(pitch)
    }
}