/*
The MIT License

Copyright (c) 2026 DigitalWorldPure

Permission is hereby granted, free of charge, to any person obtaining a copy
of this software and associated documentation files (the "Software"), to deal
in the Software without restriction, including without limitation the rights
to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
copies of the Software, and to permit persons to whom the Software is
furnished to do so, subject to the following conditions:

The above copyright notice and this permission notice shall be included in
all copies or substantial portions of the Software.

THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN
THE SOFTWARE.
 */

package com.goldenankh.purewave.ui.components.visualprogramming

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.goldenankh.domain.model.visualprogramming.BlockDefinition
import com.goldenankh.domain.model.visualprogramming.BlockGroup
import com.goldenankh.domain.model.visualprogramming.BlockType
import com.goldenankh.domain.model.visualprogramming.GraphBlock
import com.goldenankh.domain.model.visualprogramming.PortConnectionType.SOURCE_WAVE
import com.goldenankh.domain.model.visualprogramming.PortDefinition
import com.goldenankh.domain.model.visualprogramming.PortDirection
import com.goldenankh.domain.model.visualprogramming.PortType
import com.goldenankh.domain.model.visualprogramming.factory.BlockParameterType
import com.goldenankh.domain.model.visualprogramming.factory.BlockParameterType.SineWaveIcon
import com.goldenankh.purewave.R
import com.goldenankh.purewave.ui.components.duration.DurationTextField
import com.goldenankh.purewave.ui.components.numeric.NumericValueField
import com.goldenankh.purewave.tools.titleId
import com.goldenankh.purewave.ui.theme.PureWaveTheme
import kotlin.text.toLongOrNull

@Composable
fun ProgramBlock(
    block: GraphBlock,
    incoming: Set<Pair<String, String>>,
    outgoing: Set<Pair<String, String>>,
    onValueChange: (String, String) -> Unit,
    onBlockDragStart: (Offset) -> Unit,
    onBlockDrag: (Offset) -> Unit,
    onBlockDragPointer: (Offset) -> Unit,
    onBlockDragEnd: () -> Unit,
    onDelete: () -> Unit,
    onPinDragStart: (PortDefinition) -> Unit,
    onPinDrag: (Offset, Offset) -> Unit,
    onPinDragEnd: () -> Unit,
    onPinDragCancel: () -> Unit,
    onInputPinClick: (PortDefinition) -> Unit,
    modifier: Modifier = Modifier
) {
    val definition = block.definition
    val rows = maxOf(1, definition.inputs.size, definition.outputs.size)
    var cardCoordinates by remember(block.id) { mutableStateOf<LayoutCoordinates?>(null) }
    var actionsExpanded by remember(block.id) { mutableStateOf(false) }

    Column(
        modifier
            .width(Parameters.NODE_WIDTH.dp)
            .onGloballyPositioned { cardCoordinates = it }
            .pointerInput(block.id) {
                // Start dragging a block only after a long press.
                // This gives the nested Pin gesture detector a chance to own
                // long-press drags that begin directly on an output pin.
                detectDragGesturesAfterLongPress(
                    onDragStart = { localPosition ->
                        cardCoordinates?.localToRoot(localPosition)?.let(onBlockDragStart)
                    },
                    onDrag = { change, amount ->
                        change.consume()
                        onBlockDrag(amount)
                        cardCoordinates?.localToRoot(change.position)?.let(onBlockDragPointer)
                    },
                    onDragEnd = onBlockDragEnd,
                    onDragCancel = onBlockDragEnd
                )
            }
            .clip(RoundedCornerShape(10.dp))
            .background(MaterialTheme.colorScheme.background)
            .border(1.dp, MaterialTheme.colorScheme.onBackground, RoundedCornerShape(10.dp))
    ) {
        Box(
            Modifier.fillMaxWidth().height(Parameters.HEADER_HEIGHT.dp).padding(horizontal = 10.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            Text(stringResource(definition.type.titleId), style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onBackground, maxLines = 1)
            if (!definition.isProtected) {
                Box(Modifier.align(Alignment.CenterEnd)) {
                    IconButton(
                        onClick = { actionsExpanded = true },
                        modifier = Modifier.size(34.dp)
                    ) {
                        Text("⋮", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onBackground)
                    }
                    DropdownMenu(
                        expanded = actionsExpanded,
                        onDismissRequest = { actionsExpanded = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.delete_block), color = MaterialTheme.colorScheme.error) },
                            onClick = {
                                actionsExpanded = false
                                onDelete()
                            }
                        )
                    }
                }
            }
        }

        repeat(rows) { index ->
            val input = definition.inputs.getOrNull(index)
            val output = definition.outputs.getOrNull(index)
            val parameter = definition.parameters.getOrNull(index)
            Row(Modifier.fillMaxWidth().height(
                if (parameter == null)
                    Parameters.PORT_ROW_HEIGHT.dp
                else
                    Parameters.PORT_PARAMETER_ROW_HEIGHT.dp
            ), verticalAlignment = Alignment.CenterVertically) {
                if (input != null) {
                    Pin(
                        filled = incoming.contains(block.id to input.id),
                        modifier = Modifier.size(Parameters.PORT_SIZE.dp),
                        onClick = { onInputPinClick(input) }
                    )
                } else if (parameter == null) {
                    Spacer(Modifier.width(Parameters.PORT_SIZE.dp))
                }

                if (parameter == null) {
                    Text(
                        text = (input?.type?.titleId
                            ?: output?.type?.titleId)?.let { stringResource(it) } ?: "",
                        Modifier.weight(1f).padding(horizontal = 4.dp),
                        style = MaterialTheme.typography.bodyMedium,
                        maxLines = 1, color = MaterialTheme.colorScheme.onBackground
                    )
                }
                else {
                    Row(Modifier.fillMaxWidth().weight(1f).padding(horizontal = 10.dp).padding(bottom = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                        when (parameter) {
                            is BlockParameterType.SineWaveIcon -> {
                                Image(
                                    painter = painterResource(R.drawable.ic_sine_wave),
                                    modifier = Modifier.fillMaxWidth(),
                                    contentScale = ContentScale.FillWidth,
                                    contentDescription = null
                                )
                            }

                            is BlockParameterType.RectangleWaveIcon -> {
                                Image(
                                    painter = painterResource(R.drawable.ic_square_wave),
                                    modifier = Modifier.fillMaxWidth(),
                                    contentScale = ContentScale.FillWidth,
                                    contentDescription = null
                                )
                            }

                            is BlockParameterType.TriangleWaveIcon -> {
                                Image(
                                    painter = painterResource(R.drawable.ic_triangle_wave),
                                    modifier = Modifier.fillMaxWidth(),
                                    contentScale = ContentScale.FillWidth,
                                    contentDescription = null
                                )
                            }

                            is BlockParameterType.CustomWaveIcon -> {
                                Image(
                                    painter = painterResource(R.drawable.ic_custom_wave),
                                    modifier = Modifier.fillMaxWidth(),
                                    contentScale = ContentScale.FillWidth,
                                    contentDescription = null
                                )
                            }

                            is BlockParameterType.NoiseWaveIcon -> {
                                Image(
                                    painter = painterResource(R.drawable.ic_white_noise),
                                    modifier = Modifier.fillMaxWidth(),
                                    contentScale = ContentScale.FillWidth,
                                    contentDescription = null
                                )
                            }

                            is BlockParameterType.PercentComponent -> {
                                val key = parameter.key
                                val value = block.values[key] ?: "100"
                                NumericValueField(
                                    value,
                                    { onValueChange(key, it) },
                                    suffix = "%",
                                    allowDecimal = false
                                )
                            }

                            is BlockParameterType.FloatComponent -> {
                                val key = parameter.key
                                val value = block.values[key] ?: "0.00"
                                NumericValueField(
                                    value,
                                    { onValueChange(key, it) },
                                    suffix = "",
                                    allowDecimal = true,
                                    formatTwoDecimals = true
                                )

                            }

                            is BlockParameterType.DurationComponent -> {
                                val key = parameter.key
                                val value = block.values[key]?.toLongOrNull() ?: 0
                                DurationTextField(value, { onValueChange(key, it.toString()) })
                            }

                            is BlockParameterType.KeysComponent, is BlockParameterType.CurveComponent -> Text(
                                text = "${parameter.key} (not implemented)",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                        }
                    }
                }

                if (output != null) {
                    Pin(
                        filled = outgoing.contains(block.id to output.id),
                        modifier = Modifier.size(Parameters.PORT_SIZE.dp),
                        onDragStart = { onPinDragStart(output) },
                        onDrag = onPinDrag,
                        onDragEnd = onPinDragEnd,
                        onDragCancel = onPinDragCancel
                    )
                } else {
                    Spacer(Modifier.width(Parameters.PORT_SIZE.dp))
                }
            }
        }
    }
}

@Preview
@Composable
private fun ProgramBlockPreview() {
    PureWaveTheme {
        ProgramBlock(
            GraphBlock(
                "program_block_1",
                BlockDefinition(
                    BlockType.SINE_WAVE,
                    BlockGroup.SOURCE_WAVES,
                    outputs = listOf(
                        PortDefinition(
                            "wave",
                            PortType.WAVE,
                            SOURCE_WAVE,
                            PortDirection.OUTPUT
                        )
                    ),
                    parameters = listOf(SineWaveIcon)
                ),
                Offset(10f, 50f)
            ),
            setOf(),
            setOf(),
            { _, _ -> },
            {},
            {},
            {},
            {},
            {},
            {},
            { _, _ -> },
            {},
            {},
            {}
        )
    }
}


