package io.github.zz9pa.amplifree.ui.graphic

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.zz9pa.amplifree.R
import io.github.zz9pa.amplifree.bluetooth.PresetCodec
import io.github.zz9pa.amplifree.ui.ModelNames
import io.github.zz9pa.amplifree.ui.components.AmpOutlinedButton
import io.github.zz9pa.amplifree.ui.dialogs.ModelPickerDialog
import io.github.zz9pa.amplifree.ui.theme.AmpGold
import io.github.zz9pa.amplifree.ui.theme.AmpMetallicDark
import io.github.zz9pa.amplifree.ui.theme.AmpSurface
import io.github.zz9pa.amplifree.ui.theme.AmpTextSecondary

/**
 * Every amp, cabinet, effect, reverb and wah model, one at a time, with no amp connected. The panels are the
 * ones the editor uses, filled with demonstration values: the real parameters and their ranges come from the amp.
 */
@Composable
fun CatalogScreen(onClose: () -> Unit, modifier: Modifier = Modifier) {
    val kinds = listOf(
        "Amp" to R.string.catalog_amps, "StudioCab" to R.string.catalog_cabs, "FX1" to R.string.catalog_effects,
        "FX4" to R.string.catalog_reverbs, "Wah" to R.string.catalog_wahs
    )
    var kindIdx by rememberSaveable { mutableStateOf(0) }
    val symbol = kinds[kindIdx].first
    val models = remember(symbol) { catalogModels(symbol) }
    var modelIdx by rememberSaveable(symbol) { mutableStateOf(0) }
    var picking by rememberSaveable { mutableStateOf(false) }
    val n = models.size.coerceAtLeast(1)
    val index = modelIdx.coerceIn(0, n - 1)
    val model = models.getOrNull(index)

    Column(modifier.fillMaxSize().background(AmpMetallicDark).verticalScroll(rememberScrollState()).testTag("catalog")) {
        Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(stringResource(R.string.catalog_title), color = AmpGold, fontSize = 18.sp, modifier = Modifier.weight(1f))
            AmpOutlinedButton(stringResource(R.string.catalog_close), onClose, Modifier.testTag("catalog_close"))
        }
        Row(Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            kinds.forEachIndexed { i, (_, label) ->
                val sel = i == kindIdx
                Surface(
                    shape = RoundedCornerShape(20.dp), color = if (sel) AmpGold.copy(alpha = 0.25f) else AmpSurface,
                    border = BorderStroke(1.dp, if (sel) AmpGold else AmpTextSecondary.copy(alpha = 0.4f)),
                    modifier = Modifier.clickable(role = Role.Tab) { kindIdx = i }.testTag("catalog_kind_$i")
                ) { Text(stringResource(label), color = AmpTextSecondary, fontSize = 14.sp, modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)) }
            }
        }
        Text(
            stringResource(R.string.catalog_note, index + 1, models.size), color = AmpTextSecondary, fontSize = 12.sp,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
        )
        if (model != null) {
            val block = remember(symbol, model) { catalogBlock(symbol, model) }
            val enable = remember(symbol) { PresetCodec.Param("enable", PresetCodec.Record(0, PresetCodec.TYPE_BOOL, null).also { it.setBool(true) }) }
            CatalogPanel(
                block = block, enable = enable, revision = index,
                onPickModel = { picking = true },
                onStepModel = { d -> modelIdx = (index + d + n) % n }
            )
        }
    }
    if (picking) ModelPickerDialog(
        title = stringResource(kinds[kindIdx].second), current = model, options = models,
        onPick = { m -> picking = false; modelIdx = models.indexOf(m).coerceAtLeast(0) },
        onDismiss = { picking = false }, block = symbol
    )
}

/** The model names of one kind, in the order the picker lists them. */
private fun catalogModels(symbol: String): List<String> {
    val raw = when (symbol) {
        "Amp" -> ModelNames.AMPS
        "StudioCab" -> Equivalences.cabBases().map { it + "Studio57OnAxis" }
        "FX1" -> ModelNames.EFFECTS
        "FX4" -> ModelNames.REVERBS
        else -> ModelNames.WAHS
    }
    return raw.filter { it != "Bypass" }.distinct().sortedBy { ModelNames.name(it).lowercase() }
}

/** A block of [model] with a few demonstration knobs, all at the middle. */
private fun catalogBlock(symbol: String, model: String): PresetCodec.Block {
    val names = when {
        symbol == "Amp" -> listOf("Drive", "Bass", "Mid", "Treble", "Presence", "ChannelVolume")
        symbol == "StudioCab" -> emptyList()
        symbol == "Wah" -> listOf("Position", "Level")
        symbol == "FX4" -> listOf("Decay", "Tone", "PreDelay", "Mix")
        model == "L6BoostPlusEQ" -> listOf("Low", "LowMid", "Mid", "HighMid", "High")
        else -> listOf("Gain", "Tone", "Level", "Mix")
    }
    val params = names.mapIndexed { i, nm ->
        PresetCodec.Param(nm, PresetCodec.Record(i + 1, PresetCodec.TYPE_FLOAT, null).also { it.setFloat(0.5f) })
    }.toMutableList()
    return PresetCodec.Block(symbol, model, params)
}
