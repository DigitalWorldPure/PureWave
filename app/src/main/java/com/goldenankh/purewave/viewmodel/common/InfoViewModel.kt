package com.goldenankh.purewave.viewmodel.common

import com.goldenankh.purewave.ui.uistate.common.InfoUiState
import kotlinx.coroutines.flow.StateFlow

interface InfoViewModel {
    val uiState: StateFlow<InfoUiState>
}