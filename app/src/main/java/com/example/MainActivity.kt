package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.ViewModelProvider
import com.example.audio.PinyinAudioEngine
import com.example.data.PinyinRepository
import com.example.data.local.AppDatabase
import com.example.data.local.UserPreferencesRepository
import com.example.ui.PinyinApp
import com.example.ui.PinyinViewModel
import com.example.ui.theme.PinyinGardenTheme

class MainActivity : ComponentActivity() {

    private lateinit var audioEngine: PinyinAudioEngine

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val db = AppDatabase.getInstance(applicationContext)
        val prefsRepo = UserPreferencesRepository(applicationContext)
        val repository = PinyinRepository(db.pinyinDao(), prefsRepo)
        audioEngine = PinyinAudioEngine(applicationContext)

        val viewModel = ViewModelProvider(
            this,
            PinyinViewModel.Factory(repository, audioEngine)
        )[PinyinViewModel::class.java]

        setContent {
            PinyinGardenTheme {
                PinyinApp(viewModel = viewModel)
            }
        }
    }

    override fun onDestroy() {
        if (::audioEngine.isInitialized) {
            audioEngine.release()
        }
        super.onDestroy()
    }
}
