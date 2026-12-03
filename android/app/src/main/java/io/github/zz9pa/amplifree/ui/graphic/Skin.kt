package io.github.zz9pa.amplifree.ui.graphic

/** A knob drawn in a pedal photo: centre and radius as fractions of the image width/height. */
/** [strict]: only a parameter whose name matches may drive this knob (it never takes a leftover one). */
class SkinKnob(
    val cx: Float, val cy: Float, val r: Float, val bakedDeg: Float, val match: Regex, val strict: Boolean = false,
    /** Where the knob's picture is cut from ([LoadedSkin.cropFrom]) when that is not where the knob is drawn. */
    val srcCx: Float = cx, val srcCy: Float = cy, val srcR: Float = r
)

/** A rectangle as fractions of the image. */
class SkinRect(val x: Float, val y: Float, val w: Float, val h: Float)

/**
 * A lamp in the picture, as fractions of the image. [follows]: lit only while the effect is on (otherwise always lit,
 * like a power lamp). [draw]: the picture has no lamp here, so one is drawn (with its own bezel).
 */
class SkinLed(val cx: Float, val cy: Float, val r: Float, val color: Int, val follows: Boolean, val draw: Boolean)

/** A control in the picture that does nothing in the app; it is drawn with a small X. */
class SkinDead(val cx: Float, val cy: Float, val r: Float)

class SkinSpec(val knobs: List<SkinKnob>, val toggle: SkinRect?, val leds: List<SkinLed>, val dead: List<SkinDead> = emptyList())

/** Pure helpers for pedal skins (artwork supplied by the user, kept in assets/skins). */
object Skins {
    /** "Boss - DM2" -> "boss-dm2": the asset name for an original's skin. */
    fun slug(original: String): String =
        original.lowercase().replace(Regex("[^a-z0-9]+"), "-").trim('-')

    /**
     * Gives each knob of the picture a parameter: first by name (the knob's pattern), then, for knobs
     * still without one, the next unused parameter in order. The result has one entry per knob
     * (an index into [names], or null when the pedal has fewer parameters than the picture has knobs).
     */
    fun assign(patterns: List<Regex>, names: List<String>, strict: List<Boolean> = emptyList()): List<Int?> {
        val used = BooleanArray(names.size)
        val out = arrayOfNulls<Int>(patterns.size)
        patterns.forEachIndexed { k, re ->
            val i = names.indices.firstOrNull { !used[it] && re.containsMatchIn(names[it]) }
            if (i != null) { used[i] = true; out[k] = i }
        }
        for (k in out.indices) if (out[k] == null && strict.getOrElse(k) { false } == false) {
            val i = names.indices.firstOrNull { !used[it] }
            if (i != null) { used[i] = true; out[k] = i }
        }
        return out.toList()
    }

    /** Degrees the picture's knob must be turned so its baked pointer shows [fraction] (0..1) of the 270 degree sweep. */
    fun rotation(fraction: Float, bakedDeg: Float): Float = (-135f + 270f * fraction.coerceIn(0f, 1f)) - bakedDeg
}
