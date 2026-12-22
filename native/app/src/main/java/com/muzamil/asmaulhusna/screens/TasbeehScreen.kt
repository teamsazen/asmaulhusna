package com.muzamil.asmaulhusna.screens

import android.os.Build
import android.view.HapticFeedbackConstants
import android.view.View
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.AbsoluteAlignment
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.muzamil.asmaulhusna.Analytics
import com.muzamil.asmaulhusna.LocalNavigator
import com.muzamil.asmaulhusna.StatusBarIcons
import com.muzamil.asmaulhusna.data.DivineName
import com.muzamil.asmaulhusna.data.Settings
import com.muzamil.asmaulhusna.ui.AppMotion
import com.muzamil.asmaulhusna.ui.CircleButton
import com.muzamil.asmaulhusna.ui.FitTxt
import com.muzamil.asmaulhusna.ui.Glyph
import com.muzamil.asmaulhusna.ui.Palette
import com.muzamil.asmaulhusna.ui.SegmentedControl
import com.muzamil.asmaulhusna.ui.Swap
import com.muzamil.asmaulhusna.ui.Txt
import com.muzamil.asmaulhusna.ui.arabicStyle
import com.muzamil.asmaulhusna.ui.glow
import com.muzamil.asmaulhusna.ui.palette
import com.muzamil.asmaulhusna.ui.r
import com.muzamil.asmaulhusna.ui.rs
import com.muzamil.asmaulhusna.ui.style
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.min
import kotlin.math.sin

/** Bead size and the gap on the string between the beads still to count and the counted ones. */
private val BEAD = 34.dp
private const val GAP = 1.7f

/** A bead slides like it is pulled with a thumb: quick start, soft landing. */
private val Slide = CubicBezierEasing(0.3f, 0f, 0.15f, 1f)

/**
 * Tasbeeh for one Name, as a string of prayer beads: swipe down (or tap) and the next
 * bead slides across the gap and lands with a click, one bead per swipe. Every 33rd (99th, 100th) bead is
 * the darker marker bead, and a round ends with a firmer haptic. Without a target the
 * beads just keep going. Every count adds to the Name's lifetime total.
 */
@Composable
fun TasbeehScreen(name: DivineName) {
    val p = palette
    val nav = LocalNavigator.current
    val view = LocalView.current
    val scope = rememberCoroutineScope()
    var count by rememberSaveable { mutableIntStateOf(0) }
    var rounds by rememberSaveable { mutableIntStateOf(0) }
    val target = Settings.tasbeehTarget
    // 0..1: how far the next bead has travelled from the top group to the bottom one.
    var shift by remember { mutableFloatStateOf(0f) }
    var sliding by remember { mutableStateOf(false) }
    var job by remember { mutableStateOf<Job?>(null) }
    val pulse = remember { Animatable(0f) }
    val travel = with(LocalDensity.current) { (BEAD * (1 + GAP)).toPx() }
    val progress by animateFloatAsState(
        if (target == 0) 0f else count / target.toFloat(), tween(AppMotion.FAST, easing = AppMotion.easeOut), label = "progress",
    )

    // The bead has landed: count it.
    fun land() {
        shift = 0f
        sliding = false
        val goal = Settings.tasbeehTarget
        if (goal != 0 && count >= goal) { count = 0; rounds++ }
        count++
        Settings.addTasbeeh(name.number)
        if (goal != 0 && count == goal) {
            BeadHaptics.round(view)
            Analytics.log("tasbeeh_round", "number" to name.number, "target" to goal)
            scope.launch { pulse.snapTo(1f); pulse.animateTo(0f, tween(1000, easing = AppMotion.easeOut)) }
        } else {
            BeadHaptics.bead(view)
        }
    }

    // Send the next bead down (a tap, or a swipe let go past the middle).
    fun slide() {
        if (sliding) { job?.cancel(); land() }
        sliding = true
        val from = shift
        job = scope.launch {
            animate(from, 1f, animationSpec = tween((260 * (1 - from)).toInt().coerceAtLeast(90), easing = Slide)) { v, _ -> shift = v }
            if (sliding) land()
        }
    }

    fun settleBack() {
        val from = shift
        job = scope.launch { animate(from, 0f, animationSpec = tween(180, easing = AppMotion.easeOut)) { v, _ -> shift = v } }
    }

    StatusBarIcons(lightIcons = p.dark)

    Column(Modifier.fillMaxSize().background(p.hero).statusBarsPadding().navigationBarsPadding()) {
        Row(Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            CircleButton(Glyph.Back, "Back", onHero = true) { nav.pop() }
            Txt("Tasbeeh", style(16.sp, p.onHero, FontWeight.Bold, align = TextAlign.Center), Modifier.weight(1f))
            CircleButton(Glyph.Reset, "Start again", onHero = true) {
                job?.cancel(); sliding = false; shift = 0f
                count = 0; rounds = 0
                view.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
            }
        }

        Column(Modifier.fillMaxWidth().padding(top = r(10f)), horizontalAlignment = Alignment.CenterHorizontally) {
            FitTxt(name.arabic, arabicStyle(rs(40f) * Settings.arabicScale, p.accent), Modifier.padding(horizontal = 24.dp))
            Txt(name.transliteration, style(rs(20f), p.onHero, FontWeight.Bold, letterSpacing = (-.4).sp))
            Txt(name.english, style(rs(14f), p.heroMuted))
        }

        // The beads, with the count beside the gap.
        Box(
            Modifier.weight(1f).fillMaxWidth()
                .pointerInput(Unit) { detectTapGestures(onTap = { slide() }) }
                .pointerInput(Unit) {
                    // One bead per swipe, as with real beads: it follows the thumb, lands at the
                    // end of the gap, and the rest of that swipe does nothing.
                    var landed = false
                    detectVerticalDragGestures(
                        onDragStart = { landed = false; if (sliding) { job?.cancel(); land() } else job?.cancel() },
                        onDragEnd = { if (!landed) { if (shift > .35f) slide() else settleBack() } },
                        onDragCancel = { if (!landed) settleBack() },
                    ) { change, dy ->
                        change.consume()
                        if (landed) return@detectVerticalDragGestures
                        val s = shift + dy / travel
                        if (s >= 1f) { landed = true; land() } else shift = s.coerceAtLeast(0f)
                    }
                }
                .semantics(mergeDescendants = true) {
                    role = Role.Button
                    contentDescription = "Tasbeeh beads. Count $count${if (target != 0) " of $target" else ""}"
                    onClick("Count") { slide(); true }
                },
        ) {
            Canvas(Modifier.fillMaxSize().glow(p.accent, .08f + .22f * pulse.value)) {
                drawBeads(p, shift, count, target)
            }
            Box(Modifier.align(AbsoluteAlignment.CenterLeft).fillMaxWidth(.62f), contentAlignment = Alignment.Center) {
                CountDial(count, target, rounds, progress)
            }
        }

        Column(Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, bottom = 14.dp)) {
            SegmentedControl(
                listOf(33, 99, 100, 0), target, { Settings.setTasbeehTarget(it); if (it != 0 && count >= it) { count = 0 } },
                height = 46.dp, background = p.onHero.copy(alpha = .07f), thumb = if (p.dark) p.onHero.copy(alpha = .14f) else p.surface,
            ) { t, selected ->
                Txt(if (t == 0) "∞" else "$t", style(15.sp, if (selected) p.onHero else p.heroMuted, if (selected) FontWeight.Bold else FontWeight.Medium))
            }
            Spacer(Modifier.height(12.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                Txt(
                    "Total for ${name.transliteration}: ${"%,d".format(Settings.tasbeeh[name.number] ?: 0)}",
                    style(13.sp, p.heroMuted).copy(fontFeatureSettings = "tnum"),
                )
            }
        }
    }
}

/** Keep the count centred in its own space, clear of the moving beads. */
@Composable
private fun CountDial(count: Int, target: Int, rounds: Int, progress: Float) {
    val p = palette
    Box(
        Modifier.widthIn(max = 240.dp).fillMaxWidth(.76f).aspectRatio(1f),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val stroke = Stroke(4.dp.toPx(), cap = StrokeCap.Round)
            drawCircle(p.onHero.copy(alpha = .12f), style = stroke)
            if (target > 0 && progress > 0f) {
                drawArc(p.teal, -90f, 360f * progress.coerceIn(0f, 1f), useCenter = false, style = stroke)
            }
        }
        Column(Modifier.fillMaxWidth(.8f), horizontalAlignment = Alignment.CenterHorizontally) {
            Swap(count) {
                FitTxt(
                    "$it",
                    style(rs(56f), p.onHero, FontWeight.Bold, letterSpacing = (-1.5).sp, align = TextAlign.Center)
                        .copy(fontFeatureSettings = "tnum"),
                    Modifier.fillMaxWidth(),
                )
            }
            val label = when {
                count == 0 && rounds == 0 -> "Swipe down\nor tap"
                target == 0 -> "No target"
                count >= target -> "Complete"
                else -> "of $target"
            }
            Txt(label, style(14.sp, p.heroMuted, FontWeight.Medium, lineHeight = 18.sp, align = TextAlign.Center))
            if (rounds > 0) {
                FitTxt("Round ${rounds + 1}", style(12.5.sp, p.accent, FontWeight.Bold, letterSpacing = .6.sp))
            }
        }
    }
}

/**
 * The string hangs in a gentle bow on the right; beads still to count sit touching above
 * the gap, counted ones below it. [shift] moves the next bead across the gap while both
 * groups move down one bead, so at 1 the picture is the same as at 0 with one more counted.
 */
private fun DrawScope.drawBeads(p: Palette, shift: Float, count: Int, target: Int) {
    val d = BEAD.toPx()
    val r = d / 2
    val h = size.height
    val cx = size.width * .76f
    val bow = 26.dp.toPx()
    fun x(y: Float) = cx - bow * sin(PI * (y / h)).toFloat()
    val fade = 64.dp.toPx()

    val string = Path().apply {
        moveTo(x(0f), 0f)
        var y = 0f
        while (y < h) { y = min(h, y + 6f); lineTo(x(y), y) }
    }
    drawPath(string, p.onHero.copy(alpha = .22f), style = Stroke(1.6.dp.toPx()))

    val middle = h * .5f
    val top0 = middle - d * GAP / 2 - r
    val bottom0 = middle + d * GAP / 2 + r
    fun marker(k: Int) = target != 0 && Math.floorMod(k, target) == 0

    val beads = mutableListOf<Pair<Float, Boolean>>()
    var i = 1
    while (true) { val y = top0 - (i - shift) * d; if (y < -d) break; beads += y to marker(count + 1 + i); i++ }
    var j = 0
    while (true) { val y = bottom0 + (j + shift) * d; if (y > h + d) break; beads += y to marker(count - j); j++ }
    // Plain beads first so the larger marker beads sit on top; the moving bead last of all.
    for ((y, m) in beads.sortedBy { it.second }) bead(p, Offset(x(y), y), r, m, edgeAlpha(y, h, fade))
    val y = top0 + shift * d * (1 + GAP)
    bead(p, Offset(x(y), y), r, marker(count + 1), edgeAlpha(y, h, fade), lifted = sin(PI * shift).toFloat())
}

private fun edgeAlpha(y: Float, h: Float, fade: Float) = min(y / fade, (h - y) / fade).coerceIn(0f, 1f)

/** One polished bead: soft cast shadow, a lit sphere, and a small highlight. */
private fun DrawScope.bead(p: Palette, c: Offset, r: Float, marker: Boolean, alpha: Float, lifted: Float = 0f) {
    if (alpha <= 0f) return
    val size = r * (if (marker) 1.1f else .96f) * (1 + .05f * lifted)
    val base = if (marker) p.gold else p.teal
    val light = lerp(base, Color.White, if (p.dark) .5f else .42f)
    val dark = lerp(base, Color.Black, if (p.dark) .5f else .38f)
    drawCircle(p.shadow.copy(alpha = (if (p.dark) .55f else .35f) * alpha), size * (1 + .06f * lifted), c + Offset(size * (.12f + .1f * lifted), size * (.22f + .16f * lifted)))
    drawCircle(
        Brush.radialGradient(0f to light, .5f to base, 1f to dark, center = c + Offset(-size * .36f, -size * .42f), radius = size * 1.55f),
        size, c, alpha = alpha,
    )
    drawCircle(Color.White.copy(alpha = .38f * alpha), size * .16f, c + Offset(-size * .4f, -size * .44f))
    if (marker) drawCircle(p.gold.copy(alpha = .9f * alpha), size * .98f, c, style = Stroke(1.4.dp.toPx()))
}

/** A crisp click as a bead lands; a firmer one when a round is complete. */
private object BeadHaptics {
    fun bead(view: View) {
        view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
    }

    fun round(view: View) {
        view.performHapticFeedback(if (Build.VERSION.SDK_INT >= 30) HapticFeedbackConstants.CONFIRM else HapticFeedbackConstants.LONG_PRESS)
    }
}
