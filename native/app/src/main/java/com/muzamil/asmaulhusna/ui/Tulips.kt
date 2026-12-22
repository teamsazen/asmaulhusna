package com.muzamil.asmaulhusna.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.AbsoluteAlignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.unit.Dp

/** A pair of simple stems keeps the centre clear for the Arabic. */
@Composable
internal fun BoxScope.Tulips(width: Dp, height: Dp) {
    Tulip(Modifier.align(AbsoluteAlignment.BottomLeft).size(width, height), mirror = false)
    Tulip(Modifier.align(AbsoluteAlignment.BottomRight).size(width, height), mirror = true)
}

@Composable
private fun Tulip(modifier: Modifier, mirror: Boolean) {
    val p = palette
    Canvas(modifier) {
        scale(size.width / 64f, size.height / 160f, pivot = Offset.Zero) {
            scale(if (mirror) -1f else 1f, 1f, pivot = Offset(32f, 80f)) { drawTulip(p) }
        }
    }
}

/** Opposite corners leave the middle of both flashcard faces clear. */
@Composable
internal fun CornerTulips() {
    val p = palette
    Canvas(Modifier.fillMaxSize()) {
        val factor = minOf(size.width * .17f / 64f, size.height * .30f / 160f)
        scale(factor, -factor, pivot = Offset.Zero) {
            translate(top = -160f) { drawTulip(p) }
        }
        translate(size.width, size.height) {
            scale(-factor, factor, pivot = Offset.Zero) {
                translate(top = -160f) { drawTulip(p) }
            }
        }
    }
}

/** The 64 × 160 stem is also used by the bitmap shared with other apps. */
internal fun DrawScope.drawTulip(p: Palette) {
    drawPath(Path().apply {
        moveTo(-4f, 164f)
        cubicTo(50f, 136f, 0f, 94f, 28f, 60f)
    }, p.teal, style = Stroke(1.6f))
    drawPath(Path().apply {
        moveTo(22f, 125f)
        cubicTo(25f, 103f, 52f, 103f, 48f, 76f)
        cubicTo(44f, 88f, 15f, 90f, 22f, 125f)
        moveTo(21f, 139f)
        cubicTo(14f, 113f, -4f, 117f, -8f, 90f)
        cubicTo(-8f, 122f, 1f, 138f, 21f, 139f)
    }, p.teal)
    drawPath(Path().apply {
        moveTo(27f, 64f)
        cubicTo(14f, 57f, 24f, 39f, 22f, 32f)
        quadraticTo(31f, 37f, 29f, 49f)
        quadraticTo(40f, 35f, 47f, 35f)
        cubicTo(35f, 45f, 45f, 61f, 27f, 64f)
    }, p.accent)
    drawPath(Path().apply {
        moveTo(31f, 41f)
        quadraticTo(30f, 26f, 44f, 16f)
        quadraticTo(40f, 32f, 31f, 41f)
    }, p.teal)
    drawCircle(p.gold, 2.5f, Offset(46f, 61f))
    drawCircle(p.gold, 2f, Offset(12f, 75f))
}
