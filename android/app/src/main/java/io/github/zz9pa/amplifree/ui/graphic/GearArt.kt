package io.github.zz9pa.amplifree.ui.graphic

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.clearAndSetSemantics

/** Draws a silhouette from [ArtData] in the colours of [style]. Decorative: it says nothing to TalkBack. */
@Composable
internal fun GearArt(kind: String, style: GearStyle, modifier: Modifier = Modifier, led: Boolean? = null) {
    val ops = ArtData.KINDS[kind] ?: return
    Canvas(modifier.aspectRatio(100f / 60f).clearAndSetSemantics {}) {
        val k = size.width / 100f
        fun role(r: Int): Color? = when (r) {
            1 -> Color(style.plate)
            2 -> Color(style.plateEdge)
            3 -> Color(style.knob)
            4 -> Color(style.knobRing)
            5 -> Color(style.pointer)
            6 -> Color.Black.copy(alpha = 0.38f)
            else -> null
        }
        for (op in ops) drawOp(op, k, ::role)
        // A lamp in the corner: glowing while the block is on, dark when it is off. Not shown for blocks without a switch.
        if (led != null) {
            val c = Offset(93f * k, 7f * k)
            if (led) drawCircle(
                Brush.radialGradient(listOf(Color(0xCCFF5A33), Color(0x00FF5A33)), center = c, radius = 7f * k), 7f * k, c
            )
            drawCircle(
                if (led) Brush.radialGradient(listOf(Color(0xFFFF9A6B), Color(0xFFFF4D2A), Color(0xFF7A1608)), center = c, radius = 2.4f * k)
                else Brush.radialGradient(listOf(Color(0xFF5A3A36), Color(0xFF2A1614)), center = c, radius = 2.4f * k),
                2.4f * k, c
            )
            drawCircle(Color.Black.copy(alpha = 0.6f), 2.4f * k, c, style = Stroke(width = 0.5f * k))
        }
    }
}

private fun DrawScope.drawOp(op: ArtOp, k: Float, role: (Int) -> Color?) {
    val fill = role(op.fill)
    val stroke = role(op.stroke)
    val line = if (stroke != null) Stroke(width = op.sw * k, cap = StrokeCap.Round) else null
    when (op.kind) {
        0 -> {
            val tl = Offset(op.a * k, op.b * k)
            val sz = Size(op.c * k, op.d * k)
            val rr = CornerRadius(op.r * k, op.r * k)
            if (fill != null) drawRoundRect(fill, tl, sz, rr)
            if (stroke != null && line != null) drawRoundRect(stroke, tl, sz, rr, style = line)
        }
        1 -> {
            val c = Offset(op.a * k, op.b * k)
            if (fill != null) drawCircle(fill, op.c * k, c)
            if (stroke != null && line != null) drawCircle(stroke, op.c * k, c, style = line)
        }
        else -> if (stroke != null) drawLine(
            stroke, Offset(op.a * k, op.b * k), Offset(op.c * k, op.d * k), strokeWidth = op.sw * k, cap = StrokeCap.Round
        )
    }
}
