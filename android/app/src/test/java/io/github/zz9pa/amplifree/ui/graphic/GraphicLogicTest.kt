package io.github.zz9pa.amplifree.ui.graphic

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotSame
import org.junit.Assert.assertNull
import org.junit.Test

class GraphicLogicTest {
    @Test fun captions() {
        assertEquals("FX 3", BlockInfo.caption("FX3"))
        assertEquals("CAB", BlockInfo.caption("StudioCab"))
        assertEquals("AmpEnableState", BlockInfo.enableParam("Amp"))
    }

    @Test fun knobMath() {
        assertEquals(0.5f, BlockInfo.fraction(5f, 0f..10f), 0f)
        assertEquals(0f, BlockInfo.fraction(1f, 1f..1f), 0f)
        assertEquals(1f, BlockInfo.dragged(0.9f, 0.5f, 0f..1f), 0f)
        assertEquals(0f, BlockInfo.dragged(0.1f, -0.5f, 0f..1f), 0f)
    }

    @Test fun families() {
        assertEquals("British", ModelFamilies.family("Amp", "BritGain18"))
        assertEquals("Delays", ModelFamilies.family("FX1", "AnalogDelay"))
        assertNull(ModelFamilies.family("Amp", "NotAModel"))
    }

    @Test fun stylesDiffer() {
        assertNotSame(GearStyle.forBlock("FX2", "Mods"), GearStyle.forBlock("FX2", "Delays"))
        assertNotSame(GearStyle.DEFAULT, GearStyle.forBlock("Amp", "High Gain"))
    }
}

class ArtKindsTest {
    @Test fun kinds() {
        assertEquals("COMBO", ArtKinds.forBlock("Amp", "BlackfaceLux"))
        assertEquals("HEAD", ArtKinds.forBlock("Amp", "BritPlexiLead100"))
        assertEquals("PEDAL", ArtKinds.forBlock("FX1", "Screamer"))
        assertEquals("CAB4", ArtKinds.forBlock("StudioCab", "4x12BritV30Studio57OnAxis"))
        assertEquals("CAB1", ArtKinds.forBlock("LiveCab", "1x12BlackfaceLive2x12"))
        assertNull(ArtKinds.forBlock("Air", "x"))
    }

    @Test fun everyKindHasDrawing() {
        for (k in listOf("HEAD", "COMBO", "CAB1", "CAB2", "CAB4", "PEDAL", "WAH", "RACK", "ROTARY"))
            org.junit.Assert.assertTrue(k, ArtData.KINDS[k]!!.isNotEmpty())
    }

    @Test fun imageSearch() {
        assertEquals("https://www.google.com/search?tbm=isch&q=Vox+AC-30", Equivalences.imageSearchUrl("Vox AC-30"))
    }
}
