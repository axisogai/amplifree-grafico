package io.github.zz9pa.amplifree.ui.graphic

enum class Footswitch { RUBBER_PLATE, ROUND_BUTTON }

/**
 * The outline of a pedal: how wide and how rounded the box is and what its footswitch looks like.
 * Chosen from the real pedal the model is based on (the maker named in [Equivalences]); the drawings are
 * generic silhouettes with the same proportions, with no logos. Pure Kotlin so it can be unit tested.
 */
class PedalShape(val maxWidthDp: Int, val cornerDp: Int, val footswitch: Footswitch, val plateHeightDp: Int)

object PedalShapes {
    /** Wide, slightly rounded box with a hinged rubber pedal across the bottom. */
    val COMPACT = PedalShape(220, 10, Footswitch.RUBBER_PLATE, 110)
    /** Small, tall box with a round metal footswitch. */
    val NARROW = PedalShape(190, 14, Footswitch.ROUND_BUTTON, 72)
    /** Rounded-corner box with a rubber pad. */
    val ROUNDED = PedalShape(250, 28, Footswitch.RUBBER_PLATE, 110)
    /** Large squarish box, big rubber plate. */
    val BIG_BOX = PedalShape(310, 8, Footswitch.RUBBER_PLATE, 120)
    /** Egg-shaped fuzz box with a round footswitch. */
    val ROUND = PedalShape(240, 72, Footswitch.ROUND_BUTTON, 72)
    /** Wide tabletop unit (tape and tube echoes). */
    val ECHO_UNIT = PedalShape(340, 6, Footswitch.ROUND_BUTTON, 72)

    /** Shape for a pedal based on [original] ("Maker - Model"); [COMPACT] when nothing more specific fits. */
    fun forOriginal(original: String?): PedalShape {
        val o = original?.lowercase() ?: return COMPACT
        return when {
            "tube screamer" in o || "ibanez" in o -> ROUNDED
            "mxr" in o -> NARROW
            "electro-harmonix" in o || "big muff" in o -> BIG_BOX
            "fuzz face" in o || "arbiter" in o && "fuzz" in o -> ROUND
            "echoplex" in o || "space echo" in o || "ep-1" in o || "maestro - 19" in o -> ECHO_UNIT
            "ratt" in o || " rat" in o -> NARROW
            else -> COMPACT
        }
    }
}
