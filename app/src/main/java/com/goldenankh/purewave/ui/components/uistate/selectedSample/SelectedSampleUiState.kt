package com.goldenankh.purewave.ui.components.uistate.selectedSample

import com.goldenankh.domain.model.common.RGBColor
import com.goldenankh.domain.model.sample.SampleIcon

data class SelectedSampleUiState(
    val name: String = "",
    val icon: SampleIcon? = null,
    val color: RGBColor = RGBColor(0, 0, 0),
    val program: String? = null,
    val durationSeconds: Double = 0.0,
)