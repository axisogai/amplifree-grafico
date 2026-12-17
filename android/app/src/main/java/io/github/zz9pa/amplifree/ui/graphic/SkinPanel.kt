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
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.drawText
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.input.pointer.pointerInput
import kotlin.math.roundToInt
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.ui.input.pointer.changedToUpIgnoreConsumed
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

/**
 * [image] is what is drawn; [cropFrom] is the picture the knobs are cut from (the same unless the drawn one has the
 * knobs removed); [tint] colours [tintRect] (the label plate); [labels] writes each knob's parameter name under it.
 */
internal class LoadedSkin(
    val image: ImageBitmap, val spec: SkinSpec, val cropFrom: ImageBitmap = image,
    val tint: Color? = null, val tintRect: SkinRect? = null, val labels: Boolean = false,
    /** A wah drawn in two parts: the chassis and the treadle (it rocks about a horizontal axis at [pivotY], a fraction of the height), same size as [image]. */
    val base: ImageBitmap? = null, val top: ImageBitmap? = null, val pivotY: Float = 0.5f
)

/** Reads assets/skins/<slug>.png and .json, or null when the original has no skin. */
@Composable
internal fun rememberSkin(original: String?): LoadedSkin? = rememberSkinAsset(original?.let { "skins/" + (SKIN_ALIAS[it] ?: Skins.slug(it)) })

/** Originals that share another one's picture: the Chrome wah wears the Chrome Custom skin. */
private val SKIN_ALIAS = mapOf(
    "Vox - V847 (reissue of 1967 Vox V846)" to "vox-modded-v847",
    "Jen Electronics - Cry Baby Super" to "arbiter-cry-baby"
)

/** Reads assets/<path>.png and <path>.json (the picture and where its controls are), or null when missing. */
@Composable
internal fun rememberSkinAsset(path: String?): LoadedSkin? {
    val ctx = LocalContext.current
    return remember(path) {
        if (path == null) return@remember null
        runCatching {
            val bmp = ctx.assets.open("$path.png").use { BitmapFactory.decodeStream(it) } ?: return@runCatching null
            val j = JSONObject(ctx.assets.open("$path.json").use { String(it.readBytes()) })
            val ks = j.optJSONArray("knobs")
            val knobs = (0 until (ks?.length() ?: 0)).map {
                val k = ks!!.getJSONObject(it)
                SkinKnob(k.getDouble("cx").toFloat(), k.getDouble("cy").toFloat(), k.getDouble("r").toFloat(),
                    k.getDouble("baked").toFloat(), Regex(k.getString("match"), RegexOption.IGNORE_CASE), k.optBoolean("strict", false))
            }
            val t = j.optJSONObject("toggle")?.let { SkinRect(it.getDouble("x").toFloat(), it.getDouble("y").toFloat(), it.getDouble("w").toFloat(), it.getDouble("h").toFloat()) }
            val ls = j.optJSONArray("leds")
            val l = (0 until (ls?.length() ?: 0)).map {
                val o = ls!!.getJSONObject(it)
                SkinLed(o.getDouble("cx").toFloat(), o.getDouble("cy").toFloat(), o.getDouble("r").toFloat(),
                    android.graphics.Color.parseColor(o.getString("color")), o.optBoolean("follows", true), o.optBoolean("draw", false))
            }
            val ds = j.optJSONArray("dead")
            val d = (0 until (ds?.length() ?: 0)).map {
                val o = ds!!.getJSONObject(it)
                SkinDead(o.getDouble("cx").toFloat(), o.getDouble("cy").toFloat(), o.getDouble("r").toFloat())
            }
            val base = runCatching { ctx.assets.open("$path-base.png").use { BitmapFactory.decodeStream(it) }?.asImageBitmap() }.getOrNull()
            val top = runCatching { ctx.assets.open("$path-topo.png").use { BitmapFactory.decodeStream(it) }?.asImageBitmap() }.getOrNull()
            LoadedSkin(bmp.asImageBitmap(), SkinSpec(knobs, t, l, d), base = base, top = top, pivotY = j.optDouble("pivotY", 0.5).toFloat())
        }.getOrNull()
    }
}

/** The lamps of a picture: lit with a glow, or (when they follow the effect and it is off) covered dark. */
internal fun DrawScope.drawSkinLeds(leds: List<SkinLed>, on: Boolean) {
    for (l in leds) {
        val c = Offset(l.cx * size.width, l.cy * size.height)
        val r = l.r * size.width
        val col = Color(l.color)
        val lit = on || !l.follows
        if (l.draw) {
            drawCircle(Color(0xFF15161A), r * 1.5f, c)
            drawCircle(Color(0xFF9A9CA4), r * 1.5f, c, style = Stroke(r * 0.3f))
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

/** A small X in the middle of a control that does nothing. */
internal fun DrawScope.drawDeadX(c: Offset, r: Float) {
    val h = (r * 0.3f).coerceIn(5f, 18f)
    val w = (h * 0.28f).coerceAtLeast(1.5f)
    for ((col, sw) in listOf(Color.Black.copy(alpha = 0.75f) to w * 2.4f, Color(0xFFEDEDED) to w)) {
        drawLine(col, Offset(c.x - h, c.y - h), Offset(c.x + h, c.y + h), sw, StrokeCap.Round)
        drawLine(col, Offset(c.x - h, c.y + h), Offset(c.x + h, c.y - h), sw, StrokeCap.Round)
    }
}

internal fun DrawScope.drawSkinDead(spec: SkinSpec, assign: List<Int?>) {
    for (d in spec.dead) drawDeadX(Offset(d.cx * size.width, d.cy * size.height), d.r * size.width)
    // A knob of the picture the pedal has no parameter for does nothing either.
    spec.knobs.forEachIndexed { k, sk -> if (assign.getOrNull(k) == null) drawDeadX(Offset(sk.cx * size.width, sk.cy * size.height), sk.r * size.width) }
}

/** A picture shown for company (for example a pedal that drives an amp): lamps glow, every control carries an X. */
@Composable
internal fun AccessoryPicture(path: String, caption: String, modifier: Modifier = Modifier) {
    val skin = rememberSkinAsset(path) ?: return
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Box(Modifier.fillMaxWidth().aspectRatio(skin.image.width.toFloat() / skin.image.height)) {
            Canvas(Modifier.matchParentSize()) {
                drawImage(skin.image, dstSize = IntSize(size.width.toInt(), size.height.toInt()))
                drawSkinLeds(skin.spec.leds, true)
                drawSkinDead(skin.spec, emptyList())
            }
        }
        Text(caption, color = Color(GearStyle.DEFAULT.label).copy(alpha = 0.8f), fontSize = 12.sp, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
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
    original: String?,
    canPickModel: Boolean,
    onPickModel: () -> Unit,
    onStepModel: (Int) -> Unit,
    onSetFloat: (String, String, Float) -> Unit,
    onSetEnable: (PresetCodec.Param, Boolean) -> Unit,
    graphicEq: Boolean = false
) {
    val floats = block.params.filter { it.isFloat }
    // Wah and volume pedals: the picture tilts with the Position parameter (drag it up and down), with a light strip beside it.
    val wahPos = if (ArtKinds.forBlock(block.symbol, block.flow) == "WAH") (floats.firstOrNull { it.name.startsWith("Position") } ?: if (block.symbol == "VolumePedal") floats.firstOrNull() else null) else null
    val wahRange = wahPos?.let { paramInfo[(block.flow ?: block.symbol) + "." + it.name]?.sliderRange(it.record.asFloat) ?: (0f..1f) } ?: (0f..1f)
    var wahValue by remember(block.symbol, block.flow, revision) { mutableFloatStateOf(wahPos?.record?.asFloat ?: 0f) }
    val wahSpan = (wahRange.endInclusive - wahRange.start).takeIf { it > 0f } ?: 1f
    val wahT = ((wahValue - wahRange.start) / wahSpan).coerceIn(0f, 1f)
    val splitWah = wahPos != null && skin.base != null && skin.top != null
    val spec = skin.spec
    val assign = remember(block.symbol, block.flow, floats.map { it.name }) {
        Skins.assign(spec.knobs.map { it.match }, floats.map { it.name }, spec.knobs.map { it.strict })
    }
    val faderParams = if (graphicEq) floats.take(GenericPedal.MAX_FADERS) else emptyList()
    val extra = if (graphicEq) floats.drop(GenericPedal.MAX_FADERS) else floats.filterIndexed { i, f -> i !in assign.filterNotNull() && f !== wahPos }
    var on by rememberSaveable(block.symbol, revision) { mutableStateOf(enable?.record?.asBool ?: true) }
    val uriHandler = LocalUriHandler.current
    val title = block.flow?.let { ModelNames.name(it) } ?: BlockInfo.caption(block.symbol)
    // The pedal is the picture; everything around it sits on the app's dark background, so use light text whatever the model's plate colour.
    val light = GearStyle.DEFAULT
    val labelColor = Color(light.label)
    val measurer = androidx.compose.ui.text.rememberTextMeasurer()

    Column(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 4.dp).testTag("block_panel_${block.symbol}")) {
        ModelTitle(title, canPickModel, labelColor, 20.sp, FontWeight.Bold, onPickModel, onStepModel, Modifier.fillMaxWidth())
        if (original != null) Text(stringResource(R.string.graphic_based_on, original), color = labelColor.copy(alpha = 0.8f), fontSize = 13.sp,
            modifier = Modifier.testTag("panel_original"))
        if (original != null) Text(
            stringResource(R.string.graphic_view_photo), color = Color(0xFFF2A93B), fontSize = 13.sp, fontWeight = FontWeight.SemiBold,
            modifier = Modifier.heightIn(min = MinTouchTarget).wrapContentHeight(Alignment.CenterVertically)
                .clickable(role = Role.Button) { uriHandler.openUri(Equivalences.imageSearchUrl(original)) }
                .testTag("view_photo")
        )
        Spacer(Modifier.height(4.dp))

        val aspect = skin.image.width.toFloat() / skin.image.height
        // Keep the whole pedal on screen: its height never exceeds about half the screen.
        val maxPedalH = (androidx.compose.ui.platform.LocalConfiguration.current.screenHeightDp * 0.5f).dp
        var box by remember { mutableStateOf(IntSize.Zero) }
        val pedal: @Composable (Modifier) -> Unit = { mod -> Box(
            mod.aspectRatio(aspect).onSizeChanged { box = it }
                .then(if (wahPos == null) Modifier else Modifier
                    .pointerInput(wahPos.name, wahSpan) {
                        // Watches the touch before the footswitch overlay and the page scroll see it; a tap still reaches the switch.
                        awaitEachGesture {
                            val down = awaitFirstDown(requireUnconsumed = false, pass = androidx.compose.ui.input.pointer.PointerEventPass.Initial)
                            var moved = 0f
                            var dragging = false
                            while (true) {
                                val ev = awaitPointerEvent(androidx.compose.ui.input.pointer.PointerEventPass.Initial)
                                val ch = ev.changes.firstOrNull { it.id == down.id } ?: break
                                if (ch.changedToUpIgnoreConsumed()) break
                                val dy = ch.position.y - ch.previousPosition.y
                                moved += dy
                                if (!dragging && kotlin.math.abs(moved) > viewConfiguration.touchSlop) dragging = true
                                if (dragging) {
                                    ch.consume()
                                    wahValue = (wahValue + dy / size.height.coerceAtLeast(1) * wahSpan * 1.6f).coerceIn(wahRange.start, wahRange.endInclusive)
                                }
                            }
                            if (dragging) { wahPos.record.setFloat(wahValue); onSetFloat(block.symbol, wahPos.name, wahValue) }
                        }
                    })
        ) {
          Box(
            Modifier.matchParentSize().graphicsLayer {
                // Toe up (value 0): the treadle's face is shorter, hinged at the heel (bottom edge).
                if (wahPos != null && !splitWah) {
                    scaleY = 1f - WAH_BAND * (1f - wahT)
                    transformOrigin = androidx.compose.ui.graphics.TransformOrigin(0.5f, 1f)
                }
            }
          ) {
            Canvas(Modifier.matchParentSize()) {
                // Two-part wah: the chassis here, the treadle is the rocking picture drawn after this canvas.
                drawImage(if (splitWah) skin.base!! else skin.image, dstSize = IntSize(size.width.toInt(), size.height.toInt()))
                if (skin.tint != null && skin.tintRect != null) {
                    val t = skin.tintRect
                    drawRect(skin.tint, Offset(t.x * size.width, t.y * size.height), androidx.compose.ui.geometry.Size(t.w * size.width, t.h * size.height), blendMode = BlendMode.Color)
                }
                if (!on) drawRect(Color.Black.copy(alpha = 0.45f))
                drawSkinLeds(spec.leds, on)
                drawSkinDead(spec, assign)
                if (skin.labels) {
                    val st = androidx.compose.ui.text.TextStyle(color = Color(0xFF15171A), fontSize = (size.width / 27f).toSp(), fontWeight = FontWeight.SemiBold, fontFamily = io.github.zz9pa.amplifree.ui.theme.BarlowCondensed)
                    // The effect's name, centred on the coloured plate (the lamp sits at its left).
                    val nameStyle = androidx.compose.ui.text.TextStyle(color = Color(0xFF15171A), fontSize = (size.width / 13f).toSp(), fontWeight = FontWeight.Bold, fontFamily = io.github.zz9pa.amplifree.ui.theme.BarlowCondensed)
                    val nl = measurer.measure(title, nameStyle, maxLines = 1, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                        constraints = androidx.compose.ui.unit.Constraints(maxWidth = (size.width * 0.52f).toInt().coerceAtLeast(1)))
                    // Vertically centred in the free band of the plate, between the lowest knob label and the plate's lower edge.
                    val knobsBottom = spec.knobs.maxOfOrNull { it.cy * size.height + it.r * size.width + size.width / 27f * 1.8f } ?: (size.height * 0.2f)
                    val plateBottom = size.height * (1100f / 2268f)
                    val nameY = if (graphicEq) size.height * (330f / 2268f) else ((knobsBottom + plateBottom) / 2f).coerceIn(nl.size.height / 2f, plateBottom - nl.size.height / 2f)
                    drawText(nl, topLeft = Offset(size.width * 0.506f - nl.size.width / 2f, nameY - nl.size.height / 2f))
                    val fl = GenericPedal.faderLayout(faderParams.size)
                    val fst = androidx.compose.ui.text.TextStyle(color = Color(0xFF15171A), fontSize = (size.width / (if (faderParams.size > 6) 34f else 28f)).toSp(), fontWeight = FontWeight.SemiBold, fontFamily = io.github.zz9pa.amplifree.ui.theme.BarlowCondensed)
                    faderParams.forEachIndexed { i, fp ->
                        val tl = measurer.measure(fp.name.removeSuffix("State"), fst, maxLines = 1, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                            constraints = androidx.compose.ui.unit.Constraints(maxWidth = (fl[i].step * size.width / GenericPedal.W * 0.98f).toInt().coerceAtLeast(1)))
                        drawText(tl, topLeft = Offset(fl[i].cx / GenericPedal.W * size.width - tl.size.width / 2f, GenericPedal.FADER_BOTTOM / GenericPedal.H * size.height + 8f))
                    }
                    spec.knobs.forEachIndexed { k, sk ->
                        val pi = assign[k] ?: return@forEachIndexed
                        val tl = measurer.measure(floats[pi].name.removeSuffix("State"), st, maxLines = 1,
                            overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                            constraints = androidx.compose.ui.unit.Constraints(maxWidth = (sk.r * size.width * 2.6f).toInt().coerceAtLeast(1)))
                        drawText(tl, topLeft = Offset(sk.cx * size.width - tl.size.width / 2f, sk.cy * size.height + sk.r * size.width + 4f))
                    }
                }
            }
            if (splitWah) {
                // The treadle rocks like a seesaw about its middle: toe up (value 0) tilts it one way, toe down the other, seen in perspective.
                val lean = 1f - 2f * wahT // +1 toe up, 0 flat, -1 toe down
                val topBmp = remember(skin.top) { skin.top!!.asAndroidBitmap() }
                val paint = remember { android.graphics.Paint(android.graphics.Paint.FILTER_BITMAP_FLAG or android.graphics.Paint.ANTI_ALIAS_FLAG) }
                Canvas(Modifier.matchParentSize()) {
                    // The treadle seen from above while it rocks: the end that goes away narrows and the whole plate gets a little shorter,
                    // so it only ever shrinks inside the chassis. Drawn as a warped mesh, rows from the toe (top) to the heel.
                    val rows = 24
                    val verts = FloatArray((rows + 1) * 2 * 2)
                    val c = WAH_REST_H - WAH_SHORTEN * kotlin.math.abs(lean)
                    val pv = skin.pivotY
                    for (r in 0..rows) {
                        val v = r / rows.toFloat()
                        val narrow = WAH_REST_W - WAH_NARROW * 0.5f * (kotlin.math.abs(lean) + WAH_TILT_SIGN * lean * (2f * v - 1f))
                        val y = (pv + (v - pv) * c) * size.height
                        val x0 = size.width * (0.5f - 0.5f * narrow)
                        val x1 = size.width * (0.5f + 0.5f * narrow)
                        verts[r * 4] = x0; verts[r * 4 + 1] = y; verts[r * 4 + 2] = x1; verts[r * 4 + 3] = y
                    }
                    paint.colorFilter = if (on) null else android.graphics.PorterDuffColorFilter(android.graphics.Color.argb(115, 0, 0, 0), android.graphics.PorterDuff.Mode.SRC_ATOP)
                    drawIntoCanvas { it.nativeCanvas.drawBitmapMesh(topBmp, 1, rows, verts, 0, null, 0, paint) }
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
            if (box.width > 0 && graphicEq) {
                val fl = GenericPedal.faderLayout(faderParams.size)
                faderParams.forEachIndexed { i, fp -> EqFader(fl[i], fp, box, block, revision, isConnected, paramInfo, onSetFloat) }
            }
            if (box.width > 0) spec.knobs.forEachIndexed { k, sk ->
                val pi = assign[k] ?: return@forEachIndexed
                val p = floats[pi]
                SkinKnobView(sk, skin, box, block, p, revision, isConnected, paramInfo, onSetFloat)
            }
          }
            if (wahPos != null && !splitWah) Canvas(Modifier.matchParentSize()) {
                // The treadle's front edge shows as a black band along the top when the toe is up, and the face catches the light.
                val bandH = size.height * WAH_BAND * (1f - wahT)
                if (bandH > 1f) {
                    drawRoundRect(Color(0xFF0B0B0C), Offset(0f, 0f), androidx.compose.ui.geometry.Size(size.width, bandH + 2f),
                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(size.width * 0.04f, size.width * 0.04f))
                    val bump = androidx.compose.ui.geometry.Size(size.width * 0.07f, (bandH * 0.12f).coerceAtLeast(2f))
                    drawRect(Color(0xFFE8E8E8), Offset(size.width * 0.2f, bandH * 0.1f), bump)
                    drawRect(Color(0xFFE8E8E8), Offset(size.width * 0.73f, bandH * 0.1f), bump)
                    drawRect(
                        androidx.compose.ui.graphics.Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.20f * (1f - wahT)), Color.Transparent), startY = bandH, endY = size.height * 0.6f),
                        Offset(0f, bandH), androidx.compose.ui.geometry.Size(size.width, size.height * 0.6f - bandH), blendMode = BlendMode.Plus
                    )
                }
            }
        } }
        if (wahPos != null) {
            Row(
                Modifier.align(Alignment.CenterHorizontally).widthIn(max = minOf(330.dp, maxPedalH * aspect + 40.dp)).fillMaxWidth().height(androidx.compose.foundation.layout.IntrinsicSize.Min),
                horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically
            ) {
                pedal(Modifier.weight(1f))
                WahStrip(wahT, Modifier.width(30.dp).fillMaxHeight().testTag("wah_strip"))
            }
        } else pedal(Modifier.align(Alignment.CenterHorizontally).widthIn(max = minOf(360.dp, maxPedalH * aspect)).fillMaxWidth())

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
                                label = p.name.removeSuffix("State"), value = shown, range = range, enabled = isConnected, style = light,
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
        val iw = skin.cropFrom.width; val ih = skin.cropFrom.height
        val srcR = sk.srcR * iw
        val srcX = (sk.srcCx * iw - srcR).toInt(); val srcY = (sk.srcCy * ih - srcR).toInt()
        val side = (srcR * 2).toInt()
        clipPath(circle) {
            rotate(Skins.rotation(frac, sk.bakedDeg), pivot = centre) {
                drawImage(
                    skin.cropFrom,
                    srcOffset = androidx.compose.ui.unit.IntOffset(srcX.coerceAtLeast(0), srcY.coerceAtLeast(0)),
                    srcSize = IntSize(side.coerceAtMost(iw), side.coerceAtMost(ih)),
                    dstSize = IntSize(size.width.toInt(), size.height.toInt())
                )
            }
        }
    }
}


/** One slider of a graphic equaliser: a slot with a silver cap; touching or dragging puts the cap where the finger is. */
@Composable
private fun EqFader(
    f: GenericPedal.Fader, p: PresetCodec.Param, box: IntSize, block: PresetCodec.Block,
    revision: Int, isConnected: Boolean, paramInfo: Map<String, ParamInfo>, onSetFloat: (String, String, Float) -> Unit
) {
    val v0 = p.record.asFloat
    val range = paramInfo[(block.flow ?: block.symbol) + "." + p.name]?.sliderRange(v0) ?: (0f..1f)
    var shown by remember(block.symbol, p.name, revision) { mutableFloatStateOf(v0) }
    val latest by rememberUpdatedState(shown)
    val d = LocalDensity.current
    val sx = box.width / GenericPedal.W
    val sy = box.height / GenericPedal.H
    val wPx = f.lane * sx
    val hPx = (GenericPedal.FADER_BOTTOM - GenericPedal.FADER_TOP) * sy
    val name = p.name.removeSuffix("State")
    val span = range.endInclusive - range.start
    val frac = if (span > 0f) ((shown - range.start) / span).coerceIn(0f, 1f) else 0f
    val capH = hPx * 0.1f
    fun valueAt(y: Float): Float {
        val t = 1f - ((y - capH / 2f) / (hPx - capH)).coerceIn(0f, 1f)
        return range.start + t * span
    }
    Canvas(
        Modifier
            .offset { androidx.compose.ui.unit.IntOffset(((f.cx - f.lane / 2f) * sx).toInt(), (GenericPedal.FADER_TOP * sy).toInt()) }
            .size(with(d) { wPx.toDp() }, with(d) { hPx.toDp() })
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
            .testTag("fader_$name")
            .pointerInput(isConnected, range) {
                if (!isConnected) return@pointerInput
                detectVerticalDragGestures(
                    onDragStart = { o -> shown = valueAt(o.y) },
                    onDragEnd = { p.record.setFloat(latest); onSetFloat(block.symbol, p.name, latest) },
                    onDragCancel = { p.record.setFloat(latest); onSetFloat(block.symbol, p.name, latest) }
                ) { change, _ -> change.consume(); shown = valueAt(change.position.y) }
            }
    ) {
        val slotW = size.width * 0.14f
        val slotX = (size.width - slotW) / 2f
        val dark = Color(0xFF15171A)
        // Scale ticks, then the slot.
        for (i in 0..10) {
            val y = capH / 2f + (size.height - capH) * i / 10f
            val len = if (i == 5) size.width * 0.5f else size.width * 0.28f
            drawLine(dark.copy(alpha = 0.55f), Offset((size.width - len) / 2f, y), Offset((size.width + len) / 2f, y), 1.5f)
        }
        drawRoundRect(dark, Offset(slotX, 0f), androidx.compose.ui.geometry.Size(slotW, size.height), androidx.compose.ui.geometry.CornerRadius(slotW / 2f))
        // The cap.
        val cy = capH / 2f + (size.height - capH) * (1f - frac)
        val capTop = cy - capH / 2f
        drawRoundRect(Color.Black.copy(alpha = 0.45f), Offset(size.width * 0.06f, capTop + 3f), androidx.compose.ui.geometry.Size(size.width * 0.88f, capH), androidx.compose.ui.geometry.CornerRadius(6f))
        drawRoundRect(
            Brush.verticalGradient(listOf(Color(0xFFF4F5F7), Color(0xFFB9BDC4), Color(0xFFE6E8EB)), startY = capTop, endY = capTop + capH),
            Offset(size.width * 0.06f, capTop), androidx.compose.ui.geometry.Size(size.width * 0.88f, capH), androidx.compose.ui.geometry.CornerRadius(6f)
        )
        drawLine(dark, Offset(size.width * 0.14f, cy), Offset(size.width * 0.86f, cy), 3f, StrokeCap.Round)
    }
}


/** Height of the treadle's front edge, as a fraction of the picture, when the toe is fully up (value 0). */
private const val WAH_BAND = 0.13f

/** How much shorter the treadle looks (from above) with the toe fully up, for the two-part wahs. */
/** How much the far end of the treadle narrows, and how much shorter the whole plate gets, at full tilt (fractions). */
private const val WAH_NARROW = 0.07f
private const val WAH_SHORTEN = 0.015f

/** The treadle at rest is drawn a little smaller than the supplied art, so it sits inside the chassis and leaves the logo plate visible. */
private const val WAH_REST_W = 0.97f
private const val WAH_REST_H = 0.95f

/** +1 or -1: which end narrows when the toe is up (+1: the heel end). */
private const val WAH_TILT_SIGN = 1f

/** The strip beside a wah: a column of cyan LED segments that fills from the bottom, with the value (0-100) under it. */
@Composable
private fun WahStrip(t: Float, modifier: Modifier) {
    val cyan = Color(0xFF2CC7F5)
    val dark = Color(0xFF222A33)
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Canvas(Modifier.weight(1f).width(12.dp)) {
            val n = 13
            val gap = size.height * 0.018f
            val h = (size.height - gap * (n - 1)) / n
            for (i in 0 until n) {                                   // i = 0 is the bottom segment
                val top = size.height - (i + 1) * h - i * gap
                val lit = t * n > i + 0.25f
                if (lit) drawRoundRect(cyan.copy(alpha = 0.25f), Offset(-3f, top - 2f), androidx.compose.ui.geometry.Size(size.width + 6f, h + 4f), cornerRadius = androidx.compose.ui.geometry.CornerRadius(5f, 5f))
                drawRoundRect(if (lit) cyan else dark, Offset(0f, top), androidx.compose.ui.geometry.Size(size.width, h), cornerRadius = androidx.compose.ui.geometry.CornerRadius(3f, 3f))
            }
        }
        Text("${(t * 100f).roundToInt()}", color = cyan, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(top = 4.dp))
    }
}
