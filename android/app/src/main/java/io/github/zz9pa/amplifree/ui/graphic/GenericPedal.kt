package io.github.zz9pa.amplifree.ui.graphic

import android.graphics.BitmapFactory
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext

/**
 * The Line 6 pedal picture used for every effect that copies no real equipment. Its three knobs are taken out of the
 * picture and put back as many times as the effect has parameters; the label plate gets a colour of its own per effect.
 */
internal object GenericPedal {
    const val W = 1220f
    const val H = 2268f
    const val MAX_KNOBS = 9
    const val MAX_FADERS = 10
    const val FADER_TOP = 450f
    const val FADER_BOTTOM = 960f

    /** One slider of a graphic equaliser: centre x, lane width and the spacing to its neighbour, in picture pixels. */
    class Fader(val cx: Float, val lane: Float, val step: Float)

    /** Slider positions for [n] bands, spread evenly over the label plate. */
    fun faderLayout(n: Int): List<Fader> {
        if (n <= 0) return emptyList()
        val left = 175f; val right = 1045f
        val step = (right - left) / n
        return (0 until n).map { Fader(left + step * (it + 0.5f), minOf(step * 0.8f, 120f), step) }
    }

    /** Knob centres and radii (pixels of the 1220 x 2268 picture) for [n] knobs on the label plate. */
    fun layout(n: Int): List<Triple<Float, Float, Float>> = when {
        n <= 0 -> emptyList()
        n == 1 -> listOf(Triple(620f, 560f, 150f))
        n == 2 -> listOf(Triple(316f, 380f, 145f), Triple(918f, 375f, 145f))
        n == 3 -> listOf(Triple(316f, 380f, 145f), Triple(918f, 375f, 145f), Triple(622f, 670f, 100f))
        n == 4 -> listOf(380f to 400f, 860f to 400f, 380f to 780f, 860f to 780f).map { Triple(it.first, it.second, 120f) }
        n <= 6 -> (0 until n).map { Triple(299f + 318.5f * (it % 3), 380f + 340f * (it / 3), 100f) }
        else -> (0 until minOf(n, MAX_KNOBS)).map { Triple(299f + 318.5f * (it % 3), 330f + 265f * (it / 3), 82f) }
    }

    /** A colour for the label plate that is the same every time for the same effect and differs between effects. */
    fun plateColor(key: String): Color {
        val h = ((key.hashCode().toLong() and 0x7fffffff) * 0.6180339887 % 1.0).toFloat() * 360f
        return Color.hsv(h, 0.5f, 0.95f)
    }

    fun spec(n: Int): SkinSpec {
        val never = Regex("(?!)") // no name is expected: parameters fill the knobs in order
        val pos = layout(n)
        val knobs = pos.mapIndexed { i, (x, y, r) ->
            // The small centre knob of the picture is the model for the third knob of a three-knob layout.
            val small = n == 3 && i == 2
            SkinKnob(
                x / W, y / H, r / W, 0f, never,
                srcCx = (if (small) 622f else 316f) / W, srcCy = (if (small) 670f else 380f) / H, srcR = (if (small) 100f else 145f) / W
            )
        }
        val led = SkinLed(222f / W, 1050f / H, 22f / W, android.graphics.Color.parseColor("#FF3A2A"), follows = true, draw = true)
        return SkinSpec(knobs, SkinRect(140f / W, 1115f / H, 955f / W, 1100f / H), listOf(led))
    }
}

@Composable
internal fun rememberGenericSkin(knobs: Int, key: String): LoadedSkin? {
    val ctx = LocalContext.current
    val bitmaps = remember {
        runCatching<Pair<ImageBitmap, ImageBitmap>?> {
            val blank = ctx.assets.open("skins/line6-generic-blank.png").use { BitmapFactory.decodeStream(it) }
            val full = ctx.assets.open("skins/line6-generic.png").use { BitmapFactory.decodeStream(it) }
            if (blank == null || full == null) null else blank.asImageBitmap() to full.asImageBitmap()
        }.getOrNull()
    } ?: return null
    val n = knobs.coerceIn(0, GenericPedal.MAX_KNOBS)
    return remember(n, key) {
        LoadedSkin(
            bitmaps.first, GenericPedal.spec(n), cropFrom = bitmaps.second,
            tint = GenericPedal.plateColor(key),
            tintRect = SkinRect(140f / GenericPedal.W, 236f / GenericPedal.H, 955f / GenericPedal.W, 869f / GenericPedal.H),
            labels = true
        )
    }
}
