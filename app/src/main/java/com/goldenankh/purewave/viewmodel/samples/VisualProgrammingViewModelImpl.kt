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

package com.goldenankh.purewave.viewmodel.samples

import androidx.compose.ui.geometry.Offset
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.goldenankh.domain.model.visualprogramming.GraphConnection
import com.goldenankh.domain.model.visualprogramming.PortAnchor
import com.goldenankh.domain.model.visualprogramming.PortDirection
import com.goldenankh.domain.model.visualprogramming.factory.BlockCatalog
import com.goldenankh.domain.model.visualprogramming.factory.BlockFactory
import com.goldenankh.domain.usecases.visualprogramming.SearchBlockUseCase
import com.goldenankh.purewave.ui.components.uistate.samples.VisualProgrammingUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class VisualProgrammingViewModelImpl @Inject constructor(
    private val searchBlockUseCase: SearchBlockUseCase,
    catalog: BlockCatalog
) : ViewModel(), VisualProgrammingViewModel {

    private val _uiState = MutableStateFlow(VisualProgrammingUiState(
        blocks = listOf(catalog.initialOutput.create(OUTPUT_BLOCK_ID, INITIAL_OUTPUT_LOCATION_X, INITIAL_OUTPUT_LOCATION_Y)))
    )
    private val searchFlow = MutableStateFlow("")
    override val uiState = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            searchFlow
                .map(searchBlockUseCase::search)
                .flowOn(Dispatchers.IO)
                .collectLatest { search ->
                    _uiState.update { state ->
                        state.copy(groups = search)
                    }
                }
        }
    }

    override fun addBlock(factory: BlockFactory, position: Offset) {
        val id = "${factory.definition.type}-${System.nanoTime()}"
        val block = factory.create(
            id,
            position.x.coerceIn(0f, WORLD_WIDTH_DP - NODE_WIDTH),
            position.y.coerceIn(0f, WORLD_HEIGHT_DP - 200f)
        )
        _uiState.update { state -> state.copy(blocks = state.blocks + block) }
    }

    override fun updateBlockValue(blockId: String, key: String, value: String) {
        _uiState.update { state ->
            state.copy(
                blocks = state.blocks.map { block ->
                    if (block.id == blockId) {
                        block.copy(values = block.values + (key to value))
                    } else block
                }
            )
        }
    }

    override fun removeBlock(blockId: String) {
        _uiState.update { state ->
            if (state.blocks.firstOrNull { it.id == blockId }?.definition?.isProtected == true) {
                return@update state
            }

            state.copy(
                blocks = state.blocks.filterNot { it.id == blockId },
                connections = state.connections.filterNot {
                    it.fromBlockId == blockId || it.toBlockId == blockId
                }
            )
        }
    }

    override fun moveBlockBy(blockId: String, delta: Offset) {
        _uiState.update { state ->
            state.copy(
                blocks = state.blocks.map { block ->
                    if (block.id != blockId) return@map block

                    val position = block.position + delta
                    block.copy(
                        position = Offset(
                            x = position.x.coerceIn(0f, WORLD_WIDTH_DP - NODE_WIDTH),
                            y = position.y.coerceIn(0f, WORLD_HEIGHT_DP - 200f)
                        )
                    )
                }
            )
        }
    }

    override fun connect(source: PortAnchor, target: PortAnchor) {
        if (source.port.direction != PortDirection.OUTPUT) return
        if (target.port.direction != PortDirection.INPUT) return
        if (source.blockId == target.blockId) return
        if (source.port.connectionType != target.port.connectionType) return

        _uiState.update { state ->
            val sourceExists = state.blocks.any { it.id == source.blockId }
            val targetExists = state.blocks.any { it.id == target.blockId }
            if (!sourceExists || !targetExists) return@update state

            state.copy(
                connections = state.connections.filterNot {
                    it.toBlockId == target.blockId && it.toPortId == target.port.id
                } + GraphConnection(
                    id = "link-${System.nanoTime()}",
                    fromBlockId = source.blockId,
                    fromPortId = source.port.id,
                    toBlockId = target.blockId,
                    toPortId = target.port.id
                )
            )
        }
    }

    override fun removeInputConnection(blockId: String, portId: String) {
        _uiState.update { state ->
            state.copy(
                connections = state.connections.filterNot {
                    it.toBlockId == blockId && it.toPortId == portId
                }
            )
        }
    }

    override fun search(query: String) {
        searchFlow.update { query }
    }

    override fun resetSearch() {
        searchFlow.update { "" }
    }

    private companion object {
        const val INITIAL_OUTPUT_LOCATION_X = 90f
        const val INITIAL_OUTPUT_LOCATION_Y = 190f
        const val OUTPUT_BLOCK_ID = "output-0"
        const val NODE_WIDTH = 230f
        const val WORLD_WIDTH_DP = 48000f
        const val WORLD_HEIGHT_DP = 48000f
    }
}