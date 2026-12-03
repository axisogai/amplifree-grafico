package io.github.zz9pa.amplifree.ui.graphic

import android.graphics.BitmapFactory
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.res.stringResource
import io.github.zz9pa.amplifree.R
import io.github.zz9pa.amplifree.bluetooth.ParamInfo
import io.github.zz9pa.amplifree.bluetooth.PresetCodec
import io.github.zz9pa.amplifree.ui.ModelNames
import io.github.zz9pa.amplifree.ui.components.MinTouchTarget
import org.json.JSONObject

internal class LoadedSkin(val image: ImageBitmap, val spec: SkinSpec)

/** Reads assets/skins/<slug>.png and .json, or null when the original has no skin. */
@Composable
internal fun rememberSkin(original: String?): LoadedSkin? {
    val ctx = LocalContext.current
    return remember(original) {
        if (original == null) return@remember null
        val slug = Skins.slug(original)
        runCatching {
            val bmp = ctx.assets.open("skins/$slug.png").use { BitmapFactory.decodeStream(it) } ?: return@runCatching null
            val j = JSONObject(ctx.assets.open("skins/$slug.json").use { String(it.readBytes()) })
            val ks = j.optJSONArray("knobs")
            val knobs = (0 until (ks?.length() ?: 0)).map {
                val k = ks!!.getJSONObject(it)
                SkinKnob(k.getDouble("cx").toFloat(), k.getDouble("cy").toFloat(), k.getDouble("r").toFloat(),
                    k.getDouble("baked").toFloat(), Regex(k.getString("match"), RegexOption.IGNORE_CASE))
            }
            val t = j.optJSONObject("toggle")?.let { SkinRect(it.getDouble("x").toFloat(), it.getDouble("y").toFloat(), it.getDouble("w").toFloat(), it.getDouble("h").toFloat()) }
            val ls = j.optJSONArray("leds")
            val l = (0 until (ls?.length() ?: 0)).map {
                val o = ls!!.getJSONObject(it)
                SkinLed(o.getDouble("cx").toFloat(), o.getDouble("cy").toFloat(), o.getDouble("r").toFloat(),
                    android.graphics.Color.parseColor(o.getString("color")), o.optBoolean("follows", true), o.optBoolean("draw", false))
            }
            LoadedSkin(bmp.asImageBitmap(), SkinSpec(knobs, t, l))
        }.getOrNull()
    }
}

/**
 * A pedal drawn from the supplied photo. Each knob in the picture is a parameter: the photo's knob is cut out
 * and turned to the value, and dragging it works like any other knob. Parameters the picture has no knob for
 * are listed as ordinary knobs underneath.
 */
@Composable
internal fun SkinnedPedal(
    skin: LoadedSkin,
    block: PresetCodec.Block,
    enable: PresetCodec.Param?,
    revision: Int,
    isConnected: Boolean,
    paramInfo: Map<String, ParamInfo>,
    style: GearStyle,
    original: String,
    canPickModel: Boolean,
    onPickModel: () -> Unit,
    onSetFloat: (String, String, Float) -> Unit,
    onSetEnable: (PresetCodec.Param, Boolean) -> Unit
) {
    val floats = block.params.filter { it.isFloat }
    val spec = skin.spec
    val assign = remember(block.symbol, block.flow, floats.map { it.name }) {
        Skins.assign(spec.knobs.map { it.match }, floats.map { it.name })
    }
    val extra = floats.filterIndexed { i, _ -> i !in assign.filterNotNull() }
    var on by rememberSaveable(block.symbol, revision) { mutableStateOf(enable?.record?.asBool ?: true) }
    val uriHandler = LocalUriHandler.current
    val title = block.flow?.let { ModelNames.name(it) } ?: BlockInfo.caption(block.symbol)
    val labelColor = Color(style.label)

    Column(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 4.dp).testTag("block_panel_${block.symbol}")) {
        Text(
            if (canPickModel) "$title  ▾" else title,
            color = labelColor, fontSize = 20.sp, fontWeight = FontWeight.Bold, maxLines = 2,
            modifier = Modifier.heightIn(min = MinTouchTarget).wrapContentHeight(Alignment.CenterVertically)
                .then(if (canPickModel) Modifier.clickable(role = Role.Button, onClick = onPickModel) else Modifier)
                .testTag("panel_model")
        )
        Text(stringResource(R.string.graphic_based_on, original), color = labelColor.copy(alpha = 0.8f), fontSize = 13.sp,
            modifier = Modifier.testTag("panel_original"))
        Text(
            stringResource(R.string.graphic_view_photo), color = Color(0xFFF2A93B), fontSize = 13.sp, fontWeight = FontWeight.SemiBold,
            modifier = Modifier.heightIn(min = MinTouchTarget).wrapContentHeight(Alignment.CenterVertically)
                .clickable(role = Role.Button) { uriHandler.openUri(Equivalences.imageSearchUrl(original)) }
                .testTag("view_photo")
        )
        Spacer(Modifier.height(4.dp))

        val aspect = skin.image.width.toFloat() / skin.image.height
        var box by remember { mutableStateOf(IntSize.Zero) }
        Box(
            Modifier.align(Alignment.CenterHorizontally).fillMaxWidth().widthIn(max = 360.dp)
                .aspectRatio(aspect).onSizeChanged { box = it }
        ) {
            Canvas(Modifier.matchParentSize()) {
                drawImage(skin.image, dstSize = IntSize(size.width.toInt(), size.height.toInt()))
                if (!on) drawRect(Color.Black.copy(alpha = 0.45f))
                for (l in spec.leds) {
                    val c = Offset(l.cx * size.width, l.cy * size.height)
                    val r = l.r * size.width
                    val col = Color(l.color)
                    val lit = on || !l.follows
                    if (l.draw) {
                        drawCircle(Color(0xFF15161A), r * 1.5f, c)
                        drawCircle(Color(0xFF9A9CA4), r * 1.5f, c, style = androidx.compose.ui.graphics.drawscope.Stroke(r * 0.3f))
                    }
                    if (lit) {
                        // Glow: the colour added over the picture, strongest at the lamp.
                        drawCircle(
                            Brush.radialGradient(listOf(col.copy(alpha = 0.9f), col.copy(alpha = 0.3f), Color.Transparent), center = c, radius = r * 3.8f),
                            radius = r * 3.8f, center = c, blendMode = BlendMode.Plus
                        )
                        drawCircle(col, r, c)
                        drawCircle(Color.White.copy(alpha = 0.85f), r * 0.4f, c)
                    } else {
                        // Lamp off: cover the lit lamp of the picture with a dark version of its colour.
                        drawCircle(androidx.compose.ui.graphics.lerp(col, Color.Black, 0.82f), r * 1.05f, c)
                    }
                }
            }
            // Whole-pedal / footswitch area turns the effect on and off.
            spec.toggle?.let { t ->
                if (enable != null) {
                    val d = LocalDensity.current
                    Box(
                        Modifier
                            .offset { androidx.compose.ui.unit.IntOffset((t.x * box.width).toInt(), (t.y * box.height).toInt()) }
                            .size(with(d) { (t.w * box.width).toDp() }, with(d) { (t.h * box.height).toDp() })
                            .clickable(enabled = isConnected, role = Role.Switch) {
                                on = !on; enable.record.setBool(on); onSetEnable(enable, on)
                            }
                            .semantics { stateDescription = if (on) "on" else "off"; contentDescription = title }
                            .testTag("skin_toggle")
                    )
                }
            }
            if (box.width > 0) spec.knobs.forEachIndexed { k, sk ->
                val pi = assign[k] ?: return@forEachIndexed
                val p = floats[pi]
                SkinKnobView(sk, skin, box, block, p, revision, isConnected, paramInfo, onSetFloat)
            }
        }

        if (enable != null) {
            Spacer(Modifier.height(4.dp))
            androidx.compose.material3.Switch(
                checked = on,
                onCheckedChange = { on = it; enable.record.setBool(it); onSetEnable(enable, it) },
                enabled = isConnected,
                modifier = Modifier.align(Alignment.CenterHorizontally).semantics { contentDescription = title }.testTag("panel_enable")
            )
        }
        if (extra.isNotEmpty()) {
            Spacer(Modifier.height(6.dp))
            extra.chunked(4).forEach { row ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                    row.forEach { p ->
                        val v0 = p.record.asFloat
                        val range = paramInfo[(block.flow ?: block.symbol) + "." + p.name]?.sliderRange(v0)
                            ?: (if (v0 in 0f..1f) 0f..1f else null)
                        if (range != null) {
                            var shown by remember(block.symbol, p.name, revision) { mutableFloatStateOf(v0) }
                            Knob(
                                label = p.name.removeSuffix("State"), value = shown, range = range, enabled = isConnected, style = style,
                                display = if (range.start >= 0f && range.endInclusive <= 1f) scaleDisplay(shown) else "%.1f".format(shown),
                                onPreview = { shown = it },
                                onCommit = { nv -> shown = nv; p.record.setFloat(nv); onSetFloat(block.symbol, p.name, nv) }
                            )
                        }
                    }
                }
            }
        }
    }
}

/** One photographed knob: its circle is cut from the picture and turned; dragging changes the parameter. */
@Composable
private fun SkinKnobView(
    sk: SkinKnob, skin: LoadedSkin, box: IntSize, block: PresetCodec.Block, p: PresetCodec.Param,
    revision: Int, isConnected: Boolean, paramInfo: Map<String, ParamInfo>, onSetFloat: (String, String, Float) -> Unit
) {
    val v0 = p.record.asFloat
    val range = paramInfo[(block.flow ?: block.symbol) + "." + p.name]?.sliderRange(v0) ?: (if (v0 in 0f..1f) 0f..1f else 0f..1f)
    var shown by remember(block.symbol, p.name, revision) { mutableFloatStateOf(v0) }
    val latest by rememberUpdatedState(shown)
    val circular = LocalCircularKnobs.current
    val d = LocalDensity.current
    val rPx = sk.r * box.width
    val cxPx = sk.cx * box.width
    val cyPx = sk.cy * box.height
    val frac = if (range.endInclusive > range.start) ((shown - range.start) / (range.endInclusive - range.start)).coerceIn(0f, 1f) else 0f
    val name = p.name.removeSuffix("State")
    Canvas(
        Modifier
            .offset { androidx.compose.ui.unit.IntOffset((cxPx - rPx).toInt(), (cyPx - rPx).toInt()) }
            .size(with(d) { (rPx * 2).toDp() })
            .semantics {
                contentDescription = name
                stateDescription = scaleDisplay(frac)
                role = Role.Button
                progressBarRangeInfo = ProgressBarRangeInfo(shown, range)
                if (isConnected) setProgress { t ->
                    val v = t.coerceIn(range.start, range.endInclusive)
                    shown = v; p.record.setFloat(v); onSetFloat(block.symbol, p.name, v); true
                }
            }
            .testTag("knob_$name")
            .pointerInput(isConnected, range, circular) {
                if (!isConnected) return@pointerInput
                var current = latest
                if (circular) {
                    val cx = size.width / 2f; val cy = size.height / 2f; val radius = size.width / 2f
                    var prev = 0.0
                    detectDragGestures(
                        onDragStart = { o -> current = latest; prev = KnobMath.angle(o.x - cx, o.y - cy) },
                        onDragEnd = { p.record.setFloat(current); onSetFloat(block.symbol, p.name, current) },
                        onDragCancel = { p.record.setFloat(current); onSetFloat(block.symbol, p.name, current) }
                    ) { change, _ ->
                        change.consume()
                        val dx = change.position.x - cx; val dy = change.position.y - cy
                        val dist = kotlin.math.sqrt(dx * dx + dy * dy)
                        if (dist >= KnobMath.DEAD_ZONE * radius) {
                            val a = KnobMath.angle(dx, dy)
                            current = KnobMath.turned(current, KnobMath.delta(prev, a), dist, radius, range)
                            prev = a; shown = current
                        }
                    }
                } else {
                    val travel = with(d) { 180.dp.toPx() }
                    detectVerticalDragGestures(
                        onDragStart = { current = latest },
                        onDragEnd = { p.record.setFloat(current); onSetFloat(block.symbol, p.name, current) },
                        onDragCancel = { p.record.setFloat(current); onSetFloat(block.symbol, p.name, current) }
                    ) { change, dy ->
                        change.consume()
                        current = BlockInfo.dragged(current, -dy / travel, range); shown = current
                    }
                }
            }
    ) {
        val centre = Offset(size.width / 2f, size.height / 2f)
        val circle = Path().apply { addOval(androidx.compose.ui.geometry.Rect(centre, size.width / 2f)) }
        // Source square of the picture around the knob, in image pixels.
        val iw = skin.image.width; val ih = skin.image.height
        val srcR = sk.r * iw
        val srcX = (sk.cx * iw - srcR).toInt(); val srcY = (sk.cy * ih - srcR).toInt()
        val side = (srcR * 2).toInt()
        clipPath(circle) {
            rotate(Skins.rotation(frac, sk.bakedDeg), pivot = centre) {
                drawImage(
                    skin.image,
                    srcOffset = androidx.compose.ui.unit.IntOffset(srcX.coerceAtLeast(0), srcY.coerceAtLeast(0)),
                    srcSize = IntSize(side.coerceAtMost(iw), side.coerceAtMost(ih)),
                    dstSize = IntSize(size.width.toInt(), size.height.toInt())
                )
            }
        }
    }
}
