package com.muzamil.asmaulhusna

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.Typeface
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.core.content.res.ResourcesCompat
import com.muzamil.asmaulhusna.data.DivineName
import com.muzamil.asmaulhusna.ui.Palette
import com.muzamil.asmaulhusna.ui.drawTulip

/** A 4:5 picture rendered off screen for the Android share sheet. */
object NameImage {
    const val WIDTH = 1080
    const val HEIGHT = 1350

    fun draw(context: Context, name: DivineName, p: Palette): Bitmap {
        val bitmap = Bitmap.createBitmap(WIDTH, HEIGHT, Bitmap.Config.ARGB_8888)
        val c = Canvas(bitmap)
        val fonts = Fonts(context)
        val w = WIDTH.toFloat()

        c.drawColor(p.background.toArgb())
        CanvasDrawScope().draw(
            Density(1f), LayoutDirection.Ltr, androidx.compose.ui.graphics.Canvas(c), Size(w, HEIGHT.toFloat()),
        ) {
            // Use the same flowers as the daily reading, framing the Arabic.
            for (right in listOf(false, true)) {
                translate(if (right) w else 0f, 205f) {
                    scale(if (right) -3.6f else 3.6f, 3.6f, pivot = Offset.Zero) { drawTulip(p) }
                }
            }
            val centre = Offset(w / 2, 724f)
            val rule = p.teal.copy(alpha = .65f)
            drawLine(rule, centre - Offset(128f, 0f), centre - Offset(28f, 0f), 2f)
            drawLine(rule, centre + Offset(28f, 0f), centre + Offset(128f, 0f), 2f)
            rotate(45f, centre) { drawRect(p.gold, centre - Offset(10f, 10f), Size(20f, 20f)) }
        }

        c.drawText("99 Names", 72f, 114f, text(fonts.bold, 40f, p.title, Paint.Align.LEFT))
        c.drawText("Asma'ul Husna", 72f, 156f, text(fonts.regular, 30f, p.teal, Paint.Align.LEFT))
        c.drawText("${name.number} of 99", w - 72f, 136f, text(fonts.semibold, 32f, p.muted, Paint.Align.RIGHT))

        val arabic = fit(text(fonts.arabic, 232f, p.accent), name.arabic, w - 400f)
        drawCentred(c, name.arabic, w / 2, 478f, arabic)
        c.drawText(name.transliteration, w / 2, 878f, fit(text(fonts.bold, 80f, p.title), name.transliteration, w - 160f))
        c.drawText(name.english, w / 2, 963f, fit(text(fonts.regular, 48f, p.muted), name.english, w - 160f))
        drawCentred(c, name.urdu, w / 2, 1092f, fit(text(fonts.urdu, 76f, p.title), name.urdu, w - 200f))
        c.drawText("asmaulhusna.teamsazen.com", w / 2, 1270f, text(fonts.semibold, 32f, p.teal))
        return bitmap
    }

    private class Fonts(val ctx: Context) {
        private fun f(id: Int) = ResourcesCompat.getFont(ctx, id) ?: Typeface.DEFAULT
        val regular = f(R.font.google_sans_regular)
        val semibold = f(R.font.google_sans_semibold)
        val bold = f(R.font.google_sans_bold)
        val arabic = f(R.font.harmattan)
        val urdu = f(R.font.nastaleeq)
    }

    private fun text(face: Typeface, size: Float, color: Color, align: Paint.Align = Paint.Align.CENTER) =
        Paint(Paint.ANTI_ALIAS_FLAG or Paint.SUBPIXEL_TEXT_FLAG).apply {
            typeface = face
            textSize = size
            this.color = color.toArgb()
            textAlign = align
        }

    /** Shrinks [paint] until [s] fits in [max] pixels. */
    private fun fit(paint: Paint, s: String, max: Float) = paint.apply {
        val w = measureText(s)
        if (w > max) textSize *= max / w
    }

    /** Draws [s] with its inked outline centred on ([x], [y]). */
    private fun drawCentred(c: Canvas, s: String, x: Float, y: Float, paint: Paint) {
        val b = Rect().also { paint.getTextBounds(s, 0, s.length, it) }
        c.drawText(s, x, y - b.exactCenterY(), paint)
    }
}
