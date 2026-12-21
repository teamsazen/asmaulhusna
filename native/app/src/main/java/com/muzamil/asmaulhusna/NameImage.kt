package com.muzamil.asmaulhusna

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RadialGradient
import android.graphics.Rect
import android.graphics.Shader
import android.graphics.Typeface
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.core.content.res.ResourcesCompat
import androidx.core.graphics.ColorUtils
import com.muzamil.asmaulhusna.data.DivineName
import com.muzamil.asmaulhusna.ui.Palette

/**
 * A Name as a picture to share (WhatsApp, Instagram…): 1080 × 1350 (4:5), in the
 * colours of the app's hero for the given [Palette]. The Arabic sits in a
 * double ring, with the transliteration, English and Urdu meanings below and the
 * website at the foot. Drawn with android.graphics so it needs no screen.
 */
object NameImage {
    const val WIDTH = 1080
    const val HEIGHT = 1350

    fun draw(context: Context, name: DivineName, p: Palette): Bitmap {
        val bitmap = Bitmap.createBitmap(WIDTH, HEIGHT, Bitmap.Config.ARGB_8888)
        val c = Canvas(bitmap)
        val fonts = Fonts(context)
        val w = WIDTH.toFloat()

        // Background: the hero colour, brighter toward the Arabic.
        c.drawRect(0f, 0f, w, HEIGHT.toFloat(), Paint().apply {
            shader = RadialGradient(
                w / 2, 560f, 1050f,
                intArrayOf(shade(p.hero, .06f), p.hero.toArgb(), shade(p.hero, -.03f)),
                floatArrayOf(0f, .62f, 1f), Shader.TileMode.CLAMP,
            )
        })

        c.drawText("99 Names", 72f, 114f, text(fonts.bold, 40f, p.onHero, Paint.Align.LEFT))
        c.drawText("Asmaul Husna", 72f, 156f, text(fonts.regular, 29f, p.heroMuted, Paint.Align.LEFT))
        c.drawText("${name.number} of 99", w - 72f, 136f, text(fonts.semibold, 32f, p.heroMuted, Paint.Align.RIGHT))

        // The Arabic, glowing inside a fine double ring.
        val cy = 590f
        c.drawCircle(w / 2, cy, 360f, Paint().apply {
            shader = RadialGradient(w / 2, cy, 360f, intArrayOf(p.accent.copy(alpha = .22f).toArgb(), 0), null, Shader.TileMode.CLAMP)
        })
        c.drawCircle(w / 2, cy, 300f, ring(p.teal, .5f, 3f))
        c.drawCircle(w / 2, cy, 284f, ring(p.teal, .18f, 1.5f))
        val arabic = fit(text(fonts.arabic, 210f, p.accent), name.arabic, 470f)
        drawCentred(c, name.arabic, w / 2, cy, arabic)

        // Transliteration, English and Urdu.
        c.drawText(name.transliteration, w / 2, 1008f, fit(text(fonts.bold, 78f, p.onHero), name.transliteration, w - 160f))
        c.drawText(name.english, w / 2, 1072f, fit(text(fonts.regular, 40f, p.heroMuted), name.english, w - 160f))
        drawCentred(c, name.urdu, w / 2, 1158f, fit(text(fonts.urdu, 60f, p.onHero), name.urdu, w - 200f))

        // Foot: a short gold rule and the website.
        c.drawRect(w / 2 - 28f, 1232f, w / 2 + 28f, 1235f, Paint().apply { color = p.gold.copy(alpha = .7f).toArgb() })
        c.drawText("99.teamsazen.com", w / 2, 1286f, text(fonts.semibold, 30f, p.heroMuted))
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

    private fun ring(color: Color, alpha: Float, width: Float) = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = width
        this.color = color.copy(alpha = alpha).toArgb()
    }

    private fun shade(c: Color, dl: Float): Int {
        val hsl = FloatArray(3)
        ColorUtils.colorToHSL(c.toArgb(), hsl)
        hsl[2] = (hsl[2] + dl).coerceIn(0f, 1f)
        return ColorUtils.HSLToColor(hsl)
    }
}
