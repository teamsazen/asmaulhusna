package com.muzamil.asmaulhusna.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.muzamil.asmaulhusna.Analytics
import com.muzamil.asmaulhusna.LocalNavigator
import com.muzamil.asmaulhusna.StatusBarIcons
import com.muzamil.asmaulhusna.data.Settings
import com.muzamil.asmaulhusna.data.names
import com.muzamil.asmaulhusna.ui.AppIcon
import com.muzamil.asmaulhusna.ui.AppMotion
import com.muzamil.asmaulhusna.ui.Card
import com.muzamil.asmaulhusna.ui.CircleButton
import com.muzamil.asmaulhusna.ui.CornerTulips
import com.muzamil.asmaulhusna.ui.FitTxt
import com.muzamil.asmaulhusna.ui.Glyph
import com.muzamil.asmaulhusna.ui.NumberRing
import com.muzamil.asmaulhusna.ui.PillButton
import com.muzamil.asmaulhusna.ui.Reveal
import com.muzamil.asmaulhusna.ui.Swap
import com.muzamil.asmaulhusna.ui.Txt
import com.muzamil.asmaulhusna.ui.arabicStyle
import com.muzamil.asmaulhusna.ui.glow
import com.muzamil.asmaulhusna.ui.palette
import com.muzamil.asmaulhusna.ui.r
import com.muzamil.asmaulhusna.ui.rs
import com.muzamil.asmaulhusna.ui.style
import com.muzamil.asmaulhusna.ui.urduStyle

/**
 * Memorise the 99 Names with flashcards: the Arabic on the front, its transliteration
 * and meanings on the back (tap to turn). "I know it" marks the Name as learned;
 * "Still learning" sends it to the back of the pile. Names not yet learned come first,
 * in order; once all 99 are learned the pile is every Name, for review.
 */
@Composable
fun MemoriseScreen() {
    val p = palette
    val nav = LocalNavigator.current
    val haptics = LocalHapticFeedback.current
    // The pile, as Name numbers; saved across rotation.
    var pile by rememberSaveable { mutableStateOf(startPile()) }
    var turned by rememberSaveable { mutableStateOf(false) }
    var seen by rememberSaveable { mutableIntStateOf(0) }
    val learned = Settings.learned.size
    val current = pile.firstOrNull()?.let { names[it - 1] }

    fun next(known: Boolean) {
        val n = current ?: return
        haptics.performHapticFeedback(if (known) HapticFeedbackType.Confirm else HapticFeedbackType.VirtualKey)
        if (known && n.number !in Settings.learned) Analytics.log("memorise_learned", "number" to n.number)
        Settings.setLearned(n.number, known)
        pile = if (known) pile.drop(1) else pile.drop(1) + n.number
        turned = false
        seen++
    }

    StatusBarIcons(lightIcons = p.dark)

    Column(Modifier.fillMaxSize().background(p.background).statusBarsPadding().navigationBarsPadding()) {
        Row(Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            CircleButton(Glyph.Back, "Back") { nav.pop() }
            Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                Txt("Memorise", style(16.sp, p.title, FontWeight.Bold))
                Swap(learned) {
                    Txt("$it of 99 learned", style(12.5.sp, p.muted).copy(fontFeatureSettings = "tnum"))
                }
            }
            CircleButton(Glyph.Reset, "Start again") {
                Settings.resetLearned()
                pile = startPile(); turned = false
                Analytics.log("memorise_reset")
            }
        }
        LearnedBar(learned, Modifier.padding(start = 24.dp, end = 24.dp, top = 12.dp))

        Box(Modifier.weight(1f).fillMaxWidth().padding(horizontal = r(16f), vertical = r(16f)), contentAlignment = Alignment.Center) {
            if (current == null) {
                AllLearned { pile = names.map { it.number }; turned = false }
            } else {
                Swap(seen) {
                    FlashCard(current.number, turned) { turned = !turned; haptics.performHapticFeedback(HapticFeedbackType.VirtualKey) }
                }
            }
        }

        if (current != null) Row(
            Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, bottom = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            PillButton("Still learning", { next(false) }, Modifier.weight(1f), glyph = Glyph.Reset)
            PillButton("I know it", { next(true) }, Modifier.weight(1f), filled = true)
        }
    }
}

/** The Names not learned yet, in order (empty once all 99 are learned). */
private fun startPile(): List<Int> = names.map { it.number }.filter { it !in Settings.learned }

@Composable
private fun LearnedBar(learned: Int, modifier: Modifier) {
    val p = palette
    val frac by animateFloatAsState(learned / 99f, tween(AppMotion.PAGE, easing = AppMotion.easeOut), label = "learned")
    Box(modifier.fillMaxWidth().height(4.dp).clip(RoundedCornerShape(50)).background(p.surfaceRaised)) {
        Box(Modifier.fillMaxHeight().fillMaxWidth(frac).clip(RoundedCornerShape(50)).background(p.accent))
    }
}

/** One card that turns over: Arabic on the front, the meanings on the back. */
@Composable
private fun FlashCard(number: Int, turned: Boolean, onTap: () -> Unit) {
    val p = palette
    val n = names[number - 1]
    val angle by animateFloatAsState(if (turned) 180f else 0f, tween(AppMotion.PAGE, easing = AppMotion.drawer), label = "turn")
    val back = angle > 90f
    Card(
        Modifier.fillMaxWidth().fillMaxHeight().graphicsLayer {
            rotationY = if (back) angle - 180f else angle
            cameraDistance = 14 * density
        },
        color = p.surface,
        onClick = onTap,
    ) {
        CornerTulips()
        Column(
            Modifier.fillMaxSize().padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                NumberRing(n.number, 32.dp, p.teal)
                if (n.number in Settings.learned) {
                    Txt("LEARNED", style(11.sp, p.accent, FontWeight.Bold, letterSpacing = 1.2.sp), Modifier.align(Alignment.CenterEnd))
                }
            }
            Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                if (!back) {
                    Box(contentAlignment = Alignment.Center) {
                        Box(Modifier.size(r(230f)).glow(p.accent, .12f))
                        FitTxt(n.arabic, arabicStyle(rs(64f) * Settings.arabicScale, p.accent), min = 24.sp)
                    }
                } else {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        FitTxt(n.arabic, arabicStyle(rs(40f) * Settings.arabicScale, p.accent), min = 20.sp)
                        Spacer(Modifier.height(r(14f)))
                        Txt(n.transliteration, style(rs(28f), p.title, FontWeight.Bold, letterSpacing = (-.8).sp, align = TextAlign.Center))
                        Spacer(Modifier.height(4.dp))
                        Txt(n.english, style(rs(17f), p.muted, FontWeight.Medium, align = TextAlign.Center))
                        Spacer(Modifier.height(r(14f)))
                        Txt(n.urdu, urduStyle(rs(28f), p.body, lineHeight = 1.7f))
                    }
                }
            }
            Row(Modifier.padding(horizontal = 24.dp), verticalAlignment = Alignment.CenterVertically) {
                AppIcon(Glyph.Reset, p.faint, 15.dp)
                Spacer(Modifier.width(6.dp))
                Txt(if (back) "Tap to see the Arabic" else "Tap to see its meaning", style(13.sp, p.faint, FontWeight.Medium))
            }
        }
    }
}

/** Every Name is learned: a quiet celebration and a way to review them all. */
@Composable
private fun AllLearned(onReview: () -> Unit) {
    val p = palette
    Reveal {
        Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Box(Modifier.size(72.dp).clip(CircleShape).background(p.accentDeep), contentAlignment = Alignment.Center) {
                AppIcon(Glyph.Book, p.accent, 32.dp)
            }
            Spacer(Modifier.height(16.dp))
            Txt("MashaAllah, all 99 learned", style(20.sp, p.title, FontWeight.Bold, letterSpacing = (-.3).sp, align = TextAlign.Center))
            Spacer(Modifier.height(6.dp))
            Txt(
                "Keep them fresh: go through all the Names again, or start over.",
                style(14.5.sp, p.muted, lineHeight = 21.sp, align = TextAlign.Center),
            )
            Spacer(Modifier.height(20.dp))
            PillButton("Review all 99", onReview, Modifier.fillMaxWidth(), glyph = Glyph.Book, filled = true)
        }
    }
}
