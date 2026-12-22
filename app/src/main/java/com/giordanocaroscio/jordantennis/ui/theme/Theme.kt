package com.giordanocaroscio.jordantennis.ui.theme

import android.content.Context
import androidx.compose.foundation.Canvas
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.giordanocaroscio.jordantennis.R

/** I tre campi tra cui scegliere nelle impostazioni. */
enum class CourtTheme(
    val label: String,
    val top: Color, val mid: Color, val bottom: Color,  // sfumatura dello sfondo
    val stripes: Boolean,                               // strisce del taglio (solo erba)
    val lineAlpha: Float,                               // intensità delle righe del campo
    val header: Color,                                  // intestazione
    val card: Color,                                    // card semitrasparenti
    val dialog: Color,                                  // pop-up (pieni)
    val surfaceHigh: Color,
    val line: Color,                                    // separatori
    val nav: Color,                                     // barra in basso
    val muted: Color,
    val ink: Color,                                     // testo sopra il giallo
) {
    GRASS(
        "Erba", Color(0xFF1F7A3A), Color(0xFF22843F), Color(0xFF175E2D), true, 0.42f,
        Color(0xFF155A2B), Color(0xD1082814), Color(0xFF0F3A1D), Color(0xFF1E5A33), Color(0xFF2B6B40),
        Color(0xFF0E3F1F), Color(0xFFCDE3D2), Color(0xFF0E3A1E),
    ),
    CLAY(
        "Terra rossa", Color(0xFFC9431D), Color(0xFFBF3D19), Color(0xFF962D12), false, 0.5f,
        Color(0xFFA6361A), Color(0xD13A1208), Color(0xFF4A1A0C), Color(0xFF6A2410), Color(0xFF8A3A22),
        Color(0xFF4A1708), Color(0xFFF6D6C9), Color(0xFF3A1505),
    ),
    HARD(
        "Cemento", Color(0xFF2367B3), Color(0xFF1F5FA8), Color(0xFF184C88), false, 0.45f,
        Color(0xFF194F8C), Color(0xD10B2545), Color(0xFF0F2B4D), Color(0xFF1D4A80), Color(0xFF2D5E99),
        Color(0xFF0C2647), Color(0xFFCFE0F2), Color(0xFF0B2A4A),
    ),
}

/** Tema scelto: cambiarlo aggiorna subito tutta l'app. */
object ThemeState {
    val current = mutableStateOf(CourtTheme.GRASS)

    fun load(context: Context) {
        val name = context.getSharedPreferences("settings", Context.MODE_PRIVATE).getString("court_theme", null)
        current.value = CourtTheme.entries.firstOrNull { it.name == name } ?: CourtTheme.GRASS
    }

    fun set(context: Context, t: CourtTheme) {
        current.value = t
        context.getSharedPreferences("settings", Context.MODE_PRIVATE).edit().putString("court_theme", t.name).apply()
    }
}

private val t get() = ThemeState.current.value

// Colori dell'app: seguono il tema scelto
val Bg: Color get() = t.header
val CardDark: Color get() = t.card
val SurfaceHigh: Color get() = t.surfaceHigh
val Line: Color get() = t.line
val NavDark: Color get() = t.nav
val Muted: Color get() = t.muted
val BallInk: Color get() = t.ink
val Ball = Color(0xFFDDF23E)          // giallo pallina: accento in tutti i temi
val TextMain = Color(0xFFFFFFFF)
val BorderSoft = Color(0x66FFFFFF)
val FillSoft = Color(0x26FFFFFF)
val Flame = Color(0xFFFF7A45)
val Up = Color(0xFFA8F0B4)
val Down = Color(0xFFFFB3A0)
val LiveRed = Color(0xFFFF4D3D)
val Pink = Ball
val PinkInk: Color get() = BallInk
val Sky = Ball
val SkyInk: Color get() = BallInk
val WhatsGreen = Ball

/** Le sezioni dell'app (lo sfondo dipende dal tema scelto, non dalla sezione). */
enum class Court { CLAY, HARD, GRASS }

/** Inter: carattere moderno usato in tutta l'app (licenza SIL OFL, vedi LICENZA-FONT-INTER.txt). */
val Inter = FontFamily(
    Font(R.font.inter_regular, FontWeight.Normal),
    Font(R.font.inter_medium, FontWeight.Medium),
    Font(R.font.inter_semibold, FontWeight.SemiBold),
    Font(R.font.inter_bold, FontWeight.Bold),
)

private val typography = Typography().let { t ->
    Typography(
        displayLarge = t.displayLarge.copy(fontFamily = Inter),
        displayMedium = t.displayMedium.copy(fontFamily = Inter),
        displaySmall = t.displaySmall.copy(fontFamily = Inter),
        headlineLarge = t.headlineLarge.copy(fontFamily = Inter),
        headlineMedium = t.headlineMedium.copy(fontFamily = Inter),
        headlineSmall = t.headlineSmall.copy(fontFamily = Inter, fontWeight = FontWeight.SemiBold),
        titleLarge = t.titleLarge.copy(fontFamily = Inter, fontWeight = FontWeight.SemiBold),
        titleMedium = t.titleMedium.copy(fontFamily = Inter),
        titleSmall = t.titleSmall.copy(fontFamily = Inter),
        bodyLarge = t.bodyLarge.copy(fontFamily = Inter),
        bodyMedium = t.bodyMedium.copy(fontFamily = Inter),
        bodySmall = t.bodySmall.copy(fontFamily = Inter),
        labelLarge = t.labelLarge.copy(fontFamily = Inter, fontWeight = FontWeight.SemiBold),
        labelMedium = t.labelMedium.copy(fontFamily = Inter),
        labelSmall = t.labelSmall.copy(fontFamily = Inter),
    )
}

@Composable
fun TennisTheme(content: @Composable () -> Unit) {
    val c = ThemeState.current.value
    val scheme = darkColorScheme(
        primary = Ball,
        onPrimary = c.ink,
        secondary = Ball,
        onSecondary = c.ink,
        background = c.header,
        onBackground = TextMain,
        surface = c.dialog,
        surfaceVariant = c.surfaceHigh,
        onSurface = TextMain,
        onSurfaceVariant = c.muted,
        surfaceContainerHigh = c.dialog,
        surfaceContainerHighest = c.surfaceHigh,
        outline = BorderSoft,
        error = Down,
    )
    MaterialTheme(colorScheme = scheme, typography = typography, content = content)
}

/** Sfondo di tutte le schermate: il campo del tema scelto visto dall'alto, con le sue righe. */
@Composable
@Suppress("UNUSED_PARAMETER")
fun CourtBackground(court: Court, modifier: Modifier = Modifier) {
    val c = ThemeState.current.value
    Canvas(modifier) {
        drawRect(Brush.verticalGradient(listOf(c.top, c.mid, c.bottom)))
        val w = size.width
        val h = size.height
        if (c.stripes) { // strisce del taglio dell'erba
            val band = h / 10
            var y = 0f
            var i = 0
            while (y < h) {
                if (i % 2 == 0) drawRect(Color(0x0DFFFFFF), Offset(0f, y), Size(w, band))
                y += band; i++
            }
        }
        // Campo in proporzione reale (23,77 x 10,97 m), centrato
        val cw = w * 0.86f
        val ch = minOf(cw * 23.77f / 10.97f, h * 0.92f)
        val left = (w - cw) / 2
        val top = (h - ch) / 2
        val line = Color.White.copy(alpha = c.lineAlpha)
        val sw = 2.dp.toPx()
        fun l(x1: Float, y1: Float, x2: Float, y2: Float, width: Float = sw) =
            drawLine(line, Offset(left + x1 * cw, top + y1 * ch), Offset(left + x2 * cw, top + y2 * ch), strokeWidth = width)
        val single = 1.37f / 10.97f
        val service = (11.885f - 6.40f) / 23.77f
        l(0f, 0f, 1f, 0f); l(0f, 1f, 1f, 1f)
        l(0f, 0f, 0f, 1f); l(1f, 0f, 1f, 1f)
        l(single, 0f, single, 1f); l(1 - single, 0f, 1 - single, 1f)
        l(single, service, 1 - single, service)
        l(single, 1 - service, 1 - single, 1 - service)
        l(0.5f, service, 0.5f, 1 - service)
        l(0.5f, 0f, 0.5f, 0.012f); l(0.5f, 1f, 0.5f, 0.988f)
        drawLine(Color.White.copy(alpha = minOf(1f, c.lineAlpha + 0.15f)),
            Offset(left - 0.03f * cw, top + 0.5f * ch), Offset(left + 1.03f * cw, top + 0.5f * ch), strokeWidth = sw * 2f)
    }
}
