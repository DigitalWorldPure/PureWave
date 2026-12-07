package com.goldenankh.purewave.ui.screens.samples.preview

import com.goldenankh.purewave.ui.components.uistate.samples.SamplesUiState
import com.goldenankh.purewave.viewmodel.samples.SamplesViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class PreviewSamplesViewModel(samplesUiState: SamplesUiState) : SamplesViewModel {
    override val uiState: StateFlow<SamplesUiState> = MutableStateFlow(samplesUiState)
    override fun setSearchQuery(value: String) {}
    override fun delete(id: Long) {}
}