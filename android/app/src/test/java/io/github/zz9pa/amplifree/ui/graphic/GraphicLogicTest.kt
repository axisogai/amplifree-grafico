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
