package com.example.mobile_dev_project.data.repository

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.runBlocking
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.Assert.assertEquals

@RunWith(AndroidJUnit4::class)
class TtsRepositoryTest {
    private lateinit var repo : TtsRepository
    private lateinit var html: String
    @Before
    fun setup(){
        val context = ApplicationProvider.getApplicationContext<Context>()
        repo = TtsRepository(context, CoroutineScope(SupervisorJob()))
        html = getHtml()
    }
    private fun getHtml(): String{
        return "<p> This is a default text </p> <p> This is a default text </p>"
    }

    @Test
    fun setPitchTest(){
        repo.setPitch(0.3f)
        assertEquals(0.3f, repo.pitchValue.value)
    }
    @Test
    fun setRateTest(){
        repo.setRate(0.3f)
        assertEquals(0.3f, repo.speechRate.value)
    }
    @Test
    fun stopTest(){
        repo.stop()
        assertEquals(TtsState.Stopped, repo.ttsState.value)
    }
    @Test
    fun pauseTest(){
        repo.pause()
        assertEquals(TtsState.Paused, repo.ttsState.value)
    }

    @Test
    fun prepareChapterTest() = runBlocking{
        repo.prepareChapter(1, html)
        assertEquals(1, repo.currentChapter)
        assertEquals("This is a default text This is a default text", repo.chapterText)
    }

    @Test
    fun seekToTest() = runBlocking{
        repo.prepareChapter(1, html)
        repo.seekTo(2)
        assertEquals(2, repo.currentOffset)
        repo.seekTo(999)
        assertEquals(repo.chapterText.length, repo.currentOffset)
    }
}