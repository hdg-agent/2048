package com.hdgagent.prisma2048

import android.graphics.Color as AndroidColor
import android.os.Bundle
import android.view.KeyEvent
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.hdgagent.prisma2048.model.Direction
import com.hdgagent.prisma2048.ui.screens.PrismaGameScreen
import com.hdgagent.prisma2048.ui.theme.PrismaTheme
import com.hdgagent.prisma2048.ui.theme.PrismaThemes
import com.hdgagent.prisma2048.viewmodel.GameViewModel

class MainActivity : ComponentActivity() {

    private val gameViewModel: GameViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT)
        )

        setContent {
            val uiState by gameViewModel.uiState.collectAsStateWithLifecycle()
            val activeThemeId = uiState.settings.themeId
            val isDarkTheme = PrismaThemes.paletteFor(activeThemeId).isDark

            // Keep edge-to-edge status & navigation bar contrast synchronized with active color world
            LaunchedEffect(isDarkTheme) {
                val barStyle = if (isDarkTheme) {
                    SystemBarStyle.dark(AndroidColor.TRANSPARENT)
                } else {
                    SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT)
                }
                enableEdgeToEdge(
                    statusBarStyle = barStyle,
                    navigationBarStyle = barStyle
                )
            }

            // Pause Blitz countdown when backgrounded and resume seamlessly on return
            val lifecycleOwner = LocalLifecycleOwner.current
            DisposableEffect(lifecycleOwner, gameViewModel) {
                val observer = LifecycleEventObserver { _, event ->
                    when (event) {
                        Lifecycle.Event.ON_PAUSE -> gameViewModel.pauseTimer()
                        Lifecycle.Event.ON_RESUME -> gameViewModel.resumeTimer()
                        else -> Unit
                    }
                }
                lifecycleOwner.lifecycle.addObserver(observer)
                onDispose {
                    lifecycleOwner.lifecycle.removeObserver(observer)
                }
            }

            PrismaTheme(themeId = activeThemeId) {
                PrismaGameScreen(viewModel = gameViewModel)
            }
        }
    }

    override fun onKeyDown(keyCode: Int, event: KeyEvent?): Boolean {
        val direction = when (keyCode) {
            KeyEvent.KEYCODE_DPAD_UP, KeyEvent.KEYCODE_W -> Direction.UP
            KeyEvent.KEYCODE_DPAD_DOWN, KeyEvent.KEYCODE_S -> Direction.DOWN
            KeyEvent.KEYCODE_DPAD_LEFT, KeyEvent.KEYCODE_A -> Direction.LEFT
            KeyEvent.KEYCODE_DPAD_RIGHT, KeyEvent.KEYCODE_D -> Direction.RIGHT
            else -> null
        }
        if (direction != null) {
            gameViewModel.onSwipe(direction)
            return true
        }
        return super.onKeyDown(keyCode, event)
    }
}
