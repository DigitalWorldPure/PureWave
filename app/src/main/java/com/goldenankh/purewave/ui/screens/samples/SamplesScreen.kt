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

package com.goldenankh.purewave.ui.screens.samples

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.goldenankh.domain.model.common.RGBColor
import com.goldenankh.domain.model.sample.Sample
import com.goldenankh.domain.model.sample.SampleIcon
import com.goldenankh.purewave.R
import com.goldenankh.purewave.ui.components.list.CommonList
import com.goldenankh.purewave.ui.components.list.CommonListItem
import com.goldenankh.purewave.ui.uistate.samples.SamplesUiState
import com.goldenankh.purewave.ui.screens.samples.preview.PreviewSamplesViewModel
import com.goldenankh.purewave.ui.screens.samples.preview.SamplesUiPreviewParameterProvider
import com.goldenankh.purewave.ui.theme.PureWaveTheme
import com.goldenankh.purewave.viewmodel.samples.SamplesViewModel
import com.goldenankh.purewave.viewmodel.samples.SamplesViewModelImpl

@Composable
fun SamplesScreen(
    onMenuClick: () -> Unit,
    onAddClick: () -> Unit,
    onBackClick: () -> Unit,
    onSampleClick: (Long) -> Unit,
    onEditClick: (Long) -> Unit,
    onDeleteClick: (Long, String) -> Unit,
    editMode: Boolean = true,
    viewModel: SamplesViewModel = if (LocalInspectionMode.current) {
        PreviewSamplesViewModel(
            SamplesUiState(listOf(
                Sample(0L, "Bass 1", SampleIcon.MUSIC, RGBColor(100,0,0), null, 100.0),
                Sample(1L, "Guitar", SampleIcon.GUITAR, RGBColor(0,150,0), null, 500.0)
            ))
        )
    }
    else {
        hiltViewModel<SamplesViewModelImpl>()
    }
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val configuration = LocalConfiguration.current

    LaunchedEffect(configuration.orientation) {
        focusManager.clearFocus(force = true)
        keyboardController?.hide()
    }

    CommonList(
        title = stringResource(R.string.samples_header),
        items = state.samples,
        searchQuery = state.searchQuery,
        onSearchQueryChange = viewModel::setSearchQuery,
        onMenuClick = onMenuClick,
        onAddClick = onAddClick,
        onBackClick = onBackClick,
        editMode = editMode
    ) { sample ->
        CommonListItem(
            title = sample.name,
            onClick = {
                onSampleClick(sample.id)
            },
            onEditClick = {
                onEditClick(sample.id)
            },
            onDeleteClick = {
                onDeleteClick(sample.id, sample.name)
            },
            editMode = editMode
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun SamplesScreenPreview(
    @PreviewParameter(SamplesUiPreviewParameterProvider::class)
    samplesUiState: SamplesUiState
) {
    PureWaveTheme {
        SamplesScreen(
            {},
            {},
            {},
            { _ -> },
            { _ -> },
            { _, _ -> },
            viewModel = PreviewSamplesViewModel(samplesUiState)
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun SamplesScreenSelectPreview(
    @PreviewParameter(SamplesUiPreviewParameterProvider::class)
    samplesUiState: SamplesUiState
) {
    PureWaveTheme {
        SamplesScreen(
            {},
            {},
            {},
            { _ -> },
            { _ -> },
            { _, _ -> },
            editMode = false,
            viewModel = PreviewSamplesViewModel(samplesUiState)
        )
    }
}