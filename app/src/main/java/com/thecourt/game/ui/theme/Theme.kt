package com.thecourt.game.ui.theme

import android.content.Context
import android.os.Build
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.thecourt.game.data.repository.GameSettings

private val DarkScheme = darkColorScheme(
    primary = CourtGold,
    onPrimary = CourtBlack,
    secondary = CourtGoldDark,
    background = CourtBlack,
    surface = CourtPanel,
    onSurface = Color(0xFFF4F1E8),
    error = CourtRed
)

private val LightScheme = lightColorScheme(
    primary = CourtGoldDark,
    onPrimary = Color.White,
    secondary = CourtGold,
    background = Color(0xFFFAF8F1),
    surface = CourtPanelLight,
    onSurface = CourtInk,
    error = CourtRed
)

@Composable
fun TheCourtTheme(
    settings: GameSettings,
    context: Context,
    content: @Composable () -> Unit
) {
    val dark = settings.darkMode
    val scheme = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && settings.materialYou) {
        if (dark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
    } else {
        if (dark) DarkScheme else LightScheme
    }
    MaterialTheme(
        colorScheme = scheme,
        typography = CourtTypography,
        content = content
    )
}
