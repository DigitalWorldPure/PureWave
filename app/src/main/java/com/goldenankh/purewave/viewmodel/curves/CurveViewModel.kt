package com.goldenankh.purewave.viewmodel.curves

import com.goldenankh.purewave.ui.uistate.curves.CurveUiState
import kotlinx.coroutines.flow.StateFlow

interface CurveViewModel {
    fun setName(value: String)
    fun save()
    fun onSaveHandled()
    val uiState: StateFlow<CurveUiState>
}