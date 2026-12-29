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

package com.goldenankh.purewave.ui.screens.tracks

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.goldenankh.purewave.ui.routing.TracksRootRoute
import com.goldenankh.purewave.ui.routing.TracksRootRoute.*
import com.goldenankh.purewave.ui.screens.samples.SamplesScreen
import com.goldenankh.purewave.ui.screens.tracks.preview.TracksRootViewModelPreview
import com.goldenankh.purewave.ui.theme.PureWaveTheme
import com.goldenankh.purewave.ui.tools.rememberTypedNavBackStack
import com.goldenankh.purewave.viewmodel.tracks.TracksRootViewModel
import com.goldenankh.purewave.viewmodel.tracks.TracksRootViewModelImpl

@Composable
fun TracksRootScreen(
    onMenuClick: () -> Unit = {},
    viewModel: TracksRootViewModel = if (LocalInspectionMode.current) {
        TracksRootViewModelPreview()
    }
    else {
        hiltViewModel<TracksRootViewModelImpl>()
    }
) {
    val backStack = rememberTypedNavBackStack<TracksRootRoute>(TracksRoute)

    NavDisplay(
        backStack = backStack,
        onBack = { backStack.removeLastOrNull() },
        entryDecorators = listOf(
            rememberSaveableStateHolderNavEntryDecorator(),
            rememberViewModelStoreNavEntryDecorator()
        ),
        entryProvider = entryProvider {
            entry(TracksRoute) {
                TracksScreen(
                    onMenuClick = onMenuClick,
                    onSelectSample = {
                        backStack.add(SelectSamplesRoute)
                    }
                )
            }

            entry(SelectSamplesRoute) {
                SamplesScreen(
                    onMenuClick = {},
                    onAddClick = {},
                    onSampleClick = { id ->
                        viewModel.setSelectedSampleUseCase(id)
                        backStack.removeLastOrNull()
                    },
                    onBackClick = {
                        backStack.removeLastOrNull()
                    },
                    onEditClick = {},
                    onDeleteClick = { _, _ -> },
                    editMode = false
                )
            }
        })
}

@Preview(showBackground = true)
@Composable
fun TracksRootScreenPreview() {
    PureWaveTheme {
        TracksRootScreen()
    }
}