package com.muzamil.asmaulhusna

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import com.muzamil.asmaulhusna.ui.Accent
import com.muzamil.asmaulhusna.ui.Palette
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Every icon's colours must stay readable, in light and dark. */
class PaletteTest {
    private fun contrast(a: Color, b: Color): Float {
        val (hi, lo) = listOf(a.luminance(), b.luminance()).sortedDescending()
        return (hi + .05f) / (lo + .05f)
    }

    @Test fun textIsReadable() {
        for (accent in Accent.entries) for (dark in listOf(false, true)) {
            val p = Palette.of(accent, dark)
            assertEquals(dark, p.dark)
            val pairs = mapOf(
                "accent" to (p.accent to p.background), "accent on card" to (p.accent to p.surface), "accent on thumb" to (p.accent to p.accentDeep),
                "on accent" to (p.onAccent to p.accent), "title" to (p.title to p.background), "body" to (p.body to p.surface),
                "muted" to (p.muted to p.background), "hero" to (p.onHero to p.hero), "hero muted" to (p.heroMuted to p.hero),
                "teal" to (p.teal to p.background), "banner" to (p.onBanner to p.banner), "banner gold" to (p.bannerGold to p.banner),
            )
            for ((name, c) in pairs) assertTrue("$accent dark=$dark $name ${contrast(c.first, c.second)}", contrast(c.first, c.second) >= 4.5f)
        }
    }

    @Test fun everyIconHasItsOwnAlias() = assertEquals(LauncherIcon.entries.size, LauncherIcon.entries.map { it.alias }.toSet().size)
}
