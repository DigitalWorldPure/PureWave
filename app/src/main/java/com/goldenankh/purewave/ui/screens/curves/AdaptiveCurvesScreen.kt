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

package com.goldenankh.purewave.ui.screens.curves

import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.LocalMinimumInteractiveComponentSize
import androidx.compose.material3.Surface
import androidx.compose.material3.VerticalDragHandle
import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.material3.adaptive.layout.PaneExpansionAnchor
import androidx.compose.material3.adaptive.layout.rememberPaneExpansionState
import androidx.compose.material3.adaptive.navigation3.ListDetailSceneStrategy
import androidx.compose.material3.windowsizeclass.WindowSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.scene.DialogSceneStrategy
import androidx.navigation3.ui.NavDisplay
import androidx.compose.material3.adaptive.navigation3.rememberListDetailSceneStrategy
import androidx.compose.material3.windowsizeclass.ExperimentalMaterial3WindowSizeClassApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import com.goldenankh.purewave.R
import com.goldenankh.purewave.ui.components.dialog.ConfirmDeleteDialog
import com.goldenankh.purewave.ui.components.list.CommonPlaceholder
import com.goldenankh.purewave.ui.routing.AdaptiveCurvesRoute
import com.goldenankh.purewave.ui.routing.AdaptiveCurvesRoute.*
import com.goldenankh.purewave.ui.screens.curves.preview.CurvesMainViewModelPreview
import com.goldenankh.purewave.ui.theme.PureWaveTheme
import com.goldenankh.purewave.ui.tools.rememberTypedNavBackStack
import com.goldenankh.purewave.viewmodel.curves.CurvesMainViewModel
import com.goldenankh.purewave.viewmodel.curves.CurvesMainViewModelImpl

@OptIn(ExperimentalMaterial3AdaptiveApi::class)
@Composable
fun AdaptiveCurvesScreen(
    isTablet: Boolean,
    windowSizeClass: WindowSizeClass,
    openMenuAction: () -> Unit,
    viewModel: CurvesMainViewModel = if (LocalInspectionMode.current) {
        CurvesMainViewModelPreview()
    }
    else {
        hiltViewModel<CurvesMainViewModelImpl>()
    }
) {
    val backStack = rememberTypedNavBackStack<AdaptiveCurvesRoute>(CurvesRoute)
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

    fun closeEditCurve() {
        backStack.removeAll { it is CurveRoute || it is CurveEditorRoute }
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
                entry<CurvesRoute>(
                    metadata = ListDetailSceneStrategy.listPane(
                        detailPlaceholder = {
                            CommonPlaceholder(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(PureWaveTheme.colorScheme.background),
                                text = stringResource(R.string.curve_placeholder)
                            )
                        }
                    )) {
                    CurvesScreen(
                        onMenuClick = openMenuAction,
                        onAddClick = {
                            closeEditCurve()
                            backStack.add(CurveRoute(null))
                        },
                        onCurveClick = { id ->
                            closeEditCurve()
                            backStack.add(CurveRoute(id))
                        },
                        onEditClick = { id ->
                            closeEditCurve()
                            backStack.add(CurveRoute(id))
                        },
                        onDeleteClick = { id, name ->
                            backStack.add(ConfirmRemoveRoute(id, name))
                        }
                    )
                }
                entry<CurveRoute>(metadata = ListDetailSceneStrategy.detailPane()) { data ->
                    if (isTablet) {
                        CurveTabletScreen(
                            curveId = data.id,
                            windowSizeClass = windowSizeClass,
                            onBack = {
                                backStack.removeLastOrNull()
                            },
                            onEditCurve = { id ->
                                backStack.add(CurveEditorRoute(id))
                            }
                        )
                    } else {
                        CurveScreen(
                            curveId = data.id,
                            onBack = {
                                backStack.removeLastOrNull()
                            },
                            onEditCurve = { id ->
                                backStack.add(CurveEditorRoute(id))
                            }
                        )
                    }
                }
                entry<CurveEditorRoute> { data ->
                    CurveEditorScreen(
                        curveId = data.id,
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
                            // If the curve you are deleting is currently being edited, close it
                            backStack.removeIf { it is CurveRoute && it.id == data.id }
                            // Close dialog
                            backStack.removeLastOrNull()
                        },
                        onDismiss = {
                            backStack.removeLastOrNull()
                        }
                    )
                }
            })
    }
}

@OptIn(ExperimentalMaterial3WindowSizeClassApi::class)
@Preview
@Composable
fun AdaptiveCurvesScreenPreview() {
    PureWaveTheme {
        AdaptiveCurvesScreen(
            isTablet = false,
            windowSizeClass = WindowSizeClass.calculateFromSize(DpSize(320.dp, 500.dp)),
            openMenuAction = {}
        )
    }
}

@OptIn(ExperimentalMaterial3WindowSizeClassApi::class)
@Preview(device = "spec:width=512dp,height=1024dp,orientation=landscape")
@Composable
fun AdaptiveCurvesScreenTabletPreview() {
    PureWaveTheme {
        AdaptiveCurvesScreen(
            isTablet = true,
            windowSizeClass = WindowSizeClass.calculateFromSize(DpSize(320.dp, 500.dp)),
            openMenuAction = {}
        )
    }
}