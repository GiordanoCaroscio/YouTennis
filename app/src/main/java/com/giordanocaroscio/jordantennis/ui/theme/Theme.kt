package com.giordanocaroscio.jordantennis.ui.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color

// Palette "Terra": marrone terra scuro, crema, dettagli color terra rossa
val Bg = Color(0xFF1A0D07)            // sfondo
val CardDark = Color(0xFF2B1810)      // card e superfici
val SurfaceHigh = Color(0xFF3D2519)   // elemento selezionato
val Line = Color(0xFF3A2419)          // separatori
val Ball = Color(0xFFE8DCC4)          // crema: accento principale
val BallInk = Color(0xFF3B1A0E)       // testo sopra il crema
val TextMain = Color(0xFFF3EADB)
val Muted = Color(0xFFB5A08A)
val Flame = Color(0xFFC4693F)         // terra rossa: dettagli
val NavDark = Color(0xFF140A05)
val Up = Color(0xFF9CC79A)
val Down = Color(0xFFE09A86)
val LiveRed = Color(0xFFE5533D)
val Pink = Ball
val PinkInk = BallInk
val Sky = Ball
val SkyInk = BallInk
val WhatsGreen = Ball

/** Le sezioni dell'app; lo sfondo ora è lo stesso, sobrio, per tutte. */
enum class Court { CLAY, HARD, GRASS }

private val scheme = darkColorScheme(
    primary = Ball,
    onPrimary = BallInk,
    secondary = Flame,
    onSecondary = TextMain,
    background = Bg,
    onBackground = TextMain,
    surface = CardDark,
    surfaceVariant = SurfaceHigh,
    onSurface = TextMain,
    onSurfaceVariant = Muted,
    surfaceContainerHigh = CardDark,
    outline = Color(0xFF6B5444),
    error = Down,
)

@Composable
fun TennisTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = scheme, content = content)
}

@Composable
@Suppress("UNUSED_PARAMETER")
fun CourtBackground(court: Court, modifier: Modifier = Modifier) {
    Box(modifier.background(Bg))
}
