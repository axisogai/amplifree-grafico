package io.github.zz9pa.amplifree.ui.graphic

import android.graphics.BitmapFactory
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext

/** Pictures of cabinets and combo amps (assets/gear/<slug>.webp), found by the real equipment the model is based on. */
internal object GearPictures {
    /** Combo amps whose picture is the one of the cabinet with the same equipment. */
    private val AMP_PICTURE = mapOf(
        "ClassA30TopBoost" to "Vox - 1967 AC-30",
        "ClassA30Fawn" to "Vox - Non Top Boost AC-30",
        "ClassA15" to "Vox - 1960 AC-15",
        "TinyTweed" to "Fender - Tweed Champ",
        "DoubleVerb" to "Fender - 1965 Blackface Twin Reverb",
        "JazzClean" to "Roland - 1987 JC-120",
        "ZenMaster" to "Budda - Twinmaster 2x12",
        "MiniDouble" to "Fender - 2x2\" Mini Twin",
        "WishbookSilver12" to "Silvertone - '67 Twin Twelve",
        "MatchChief" to "Matchless - 1995 Chieftain",
        "GibtoneExpo" to "Gibson - 1x10",
        "SuperO" to "Supro - S6616",
        "SuperOThunder" to "Supro - 1x15 '62 Thunderbolt",
        "TweedBMan" to "Fender - 1959 Bassman"
    )

    /** Asset paths to try, best first, for [model] in [block]: the amp's own picture, then the one of a matching cabinet. */
    fun paths(block: String, model: String?): List<String> {
        if (model == null) return emptyList()
        fun asset(original: String) = "gear/" + Skins.slug(original) + ".webp"
        return when (block) {
            "Amp" -> if (model in Line6Origins.PICTURE_IS_ORIGIN) Line6Origins.of(block, model)?.paths().orEmpty()
                // A Line 6 amp that names a real amp without a picture of its own ends with the photo of its Line 6 product.
                else listOfNotNull(Equivalences.original(block, model), AMP_PICTURE[model]).map(::asset) + Line6Origins.of(block, model)?.paths().orEmpty()
            "StudioCab", "LiveCab" -> listOfNotNull(Equivalences.original(block, model)).map(::asset)
            // Effects: only the ones drawn as a picture (the rotary speakers) look for it; pedals use their skins.
            else -> if (block.startsWith("FX")) listOfNotNull(Equivalences.original(block, model)).map(::asset) else emptyList()
        }
    }
}

/** The first of [paths] that exists as an asset, or null when none does. */
@Composable
internal fun rememberGearImage(paths: List<String>): ImageBitmap? {
    val ctx = LocalContext.current
    return remember(paths) {
        paths.firstNotNullOfOrNull { path ->
            runCatching { ctx.assets.open(path).use { BitmapFactory.decodeStream(it) }?.asImageBitmap() }.getOrNull()
        }
    }
}
