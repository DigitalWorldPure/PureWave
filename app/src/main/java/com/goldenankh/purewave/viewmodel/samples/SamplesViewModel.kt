package com.goldenankh.purewave.viewmodel.samples

import com.goldenankh.purewave.ui.components.uistate.samples.SamplesUiState
import kotlinx.coroutines.flow.StateFlow

interface SamplesViewModel {
    val uiState: StateFlow<SamplesUiState>

    fun setSearchQuery(value: String)
    fun delete(id: Long)
}