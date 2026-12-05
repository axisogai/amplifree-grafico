package io.github.zz9pa.amplifree.ui.graphic

/**
 * Where each Line 6 original (a model that copies no real equipment) first appeared: the Line 6 product whose
 * picture is shown with it, and the model set or pack. From Line 6's POD X3 model list and the PODxt Model Packs
 * Handbook; the pack years are not confirmed, and a model marked "probably" was in no pack found.
 */
internal object Line6Origins {
    class Origin(val picture: String, val label: String) {
        /** The picture, then the POD XT photo when the first one is not in the app yet. */
        fun paths(): List<String> = listOf("gear/$picture.webp", "gear/$XT.webp")
    }

    /** Amps whose own picture is the photo of their Line 6 product, even when they also copy a real amp. */
    val PICTURE_IS_ORIGIN = setOf("Line6Boutique1", "Line6ChemicalX", "Line6Insane", "Line6JTS_45", "Line6Mood", "Line6AcousticAmp2", "Line6SpinalPuppet")

    private const val XT = "pod-xt"
    private const val VT = "vetta"
    private const val P2 = "pod-2-0"
    private const val VETTA = "Vetta / POD XT (original model set)"
    private const val MS = "POD XT, Metal Shop pack"
    private const val CC = "POD XT, Collector Classics pack"
    private const val PP = "POD XT / GuitarPort, Power Pack"
    private const val FJ = "POD XT, FX Junkie pack"
    private const val PROB = "probably the POD XT base set (not confirmed)"
    private const val POD20 = "POD 2.0 (2000)"

    private fun o(pic: String, label: String) = Origin(pic, label)

    private val AMPS = mapOf(
        "Line6Argo" to o(XT, PP), "Line6Bayou" to o(XT, CC), "Line6BigBottom" to o(XT, MS),
        "Line6Boutique1" to o(P2, POD20), "Line6ChemicalX" to o(VT, VETTA), "Line6ChnkChnk" to o(XT, MS),
        "Line6Crunch" to o(XT, CC), "Line6Fuzz" to o(XT, MS), "Line6Insane" to o(VT, VETTA),
        "Line6JTS_45" to o(VT, VETTA), "Line6Lunatic" to o(XT, PP), "Line6ModernHiGain" to o(P2, POD20),
        "Line6Mood" to o(VT, VETTA), "Line6Octone" to o(XT, MS), "Line6AcousticAmp2" to o(VT, VETTA),
        "Line6Purge" to o(XT, CC), "Line6Smash" to o(XT, MS), "Line6Sparkle" to o(XT, CC),
        "Line6SparkleClean" to o(XT, MS), "Line6SpinalPuppet" to o(VT, VETTA), "Line6SuperClean" to o(XT, CC),
        "Line6SuperSparkle" to o(XT, CC), "Line6Throttle" to o(XT, MS), "Line6Twang" to o(XT, CC),
        "Line6VariaxAcoustic" to o(XT, PP)
    )

    private val EFFECTS = mapOf(
        "AutoPanner" to o(XT, PP), "AutoSwell" to o(XT, PP), "L6BoostPlusEQ" to o(XT, FJ), "L6BubbleEcho" to o(XT, FJ),
        "BuzzWave" to o(XT, FJ), "CleanSweep" to o(XT, FJ), "L6DigitalDelay" to o(XT, PROB), "DoubleBass" to o(XT, FJ),
        "EchoPlatter" to o(XT, PP), "L6ExpoFlang" to o(XT, FJ), "HiTalk" to o(XT, FJ), "L6Flanger" to o(XT, PROB),
        "L6LowRezDelay" to o(XT, FJ), "L6LumpyPhase" to o(XT, FJ), "L6PhazeEko" to o(XT, FJ), "L6PingPongDelay" to o(XT, PP),
        "PODPurpleX" to o(XT, FJ), "RandomChorus" to o(XT, FJ), "SampleAndHold" to o(XT, FJ), "RezSynth" to o(XT, FJ),
        "L6ReverseDelay" to o(XT, PP), "Saturn5RingMod" to o(XT, FJ), "SeismicSynth" to o(XT, FJ), "L6SineChorus" to o(XT, PROB),
        "StereoDelay" to o(XT, PP), "StereoExponentialChorus" to o(XT, FJ), "StereoSquareChorus" to o(XT, FJ),
        "StereoSquareFlange" to o(XT, FJ), "SweepEcho" to o(XT, PP), "Sweeper" to o(XT, FJ), "SynthFX" to o(XT, FJ),
        "SynthHarmony" to o(XT, FJ), "TapeEater" to o(XT, FJ), "Warble_Matic" to o(XT, FJ),
        "VettaComp" to o(XT, "Line 6 Vetta II / POD XT (not confirmed)"), "VettaJuice" to o(XT, FJ),
        // reverbs
        "LuxSpring" to o(XT, PP), "KingSpring" to o(XT, PP), "StandardSpring" to o(XT, PROB), "SmallRoom1" to o(XT, PP),
        "TiledRoom1" to o(XT, PP), "BriteRoom1" to o(XT, PROB), "DarkHall1" to o(XT, PP), "MediumHall" to o(XT, PROB),
        "RichChamber2" to o(XT, PP)
    )

    private val CAB_PREFIXES = listOf("1x12Line6", "2x12Line6", "4x10Line6", "4x12Line6")

    fun of(block: String, model: String?): Origin? {
        if (model == null) return null
        return when {
            block == "Amp" -> AMPS[model]
            block == "Wah" -> if (model == "Line6Vetta") o(XT, VETTA) else null
            block.startsWith("FX") -> EFFECTS[model]
            block == "StudioCab" || block == "LiveCab" -> if (CAB_PREFIXES.any { model.startsWith(it) }) o(XT, VETTA) else null
            else -> null
        }
    }
}
