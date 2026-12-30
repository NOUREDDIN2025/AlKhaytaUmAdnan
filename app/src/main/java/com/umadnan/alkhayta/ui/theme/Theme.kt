package com.umadnan.alkhayta.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val EmeraldDeep = Color(0xFF134E4A)
val EmeraldMedium = Color(0xFF0F766E)
val GoldChampagne = Color(0xFFC69C6D)
val GoldSoft = Color(0xFFF3E8D8)
val CreamBg = Color(0xFFFAF7F2)
val CardSurface = Color(0xFFFFFFFF)
val TextPrimary = Color(0xFF1F2933)
val TextSecondary = Color(0xFF52606D)
val DangerRed = Color(0xFFB42318)
val SuccessGreen = Color(0xFF067647)

private val LuxuryColors = lightColorScheme(
    primary = EmeraldDeep,
    onPrimary = Color.White,
    primaryContainer = EmeraldMedium,
    secondary = GoldChampagne,
    onSecondary = Color(0xFF2B2118),
    secondaryContainer = GoldSoft,
    background = CreamBg,
    onBackground = TextPrimary,
    surface = CardSurface,
    onSurface = TextPrimary,
    error = DangerRed
)

@Composable
fun AlKhaytaTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LuxuryColors,
        content = content
    )
}
