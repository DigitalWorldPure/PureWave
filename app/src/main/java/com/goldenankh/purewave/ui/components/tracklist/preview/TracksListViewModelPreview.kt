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

package com.goldenankh.purewave.ui.components.tracklist.preview

import com.goldenankh.domain.config.TracksSettings
import com.goldenankh.domain.model.AddSelection
import com.goldenankh.domain.model.DragSession
import com.goldenankh.domain.model.DropTarget
import com.goldenankh.domain.model.ItemPosition
import com.goldenankh.domain.model.TrackPosition
import com.goldenankh.domain.model.TrackRow
import com.goldenankh.domain.model.TracksData
import com.goldenankh.domain.model.TracksItem
import com.goldenankh.domain.model.common.RGBColor
import com.goldenankh.purewave.ui.uistate.selectedSample.SelectedSampleUiState
import com.goldenankh.purewave.viewmodel.tracks.TracksListViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class TracksListViewModelPreview(tracks: List<TrackRow> = listOf(
    TrackRow(
        id = "row-0", items = listOf(

            TracksItem.Block(
                "block-0", "Bass", 120f, RGBColor(103, 80, 164)
            ),

            TracksItem.Gap(
                "gap-0", 220f
            ),

            TracksItem.Block(
                "block-1", "Vocal", 160f, RGBColor(0, 106, 106)
            ),

            TracksItem.Gap(
                "gap-1", 700f
            )
        )
    )
)): TracksListViewModel {
    override val tracksDataState: StateFlow<TracksData> = MutableStateFlow(
        TracksData(
            tracks = tracks,
            positions = calculateTrackPositions(tracks),
            contentWidth = calculateMaxTracksWidth(tracks),
            contentHeight = calculateMaxTracksHeight(tracks)
        )
    )

    override val loadingState: StateFlow<Boolean> = MutableStateFlow(false)
    override val moveBlockDragSessionState: StateFlow<DragSession?> = MutableStateFlow(null)
    override val moveBlockDropTargetState: StateFlow<DropTarget?> = MutableStateFlow(null)
    override val addSelectionState: StateFlow<AddSelection?> = MutableStateFlow(null)
    override val selectedSampleUiState: StateFlow<SelectedSampleUiState?> = MutableStateFlow(null)

    override fun updateTracks(newTracks: List<TrackRow>) {}

    override fun addBlockAt(
        positionX: Float,
        positionY: Float,
        scrollX: Float,
        scrollY: Float
    ) {}

    override fun addBlocksInSelection() {}

    override fun removeBlockAt(
        positionX: Float,
        positionY: Float,
        scrollX: Float,
        scrollY: Float
    ) {}

    override fun moveBlock(
        blockId: String,
        sourceRowIndex: Int,
        targetRowIndex: Int,
        targetGapIndex: Int,
        targetIsSourceBlockGap: Boolean,
        dropOffset: Float
    ) {}

    override fun onStartDragBlock(
        startPositionX: Float,
        startPositionY: Float,
        scrollX: Float,
        scrollY: Float
    ) {}

    override fun updateDragBlockSessionPosition(
        dragAmountX: Float,
        dragAmountY: Float
    ) {}

    override fun onEndDragBlock() {}

    override fun startAddItemsBySelection(
        positionX: Float,
        positionY: Float,
        scrollX: Float,
        scrollY: Float
    ) {}

    override fun updateDragAndDropBlock(scrollX: Float, scrollY: Float) {}

    override fun updateAddSelectionArea(positionX: Float, scrollX: Float) {}

    override fun updateAddSelectionCurrent(currentX: Float) {}

    override fun clearAddSelection() {}

    private fun calculateTrackPositions(
        tracks: List<TrackRow>
    ): Map<String, TrackPosition> {
        val trackPositions = hashMapOf<String, TrackPosition>()
        var currentTop = 0
        tracks.forEach { track ->
            val itemPositions = hashMapOf<String, ItemPosition>()
            var currentX = 0f
            track.items.forEach { item ->
                val width = item.width
                val start = currentX
                val end = start + width

                itemPositions[item.id] = ItemPosition(
                    startX = start,
                    endX = end
                )

                currentX = end
            }
            trackPositions[track.id] = TrackPosition(
                top = currentTop,
                bottom = currentTop + TracksSettings.TRACK_HEIGHT,
                itemPositions = itemPositions
            )
            currentTop += TracksSettings.TRACK_HEIGHT
        }
        return trackPositions
    }

    private fun calculateMaxTracksWidth(
        tracks: List<TrackRow>
    ) = tracks.maxOfOrNull { track ->
        track.items.sumOf { it.width.toInt() }
    } ?: 0

    private fun calculateMaxTracksHeight(
        tracks: List<TrackRow>
    ): Int = tracks.size * TracksSettings.TRACK_HEIGHT
}