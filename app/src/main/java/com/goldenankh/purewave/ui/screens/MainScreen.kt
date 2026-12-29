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

package com.goldenankh.purewave.ui.screens

import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.rememberDrawerState
import androidx.compose.material3.windowsizeclass.ExperimentalMaterial3WindowSizeClassApi
import androidx.compose.material3.windowsizeclass.WindowSizeClass
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.goldenankh.purewave.ui.components.drawer.PureWaveDrawer
import com.goldenankh.purewave.ui.routing.MainRoute
import com.goldenankh.purewave.ui.routing.MainRoute.*
import com.goldenankh.purewave.ui.screens.curves.AdaptiveCurvesScreen
import com.goldenankh.purewave.ui.screens.samples.AdaptiveSamplesScreen
import com.goldenankh.purewave.ui.screens.tracks.TracksRootScreen
import com.goldenankh.purewave.ui.theme.PureWaveTheme
import com.goldenankh.purewave.ui.tools.rememberTypedNavBackStack
import kotlinx.coroutines.launch

@Composable
fun MainScreen(
    windowSizeClass: WindowSizeClass
) {
    val backStack = rememberTypedNavBackStack<MainRoute>(TracksRootRoute)

    val currentRoute = backStack.lastOrNull()

    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)

    val scope = rememberCoroutineScope()

    val isTablet by remember { derivedStateOf { windowSizeClass.widthSizeClass != WindowWidthSizeClass.Compact } }

    ModalNavigationDrawer(
        drawerState = drawerState,
        gesturesEnabled = true,
        drawerContent = {
            PureWaveDrawer(
                selectedRoute = currentRoute,
                onNavigate = { route ->
                    scope.launch {
                        drawerState.close()
                    }

                    backStack.add(route)
                }
            )
        }
    ) {
        val openMenuAction: () -> Unit = {
            scope.launch {
                drawerState.open()
            }
        }
        NavDisplay(
            backStack = backStack,
            onBack = { backStack.removeLastOrNull() },
            entryDecorators = listOf(
                rememberSaveableStateHolderNavEntryDecorator(),
                rememberViewModelStoreNavEntryDecorator()
            ),
            entryProvider = entryProvider {

            entry<TracksRootRoute> {
                TracksRootScreen(
                    onMenuClick = openMenuAction
                )
            }

            entry<CurvesRoute> {
                AdaptiveCurvesScreen(isTablet, windowSizeClass, openMenuAction)
            }

            entry<SamplesRoute> {
                AdaptiveSamplesScreen(isTablet,  windowSizeClass, openMenuAction)
            }

            entry<SettingsRoute> {
                SettingsScreen(
                    onMenuClick = openMenuAction
                )
            }
        })
    }
}

@OptIn(ExperimentalMaterial3WindowSizeClassApi::class)
@Preview
@Composable
fun MainScreenPreview() {
    PureWaveTheme {
        MainScreen(
            windowSizeClass = WindowSizeClass.calculateFromSize(DpSize(320.dp, 500.dp))
        )
    }
}