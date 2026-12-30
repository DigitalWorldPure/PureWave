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

import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.LocalMinimumInteractiveComponentSize
import androidx.compose.material3.Surface
import androidx.compose.material3.VerticalDragHandle
import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.material3.adaptive.layout.PaneExpansionAnchor
import androidx.compose.material3.adaptive.layout.rememberPaneExpansionState
import androidx.compose.material3.adaptive.navigation3.ListDetailSceneStrategy
import androidx.compose.material3.adaptive.navigation3.rememberListDetailSceneStrategy
import androidx.compose.material3.windowsizeclass.ExperimentalMaterial3WindowSizeClassApi
import androidx.compose.material3.windowsizeclass.WindowSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.scene.DialogSceneStrategy
import androidx.navigation3.ui.NavDisplay
import com.goldenankh.domain.model.common.RGBColor
import com.goldenankh.purewave.R
import com.goldenankh.purewave.ui.components.colorpicker.ColorPickerDialog
import com.goldenankh.purewave.ui.components.dialog.ConfirmDeleteDialog
import com.goldenankh.purewave.ui.components.list.CommonPlaceholder
import com.goldenankh.purewave.ui.routing.AdaptiveSamplesRoute
import com.goldenankh.purewave.ui.routing.AdaptiveSamplesRoute.*
import com.goldenankh.purewave.ui.screens.samples.preview.SamplesMainViewModelPreview
import com.goldenankh.purewave.ui.theme.PureWaveTheme
import com.goldenankh.purewave.ui.tools.rememberRgbColor
import com.goldenankh.purewave.ui.tools.rememberTypedNavBackStack
import com.goldenankh.purewave.viewmodel.samples.SamplesMainViewModel
import com.goldenankh.purewave.viewmodel.samples.SamplesMainViewModelImpl

@OptIn(ExperimentalMaterial3AdaptiveApi::class)
@Composable
fun AdaptiveSamplesScreen(
    isTablet: Boolean,
    windowSizeClass: WindowSizeClass,
    openMenuAction: () -> Unit,
    viewModel: SamplesMainViewModel = if (LocalInspectionMode.current) {
        SamplesMainViewModelPreview()
    }
    else {
        hiltViewModel<SamplesMainViewModelImpl>()
    }
) {
    val backStack = rememberTypedNavBackStack<AdaptiveSamplesRoute>(SamplesRoute)
    val dialogStrategy = remember { DialogSceneStrategy<Any>() }
    val paneExpansionState = rememberPaneExpansionState(
        anchors = listOf(
            PaneExpansionAnchor.Offset.fromStart(280.dp), // Min list width
            PaneExpansionAnchor.Proportion(0.5f),         // Center
            PaneExpansionAnchor.Offset.fromEnd(320.dp)    // Min details width
        ),
        initialAnchoredIndex = 0 // Start from first anchor value (280.dp)
    )
    val listDetailStrategy = rememberListDetailSceneStrategy<Any>(
        paneExpansionState = paneExpansionState,
        paneExpansionDragHandle = { state ->
            val interactionSource = remember { MutableInteractionSource() }
            VerticalDragHandle(
                modifier = Modifier.paneExpansionDraggable(
                    state = state,
                    minTouchTargetSize = LocalMinimumInteractiveComponentSize.current,
                    interactionSource = interactionSource
                ),
                interactionSource = interactionSource
            )
        }
    )

    var selectedColor by rememberRgbColor {
        mutableStateOf(null)
    }

    fun closeEditSample() {
        backStack.removeAll { it is SampleRoute || it is SampleEditProgramRoute }
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = PureWaveTheme.colorScheme.tertiaryContainer) {
        NavDisplay(
            backStack = backStack,
            onBack = { backStack.removeLastOrNull() },
            entryDecorators = listOf(
                rememberSaveableStateHolderNavEntryDecorator(),
                rememberViewModelStoreNavEntryDecorator()
            ),
            sceneStrategies = listOf(dialogStrategy, listDetailStrategy),
            entryProvider = entryProvider {
                entry<SamplesRoute>(
                    metadata = ListDetailSceneStrategy.listPane(
                        detailPlaceholder = {
                            CommonPlaceholder(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(PureWaveTheme.colorScheme.background),
                                text = stringResource(R.string.sample_placeholder)
                            )
                        }
                    )) {
                    SamplesScreen(
                        onMenuClick = openMenuAction,
                        onAddClick = {
                            selectedColor = null
                            closeEditSample()
                            backStack.add(SampleRoute(null))
                        },
                        onSampleClick = { id ->
                            selectedColor = null
                            closeEditSample()
                            backStack.add(SampleRoute(id))
                        },
                        onBackClick = {},
                        onEditClick = { id ->
                            selectedColor = null
                            closeEditSample()
                            backStack.add(SampleRoute(id))
                        },
                        onDeleteClick = { id, name ->
                            backStack.add(ConfirmRemoveRoute(id, name))
                        }
                    )
                }
                entry<SampleRoute>(metadata = ListDetailSceneStrategy.detailPane()) { data ->
                    if (isTablet) {
                        SampleTabletScreen(
                            sampleId = data.id,
                            selectedColor = selectedColor,
                            windowSizeClass = windowSizeClass,
                            onBack = {
                                backStack.removeLastOrNull()
                            },
                            onEditProgram = { sampleId ->
                                backStack.add(SampleEditProgramRoute(sampleId))
                            },
                            onEditColor = { color ->
                                backStack.add(SelectSampleColorRoute(color))
                            }
                        )
                    } else {
                        SampleScreen(
                            sampleId = data.id,
                            selectedColor = selectedColor,
                            onBack = {
                                backStack.removeLastOrNull()
                            },
                            onEditProgram = { sampleId ->
                                backStack.add(SampleEditProgramRoute(sampleId))
                            },
                            onEditColor = { color ->
                                backStack.add(SelectSampleColorRoute(color))
                            }
                        )
                    }
                }
                entry<SampleEditProgramRoute> { data ->
                    SampleEditProgramScreen(
                        sampleId = data.id,
                        onBack = {
                            backStack.removeLastOrNull()
                        }
                    )
                }
                entry<ConfirmRemoveRoute>(metadata = DialogSceneStrategy.dialog()) { data ->
                    ConfirmDeleteDialog(
                        title = data.name,
                        onConfirm = {
                            viewModel.delete(data.id)
                            // If the sample you are deleting is currently being edited, close it
                            backStack.removeIf { it is SampleRoute && it.id == data.id }
                            // Close dialog
                            backStack.removeLastOrNull()
                        },
                        onDismiss = {
                            backStack.removeLastOrNull()
                        }
                    )
                }
                entry<SelectSampleColorRoute>(metadata = DialogSceneStrategy.dialog()) { data ->
                    ColorPickerDialog(
                        initialColor = with(data.initialColor) { Color(r, g, b) },
                        windowSizeClass = windowSizeClass,
                        onDismiss = {
                            backStack.removeLastOrNull()
                        },
                        onColorSelected = {
                            selectedColor = RGBColor(
                                (255 * it.red).toInt(),
                                (255 * it.green).toInt(),
                                (255 * it.blue).toInt()
                            )
                        }
                    )
                }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3WindowSizeClassApi::class)
@Preview
@Composable
fun AdaptiveSamplesScreenPreview() {
    PureWaveTheme {
        AdaptiveSamplesScreen(
            isTablet = false,
            windowSizeClass = WindowSizeClass.calculateFromSize(DpSize(320.dp, 500.dp)),
            openMenuAction = {}
        )
    }
}

@OptIn(ExperimentalMaterial3WindowSizeClassApi::class)
@Preview(device = "spec:width=512dp,height=1024dp,orientation=landscape")
@Composable
fun AdaptiveSamplesScreenTabletPreview() {
    PureWaveTheme {
        AdaptiveSamplesScreen(
            isTablet = true,
            windowSizeClass = WindowSizeClass.calculateFromSize(DpSize(320.dp, 500.dp)),
            openMenuAction = {}
        )
    }
}