package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.audio.PinyinAudioEngine
import com.example.data.PinyinRepository
import com.example.data.local.AppDatabase
import com.example.data.local.UserPreferencesRepository
import com.example.model.QuizMode
import com.example.ui.PinyinViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @Test
    fun `read string from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("小雪学拼音", appName)
    }

    @Test
    fun `all six mini game modes generate 10 valid questions`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = AppDatabase.getInstance(context)
        val repo = PinyinRepository(db.pinyinDao(), UserPreferencesRepository(context))
        val audio = PinyinAudioEngine(context)
        val vm = PinyinViewModel(repo, audio)

        assertEquals(6, QuizMode.entries.size)
        assertEquals(10, PinyinViewModel.QUESTIONS_PER_ROUND)

        QuizMode.entries.forEach { mode ->
            val questions = vm.generateQuizQuestions(mode)
            assertEquals("Mode $mode should have 10 questions", 10, questions.size)
            questions.forEach { q ->
                assertEquals("Mode $mode question should have 4 options", 4, q.options.size)
                assertTrue("Mode $mode correctIndex out of bounds", q.correctIndex in 0 until 4)
            }
        }
        audio.release()
    }
}
