package com.goldenankh.purewave.viewmodel.tracks

import com.goldenankh.domain.model.AddSelection
import com.goldenankh.domain.model.DragSession
import com.goldenankh.domain.model.DropTarget
import com.goldenankh.domain.model.TrackRow
import com.goldenankh.domain.model.TracksData
import com.goldenankh.purewave.ui.uistate.selectedSample.SelectedSampleUiState
import kotlinx.coroutines.flow.StateFlow

interface TracksListViewModel {
    val tracksDataState: StateFlow<TracksData>
    val loadingState: StateFlow<Boolean>
    val moveBlockDragSessionState: StateFlow<DragSession?>
    val moveBlockDropTargetState: StateFlow<DropTarget?>
    val addSelectionState: StateFlow<AddSelection?>
    val selectedSampleUiState: StateFlow<SelectedSampleUiState?>

    fun updateTracks(newTracks: List<TrackRow>)
    fun addBlockAt(
        positionX: Float,
        positionY: Float,
        scrollX: Float,
        scrollY: Float
    )
    fun addBlocksInSelection()
    fun removeBlockAt(
        positionX: Float,
        positionY: Float,
        scrollX: Float,
        scrollY: Float
    )
    fun moveBlock(
        blockId: String,
        sourceRowIndex: Int,
        targetRowIndex: Int,
        targetGapIndex: Int,
        targetIsSourceBlockGap: Boolean,
        dropOffset: Float,
    )
    fun onStartDragBlock(
        startPositionX: Float,
        startPositionY: Float,
        scrollX: Float,
        scrollY: Float
    )
    fun updateDragBlockSessionPosition(
        dragAmountX: Float,
        dragAmountY: Float
    )
    fun onEndDragBlock()
    fun startAddItemsBySelection(
        positionX: Float,
        positionY: Float,
        scrollX: Float,
        scrollY: Float
    )
    fun updateDragAndDropBlock(
        scrollX: Float,
        scrollY: Float,
    )
    fun updateAddSelectionArea(
        positionX: Float,
        scrollX: Float
    )
    fun updateAddSelectionCurrent(
        currentX: Float
    )
    fun clearAddSelection()
}