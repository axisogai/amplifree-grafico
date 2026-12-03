package io.github.zz9pa.amplifree.ui.graphic

import org.junit.Assert.assertEquals
import org.junit.Test

class SkinsTest {
    @Test fun slugOfOriginals() {
        assertEquals("boss-dm2", Skins.slug("Boss - DM2"))
        assertEquals("line-6-original-podxt-vetta-wah", Skins.slug("Line 6 - original PODxt / Vetta wah"))
        assertEquals("a-da-studio-quiet-flanger", Skins.slug("A/DA - \"studio quiet\" Flanger"))
        assertEquals("boss-cs-1-compression-sustainer-treble-switch-on", Skins.slug("Boss - CS-1 Compression Sustainer, treble switch on"))
    }

    @Test fun assignByNameThenInOrder() {
        val re = listOf("time|rate", "mix|level", "feedback").map { Regex(it, RegexOption.IGNORE_CASE) }
        assertEquals(listOf(2, 1, 0), Skins.assign(re, listOf("Feedback", "Mix", "Time")))
        assertEquals(listOf(0, 1, null), Skins.assign(re, listOf("A", "B")))
    }

    @Test fun strictKnobsNeverTakeLeftovers() {
        val re = listOf("cutoff", "mix").map { Regex(it, RegexOption.IGNORE_CASE) }
        assertEquals(listOf(null, 0), Skins.assign(re, listOf("Mix"), listOf(true, true)))
        assertEquals(listOf(0, null), Skins.assign(re, listOf("Other"), listOf(false, true)))
    }

    @Test fun rotationEndpoints() {
        assertEquals(0f, Skins.rotation(0f, -135f), 0.001f)
        assertEquals(135f, Skins.rotation(1f, 0f), 0.001f)
    }
}
