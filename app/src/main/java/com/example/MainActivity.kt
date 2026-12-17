package com.example

import android.graphics.Color as AndroidColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.audio.AmbientSoundEngine
import com.example.data.ai.SampleWellnessAiRepository
import com.example.data.local.SereneDatabase
import com.example.data.repository.SereneRepository
import com.example.ui.SereneApp
import com.example.ui.SereneViewModel
import com.example.ui.theme.SereneSpaceTheme
import com.example.ui.utils.ProvideSereneHaptics

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.auto(
                AndroidColor.TRANSPARENT,
                AndroidColor.TRANSPARENT,
            ),
            navigationBarStyle = SystemBarStyle.auto(
                AndroidColor.TRANSPARENT,
                AndroidColor.TRANSPARENT,
            ),
        )

        val appContext = applicationContext
        val viewModelFactory = SereneViewModel.provideFactory(
            repositoryProvider = {
                SereneRepository(SereneDatabase.getInstance(appContext).sereneDao())
            },
            aiRepositoryProvider = { SampleWellnessAiRepository() },
            soundEngineProvider = { AmbientSoundEngine(appContext) },
            prefsProvider = { appContext.getSharedPreferences("serenespace_prefs", MODE_PRIVATE) },
        )

        setContent {
            val sereneViewModel: SereneViewModel = viewModel(factory = viewModelFactory)
            val themeMode by sereneViewModel.themeMode.collectAsStateWithLifecycle()
            val hapticsEnabled by sereneViewModel.hapticsEnabled.collectAsStateWithLifecycle()
            SereneSpaceTheme(themeMode = themeMode) {
                ProvideSereneHaptics(enabled = hapticsEnabled) {
                    SereneApp(viewModel = sereneViewModel)
                }
            }
        }
    }
}
