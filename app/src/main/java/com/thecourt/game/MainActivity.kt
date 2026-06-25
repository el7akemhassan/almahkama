package com.thecourt.game

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.view.WindowCompat
import com.thecourt.game.ui.navigation.CourtApp
import com.thecourt.game.ui.theme.TheCourtTheme
import com.thecourt.game.ui.viewmodel.MainViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        setContent {
            val settings by viewModel.settings.collectAsState()
            val context = LocalContext.current
            TheCourtTheme(settings = settings, context = context) {
                CourtApp(viewModel = viewModel)
            }
        }
    }

    override fun onDestroy() {
        viewModel.releaseAudio()
        super.onDestroy()
    }
}
