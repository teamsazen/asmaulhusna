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
