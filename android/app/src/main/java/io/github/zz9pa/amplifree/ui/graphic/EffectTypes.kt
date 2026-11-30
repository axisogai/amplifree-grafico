package io.github.zz9pa.amplifree.ui.graphic

/**
 * The kind of effect a model is ("COMPRESSOR", "CHORUS", ...), written on the pedal instead of the model's own
 * name. Pure Kotlin so it can be unit tested on the JVM.
 */
object EffectTypes {
    // Checked in order: the first keyword found in the model name wins.
    private val RULES = listOf(
        "Octave" to "OCTAVE",
        "TapeEcho" to "TAPE ECHO",
        "Comp" to "COMPRESSOR",
        "Chorus" to "CHORUS",
        "Flang" to "FLANGER",
        "Phase" to "PHASER",
        "Phaser" to "PHASER",
        "Tremolo" to "TREMOLO",
        "Vibe" to "VIBRATO",
        "Rotary" to "ROTARY",
        "Panner" to "AUTO PAN",
        "Wah" to "WAH",
        "Fuzz" to "FUZZ",
        "Screamer" to "OVERDRIVE",
        "Overdrive" to "OVERDRIVE",
        "TubeDrive" to "OVERDRIVE",
        "Distortion" to "DISTORTION",
        "KillerZ" to "DISTORTION",
        "BronzeMaster" to "DISTORTION",
        "Boost" to "BOOST",
        "Juice" to "BOOST",
        "Swell" to "VOLUME SWELL",
        "Harmony" to "HARMONIZER",
        "Synth" to "SYNTH",
        "RingMod" to "RING MOD",
        "Sample" to "SAMPLE & HOLD",
        "Tape" to "TAPE",
        "Echo" to "ECHO",
        "Delay" to "DELAY",
        "Eko" to "ECHO",
        "Reverb" to "REVERB",
        "Verb" to "REVERB",
        "Sweep" to "FILTER",
        "Talk" to "TALK BOX",
        "Warble" to "PITCH MOD",
        "Dingo" to "FILTER",
        "Buzz" to "FILTER",
        "DoubleBass" to "DOUBLER"
    )

    /** Type label for [model] in [block]; falls back to a generic label for the block. */
    fun label(block: String, model: String?): String {
        if (block == "Wah") return "WAH"
        if (block == "VolumePedal") return "VOLUME"
        if (model != null) RULES.firstOrNull { model.contains(it.first, ignoreCase = true) }?.let { return it.second }
        return "EFFECT"
    }
}
