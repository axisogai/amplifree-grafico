package io.github.zz9pa.amplifree.ui.graphic

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.zz9pa.amplifree.R
import io.github.zz9pa.amplifree.ui.components.MinTouchTarget

/**
 * The model name as a picker: tapping the name opens the list, and when the model can be changed a button on each
 * side steps to the previous / next model of the list ([onStep] gets -1 or +1).
 */
@Composable
internal fun ModelTitle(
    title: String,
    canPick: Boolean,
    color: Color,
    fontSize: TextUnit,
    weight: FontWeight,
    onPick: () -> Unit,
    onStep: (Int) -> Unit,
    modifier: Modifier = Modifier,
    centered: Boolean = false,
    maxLines: Int = 2
) {
    Row(modifier, verticalAlignment = Alignment.CenterVertically) {
        if (canPick) StepButton("\u25C0", stringResource(R.string.graphic_prev_model), color) { onStep(-1) }
        Text(
            if (canPick) "$title  \u25BE" else title,
            color = color, fontSize = fontSize, fontWeight = weight, maxLines = maxLines, overflow = TextOverflow.Ellipsis,
            textAlign = if (centered) TextAlign.Center else TextAlign.Start,
            modifier = Modifier.weight(1f).heightIn(min = MinTouchTarget).wrapContentHeight(Alignment.CenterVertically)
                .then(if (canPick) Modifier.clickable(role = Role.Button, onClick = onPick) else Modifier)
                .testTag("panel_model")
        )
        if (canPick) StepButton("\u25B6", stringResource(R.string.graphic_next_model), color) { onStep(1) }
    }
}

@Composable
private fun StepButton(symbol: String, description: String, color: Color, onClick: () -> Unit) {
    Box(
        Modifier.size(MinTouchTarget).clickable(role = Role.Button, onClick = onClick)
            .semantics { contentDescription = description }.testTag("model_step_" + symbol),
        contentAlignment = Alignment.Center
    ) { Text(symbol, color = color.copy(alpha = 0.9f), fontSize = 16.sp) }
}
