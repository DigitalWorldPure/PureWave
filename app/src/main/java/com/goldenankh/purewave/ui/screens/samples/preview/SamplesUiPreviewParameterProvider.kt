package com.goldenankh.purewave.ui.screens.samples.preview

import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import com.goldenankh.domain.model.common.RGBColor
import com.goldenankh.domain.model.sample.Sample
import com.goldenankh.domain.model.sample.SampleIcon
import com.goldenankh.purewave.ui.components.uistate.samples.SamplesUiState


class SamplesUiPreviewParameterProvider : PreviewParameterProvider<SamplesUiState> {
    override val values: Sequence<SamplesUiState>
        get() = sequenceOf(
            SamplesUiState(listOf(
                Sample(0L, "Bass 1", SampleIcon.MUSIC, RGBColor(100,0,0), null, 100.0),
                Sample(1L, "Guitar", SampleIcon.GUITAR, RGBColor(0,150,0), null, 500.0),
                Sample(2L, "Main Drum", SampleIcon.MUSIC, RGBColor(80,150,0), null, 340.0),
                Sample(3L, "Melody", SampleIcon.PIANO, RGBColor(0,0,200), null, 675.0),
                Sample(4L, "Vocal", SampleIcon.MICROPHONE, RGBColor(200,200,200), null, 1115.0),
                Sample(5L, "Low frequency bass", SampleIcon.MUSIC, RGBColor(0,160,220), null, 405.0),
                Sample(6L, "Hard bass", SampleIcon.MUSIC, RGBColor(15,100,68), null, 505.0),
                Sample(7L, "Additional drum", SampleIcon.MUSIC, RGBColor(0,0,120), null, 685.0),
                Sample(7L, "Energy bass", SampleIcon.MUSIC, RGBColor(180,15,15), null, 340.0)
            )),
            SamplesUiState(listOf(
                Sample(0L, "Bass 1", SampleIcon.MUSIC, RGBColor(100,0,0), null, 100.0),
                Sample(5L, "Low frequency bass", SampleIcon.MUSIC, RGBColor(0,160,220), null, 405.0),
                Sample(6L, "Hard bass", SampleIcon.MUSIC, RGBColor(15,100,68), null, 505.0),
                Sample(7L, "Energy bass", SampleIcon.MUSIC, RGBColor(180,15,15), null, 340.0)
            ), searchQuery = "bass"),
        )
}