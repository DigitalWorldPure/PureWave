package com.goldenankh.purewave.viewmodel.curves

import com.goldenankh.purewave.ui.uistate.curves.CurvesUiState
import kotlinx.coroutines.flow.StateFlow

interface CurvesViewModel {
    val uiState: StateFlow<CurvesUiState>
    fun setSearchQuery(value: String)
}