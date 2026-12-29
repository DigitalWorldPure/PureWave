package com.goldenankh.purewave.viewmodel.samples

import com.goldenankh.domain.model.common.RGBColor
import com.goldenankh.domain.model.sample.SampleIcon
import com.goldenankh.purewave.ui.uistate.samples.SampleUiState
import kotlinx.coroutines.flow.StateFlow

interface SampleViewModel {
    val uiState: StateFlow<SampleUiState>

    fun setName(value: String)
    fun setIcon(icon: SampleIcon?)
    fun setColor(color: RGBColor)
    fun save()
    fun onSaveHandled()
}