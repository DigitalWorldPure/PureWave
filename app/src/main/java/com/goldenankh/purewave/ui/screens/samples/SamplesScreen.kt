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
import androidx.compose.runtime.getValue
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.goldenankh.purewave.R
import com.goldenankh.purewave.ui.components.list.CommonList
import com.goldenankh.purewave.ui.components.list.CommonListItem
import com.goldenankh.purewave.ui.components.uistate.samples.SamplesUiState
import com.goldenankh.purewave.ui.screens.samples.preview.PreviewSamplesViewModel
import com.goldenankh.purewave.ui.screens.samples.preview.SamplesUiPreviewParameterProvider
import com.goldenankh.purewave.ui.theme.PureWaveTheme
import com.goldenankh.purewave.viewmodel.samples.SamplesViewModel
import com.goldenankh.purewave.viewmodel.samples.SamplesViewModelImpl
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

@Composable
fun SamplesScreen(
    onMenuClick: () -> Unit,
    onAddClick: () -> Unit,
    onBackClick: () -> Unit,
    onSampleClick: (Long) -> Unit,
    onEditClick: (Long) -> Unit,
    editMode: Boolean = true,
    viewModel: SamplesViewModel = hiltViewModel<SamplesViewModelImpl>()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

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
                viewModel.delete(sample.id)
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
            viewModel = PreviewSamplesViewModel(samplesUiState)
        )
    }
}