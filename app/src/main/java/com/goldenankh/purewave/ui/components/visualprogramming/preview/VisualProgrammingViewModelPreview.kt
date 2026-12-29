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

package com.goldenankh.purewave.ui.components.visualprogramming.preview

import androidx.compose.ui.geometry.Offset
import com.goldenankh.domain.model.visualprogramming.BlockType
import com.goldenankh.domain.model.visualprogramming.GraphConnection
import com.goldenankh.domain.model.visualprogramming.PortAnchor
import com.goldenankh.domain.model.visualprogramming.factory.BlockCatalogImpl
import com.goldenankh.domain.model.visualprogramming.factory.BlockFactory
import com.goldenankh.purewave.ui.uistate.samples.VisualProgrammingUiState
import com.goldenankh.purewave.viewmodel.samples.VisualProgrammingViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class VisualProgrammingViewModelPreview: VisualProgrammingViewModel {
    private val blockCatalog = BlockCatalogImpl()

    val blocks = listOfNotNull(
        blockCatalog.initialOutput.create(OUTPUT_BLOCK_ID, INITIAL_OUTPUT_LOCATION_X, INITIAL_OUTPUT_LOCATION_Y),
        blockCatalog.userBlocks.firstOrNull { it.definition.type == BlockType.SINE_WAVE }?.create(OUTPUT_SINE_ID, INITIAL_SINE_LOCATION_X, INITIAL_SINE_LOCATION_Y),
        blockCatalog.userBlocks.firstOrNull { it.definition.type == BlockType.DURATION }?.create(DURATION_SINE_ID, INITIAL_DURATION_LOCATION_X, INITIAL_DURATION_LOCATION_Y)?.copy(
            values = mapOf("duration" to "7256" )
        )
    )

    override val uiState: StateFlow<VisualProgrammingUiState> = MutableStateFlow(
        VisualProgrammingUiState(
            blocks = blocks,
            connections = blocks.firstOrNull()?.let { targetBlock ->
                blocks.getOrNull(2)?.let { sourceBlock ->
                    listOf(
                        GraphConnection(
                            CONNECTION_ID,
                            sourceBlock.id,
                            sourceBlock.definition.outputs.firstOrNull()?.id ?: "",
                            targetBlock.id,
                            targetBlock.definition.inputs.firstOrNull()?.id ?: ""
                        )
                    )
                }
            }?: listOf()
        )
    )

    override fun addBlock(
        factory: BlockFactory,
        position: Offset
    ) {}

    override fun updateBlockValue(
        blockId: String,
        key: String,
        value: String
    ) {}

    override fun removeBlock(blockId: String) {}

    override fun moveBlockBy(blockId: String, delta: Offset) {}

    override fun connect(
        source: PortAnchor,
        target: PortAnchor
    ) {}

    override fun removeInputConnection(blockId: String, portId: String) {}

    override fun search(query: String) {}

    override fun resetSearch() {}

    private companion object {
        const val INITIAL_SINE_LOCATION_X = 30f
        const val INITIAL_SINE_LOCATION_Y = 20f
        const val INITIAL_OUTPUT_LOCATION_X = 90f
        const val INITIAL_OUTPUT_LOCATION_Y = 190f

        const val INITIAL_DURATION_LOCATION_X = 60f
        const val INITIAL_DURATION_LOCATION_Y = 430f
        const val OUTPUT_BLOCK_ID = "output-0"

        const val OUTPUT_SINE_ID = "sine_1"

        const val DURATION_SINE_ID = "duration_1"

        const val CONNECTION_ID = "connection_1"
    }
}