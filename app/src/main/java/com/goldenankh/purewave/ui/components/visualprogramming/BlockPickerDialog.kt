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

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.goldenankh.domain.model.visualprogramming.factory.BlockCatalog
import com.goldenankh.domain.model.visualprogramming.factory.BlockFactory
import com.goldenankh.purewave.R
import com.goldenankh.purewave.tools.titleId
import com.goldenankh.purewave.ui.theme.PureWaveTheme
import kotlin.collections.groupBy

@Composable
fun BlockPickerDialog(
    query: String,
    groups: Map<String, List<BlockFactory>>,
    onQueryChange: (String) -> Unit,
    onDismiss: () -> Unit,
    onPick: (BlockFactory) -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(shape = RoundedCornerShape(14.dp), color = MaterialTheme.colorScheme.background, tonalElevation = 6.dp, modifier = Modifier.fillMaxWidth().heightIn(max = 560.dp)) {
            Column(Modifier.padding(16.dp)) {
                Text(stringResource(R.string.add_block_dialog_title), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(value = query, onValueChange = onQueryChange, modifier = Modifier.fillMaxWidth(), singleLine = true, placeholder = {
                    Text(stringResource(R.string.search_blocks), style = MaterialTheme.typography.labelSmall)
                })
                Spacer(Modifier.height(8.dp))
                LazyColumn(Modifier.weight(1f, fill = false).heightIn(max = 380.dp)) {
                    groups.forEach { (group, factories) ->
                        item {
                            Text(
                                group,
                                Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surface)
                                    .padding(horizontal = 9.dp, vertical = 7.dp),
                                fontWeight = FontWeight.Medium,
                                style = MaterialTheme.typography.bodyMedium
                            )
                            factories.forEach { factory ->
                                TextButton(
                                    onClick = { onPick(factory) },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        stringResource(factory.definition.type.titleId),
                                        Modifier.fillMaxWidth(),
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }
                    if (groups.isEmpty()) {
                        item {
                            Text(stringResource(R.string.search_blocks_empty_result), Modifier.padding(12.dp), color = Color.Gray)
                        }
                    }
                }
                TextButton(onClick = onDismiss, modifier = Modifier.align(Alignment.End)) {
                    Text(stringResource(R.string.cancel_action))
                }
            }
        }
    }
}

@Preview
@Composable
private fun BlockPickerDialogPreview() {
    PureWaveTheme {
        BlockPickerDialog(
            "",
            BlockCatalog.addable.groupBy { it.definition.group.toString() },
            {},
            {},
            {}
        )
    }
}