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

    /** Asset path of the picture for [model] in [block], or null when there is none listed. */
    fun path(block: String, model: String?): String? {
        if (model == null) return null
        val original = when {
            block == "Amp" -> AMP_PICTURE[model]
            block == "StudioCab" || block == "LiveCab" -> Equivalences.original(block, model)
            else -> null
        } ?: return null
        return "gear/" + Skins.slug(original) + ".webp"
    }
}

/** The picture at [path], or null when there is no such asset. */
@Composable
internal fun rememberGearImage(path: String?): ImageBitmap? {
    val ctx = LocalContext.current
    return remember(path) {
        if (path == null) null
        else runCatching { ctx.assets.open(path).use { BitmapFactory.decodeStream(it) }?.asImageBitmap() }.getOrNull()
    }
}
