package com.muzamil.asmaulhusna.ui

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.muzamil.asmaulhusna.R
import kotlin.math.min

/** The app's colour, chosen with the launcher icon (LauncherIcon.kt). */
enum class Accent { Blue, Green, Pink, Purple, Gold }

/** Screen colours, including the featured surface and its foreground colours. */
@Immutable
data class Palette(
    val dark: Boolean,
    val background: Color,
    val surface: Color,
    val surfaceRaised: Color,
    val border: Color,
    val accent: Color,
    val onAccent: Color,
    val accentDeep: Color,
    val title: Color,
    val body: Color,
    val muted: Color,
    val faint: Color,
    val shadow: Color,
    val hero: Color,
    val onHero: Color,
    val heroMuted: Color,
    val teal: Color,
    val gold: Color,
    val banner: Color,
    val onBanner: Color = Color(0xFFFFFCF5),
    val bannerGold: Color = Color(0xFFFFD587),
    /** Tasbeeh beads and progress. */
    val bead: Color = teal,
) {
    companion object {
        val Light = Palette(
            dark = false,
            surface = Color(0xFFFFFFFF),
            onAccent = Color(0xFFFFFFFF),
            background = Color(0xFFF7F4EF),
            surfaceRaised = Color(0xFFE5E9F3),
            border = Color(0xFFD8DFED),
            accent = Color(0xFF102D9C),
            accentDeep = Color(0xFFE4EEFF),
            title = Color(0xFF10204A),
            body = Color(0xFF34456A),
            muted = Color(0xFF51607A),
            faint = Color(0xFF6A7794),
            shadow = Color(0x16102D64),
            banner = Color(0xFF102D94),
            hero = Color(0xFFEDF2FC),
            onHero = Color(0xFF10204A),
            heroMuted = Color(0xFF465776),
            teal = Color(0xFF006E78),
            gold = Color(0xFFAE6A0B),
        )
        val Dark = Palette(
            dark = true,
            shadow = Color(0x00081024),
            background = Color(0xFF080F22),
            surface = Color(0xFF121F3D),
            surfaceRaised = Color(0xFF192849),
            border = Color(0xFF2B4168),
            accent = Color(0xFFA9C6FF),
            onAccent = Color(0xFF081638),
            accentDeep = Color(0xFF233965),
            title = Color(0xFFFFFAF0),
            body = Color(0xFFDAE3F8),
            muted = Color(0xFFB0C1DE),
            faint = Color(0xFF91A6CA),
            banner = Color(0xFF19368D),
            hero = Color(0xFF121F3D),
            onHero = Color(0xFFFFFCF5),
            heroMuted = Color(0xFFD3E4FF),
            teal = Color(0xFF6ADBDD),
            gold = Color(0xFFFFD083),
        )

        // The same tones turned to the other icons' colours. Leaves stay teal beside pink and
        // purple, as on the porcelain tiles.
        private val GreenLight = Light.copy(
            surfaceRaised = Color(0xFFE5EBE7),
            border = Color(0xFFD8E1DC),
            accent = Color(0xFF085C38),
            accentDeep = Color(0xFFE5F1E9),
            title = Color(0xFF0A2A1A),
            body = Color(0xFF334D3E),
            muted = Color(0xFF53655A),
            faint = Color(0xFF6A7D71),
            hero = Color(0xFFEDF4F0),
            onHero = Color(0xFF0A2A1A),
            heroMuted = Color(0xFF485D50),
            teal = Color(0xFF386E49),
            banner = Color(0xFF025332),
            bead = Color(0xFF386E49),
            shadow = Color(0x160A2A1A),
        )
        private val GreenDark = Dark.copy(
            background = Color(0xFF07130C),
            surface = Color(0xFF10261A),
            surfaceRaised = Color(0xFF182F22),
            border = Color(0xFF2D4939),
            accent = Color(0xFFA3E6BF),
            onAccent = Color(0xFF051E11),
            accentDeep = Color(0xFF234231),
            title = Color(0xFFF6FCF8),
            body = Color(0xFFDAE7DE),
            muted = Color(0xFFB2C6B9),
            faint = Color(0xFF94AC9D),
            hero = Color(0xFF10261A),
            heroMuted = Color(0xFFD6E8DD),
            teal = Color(0xFF6CC791),
            banner = Color(0xFF025332),
            bead = Color(0xFF6CC791),
        )
        private val PinkLight = Light.copy(
            surfaceRaised = Color(0xFFF0E6E9),
            border = Color(0xFFE9DBDE),
            accent = Color(0xFFAF1C5F),
            accentDeep = Color(0xFFFAE8ED),
            title = Color(0xFF3B1422),
            body = Color(0xFF5E3A45),
            muted = Color(0xFF72575F),
            faint = Color(0xFF8B6E76),
            hero = Color(0xFFF9EFF1),
            onHero = Color(0xFF3B1422),
            heroMuted = Color(0xFF6C4D56),
            banner = Color(0xFF94144F),
            bead = Color(0xFFAF1C5F),
            shadow = Color(0x163B1422),
        )
        private val PinkDark = Dark.copy(
            background = Color(0xFF1C0A10),
            surface = Color(0xFF331620),
            surfaceRaised = Color(0xFF3E1E28),
            border = Color(0xFF5B3440),
            accent = Color(0xFFFFA9C6),
            onAccent = Color(0xFF2C0C18),
            accentDeep = Color(0xFF562B39),
            title = Color(0xFFFFF9FA),
            body = Color(0xFFF2DDE2),
            muted = Color(0xFFD5B7BF),
            faint = Color(0xFFBF9AA4),
            hero = Color(0xFF331620),
            heroMuted = Color(0xFFF7DAE2),
            banner = Color(0xFF94144F),
            bead = Color(0xFFFFA9C6),
        )
        private val PurpleLight = Light.copy(
            surfaceRaised = Color(0xFFEAE7F1),
            border = Color(0xFFE1DCEB),
            accent = Color(0xFF6022A2),
            accentDeep = Color(0xFFF0EAFC),
            title = Color(0xFF2A1744),
            body = Color(0xFF4C3D65),
            muted = Color(0xFF635A76),
            faint = Color(0xFF7B7190),
            hero = Color(0xFFF3F0FA),
            onHero = Color(0xFF2A1744),
            heroMuted = Color(0xFF5B5071),
            banner = Color(0xFF531A8F),
            bead = Color(0xFF6022A2),
            shadow = Color(0x162A1744),
        )
        private val PurpleDark = Dark.copy(
            background = Color(0xFF130B1F),
            surface = Color(0xFF251939),
            surfaceRaised = Color(0xFF2F2144),
            border = Color(0xFF483862),
            accent = Color(0xFFCDB8FF),
            onAccent = Color(0xFF1E0F33),
            accentDeep = Color(0xFF422F5F),
            title = Color(0xFFFBF9FF),
            body = Color(0xFFE6DFF5),
            muted = Color(0xFFC4BADA),
            faint = Color(0xFFAA9DC5),
            hero = Color(0xFF251939),
            heroMuted = Color(0xFFE7DDFB),
            banner = Color(0xFF531A8F),
            bead = Color(0xFFCDB8FF),
        )
        private val GoldLight = Light.copy(
            surfaceRaised = Color(0xFFECE8E4),
            border = Color(0xFFE4DED7),
            accent = Color(0xFF7D5002),
            accentDeep = Color(0xFFF3ECE3),
            title = Color(0xFF312008),
            body = Color(0xFF524330),
            muted = Color(0xFF695D50),
            faint = Color(0xFF817567),
            hero = Color(0xFFF5F1EC),
            onHero = Color(0xFF312008),
            heroMuted = Color(0xFF625444),
            banner = Color(0xFF633F01),
            bead = Color(0xFF7D5002),
            shadow = Color(0x16312008),
        )
        private val GoldDark = Dark.copy(
            background = Color(0xFF160F05),
            surface = Color(0xFF2A1E0E),
            surfaceRaised = Color(0xFF342715),
            border = Color(0xFF4F3E2A),
            accent = Color(0xFFE9C58F),
            onAccent = Color(0xFF231604),
            accentDeep = Color(0xFF49371F),
            title = Color(0xFFFEFAF5),
            body = Color(0xFFEAE2D7),
            muted = Color(0xFFCABEAF),
            faint = Color(0xFFB2A290),
            hero = Color(0xFF2A1E0E),
            heroMuted = Color(0xFFEDE1D3),
            banner = Color(0xFF633F01),
            bead = Color(0xFFE9C58F),
        )

        fun of(accent: Accent, dark: Boolean): Palette = when (accent) {
            Accent.Blue -> if (dark) Dark else Light
            Accent.Green -> if (dark) GreenDark else GreenLight
            Accent.Pink -> if (dark) PinkDark else PinkLight
            Accent.Purple -> if (dark) PurpleDark else PurpleLight
            Accent.Gold -> if (dark) GoldDark else GoldLight
        }
    }
}

val LocalPalette = staticCompositionLocalOf { Palette.Light }

val palette: Palette
    @Composable @ReadOnlyComposable get() = LocalPalette.current

object AppFonts {
    val sans = FontFamily(
        Font(R.font.google_sans_regular, FontWeight.Normal),
        Font(R.font.google_sans_regular, FontWeight.Medium),
        Font(R.font.google_sans_semibold, FontWeight.SemiBold),
        Font(R.font.google_sans_bold, FontWeight.Bold),
    )
    val arabic = FontFamily(Font(R.font.harmattan))
    val urdu = FontFamily(Font(R.font.nastaleeq))
}

/** Shape lock: actions and inputs are pills, cards 24, thumbnails 16, icon squares 8. */
object AppRadius {
    val card = 24.dp
    val tile = 16.dp
    val icon = 8.dp
}

/** Strong ease-out for things entering or responding; short and interruptible. */
object AppMotion {
    val easeOut = CubicBezierEasing(0.23f, 1f, 0.32f, 1f)
    val drawer = CubicBezierEasing(0.32f, 0.72f, 0f, 1f)
    const val PRESS = 100
    const val RELEASE = 180
    const val FAST = 200
    const val PAGE = 380
}

/** Scales a design value (authored at 390×844) to the current screen. */
@Composable
@ReadOnlyComposable
fun scaleFactor(): Float {
    val c = LocalConfiguration.current
    return min(c.screenWidthDp / 390f, c.screenHeightDp / 844f).coerceIn(.82f, 1.2f)
}

@Composable @ReadOnlyComposable fun r(v: Float): Dp = (v * scaleFactor()).dp
@Composable @ReadOnlyComposable fun rs(v: Float): TextUnit = (v * scaleFactor()).sp
