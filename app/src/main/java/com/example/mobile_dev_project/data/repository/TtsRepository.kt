package com.example.mobile_dev_project.data.repository

sealed class TtsState {
    object Idle : TtsState()
    object Preparing : TtsState()
    object Playing : TtsState(chapter, offset)
    object Paused : TtsState()
    object Stopped : TtsState()
    object Error : TtsState()
}

class TtsRepository {
}