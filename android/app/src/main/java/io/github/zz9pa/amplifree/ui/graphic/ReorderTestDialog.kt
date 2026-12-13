package io.github.zz9pa.amplifree.ui.graphic

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import io.github.zz9pa.amplifree.R

/**
 * An experiment, not a finished feature: move blocks of the signal chain up or down, then store the tone in a
 * slot of your choice, load it back and see which order the amp reports. It overwrites that slot (Undo restores it).
 */
@Composable
fun ReorderTestDialog(
    blocks: List<String>,
    slotCount: Int,
    suggestedSlot: Int?,
    initialOrder: List<String>? = null,
    onRun: (slot: Int, order: List<String>) -> Unit,
    onDismiss: () -> Unit
) {
    var order by remember { mutableStateOf(initialOrder ?: blocks) }
    var slotText by remember { mutableStateOf(suggestedSlot?.toString().orEmpty()) }
    val slot = slotText.toIntOrNull()?.takeIf { it in 0 until slotCount }
    fun move(i: Int, d: Int) {
        val j = i + d
        if (j !in order.indices) return
        order = order.toMutableList().also { val t = it[i]; it[i] = it[j]; it[j] = t }
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.reorder_title)) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(stringResource(R.string.reorder_warning), modifier = Modifier.padding(bottom = 6.dp))
                order.forEachIndexed { i, sym ->
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Text("${i + 1}. " + BlockInfo.caption(sym), modifier = Modifier.weight(1f))
                        TextButton(onClick = { move(i, -1) }, enabled = i > 0, modifier = Modifier.testTag("reorder_up_$i")) { Text("▲") }
                        TextButton(onClick = { move(i, 1) }, enabled = i < order.size - 1, modifier = Modifier.testTag("reorder_down_$i")) { Text("▼") }
                    }
                }
                OutlinedTextField(
                    value = slotText, onValueChange = { slotText = it.filter(Char::isDigit).take(3) },
                    label = { Text(stringResource(R.string.reorder_slot, slotCount - 1)) },
                    supportingText = {
                        Text(stringResource(when {
                            slot == null -> R.string.reorder_need_slot
                            order == blocks -> R.string.reorder_need_change
                            else -> R.string.reorder_ready
                        }))
                    },
                    singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp).testTag("reorder_slot")
                )
            }
        },
        confirmButton = {
            TextButton(onClick = { slot?.let { onRun(it, order) } }, enabled = slot != null && order != blocks,
                modifier = Modifier.testTag("reorder_run")) { Text(stringResource(R.string.reorder_run)) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.reorder_cancel)) } }
    )
}
