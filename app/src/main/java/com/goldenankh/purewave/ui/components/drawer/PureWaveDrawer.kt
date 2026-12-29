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

package com.goldenankh.purewave.ui.components.drawer

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.goldenankh.purewave.R
import com.goldenankh.purewave.ui.components.drawer.preview.InfoViewModelPreview
import com.goldenankh.purewave.ui.routing.MainRoute
import com.goldenankh.purewave.ui.routing.MainRoute.*
import com.goldenankh.purewave.ui.theme.PureWaveTheme
import com.goldenankh.purewave.viewmodel.common.InfoViewModel
import com.goldenankh.purewave.viewmodel.common.InfoViewModelImpl

@Composable
fun PureWaveDrawer(
    selectedRoute: Any?,
    onNavigate: (MainRoute) -> Unit,
    viewModel: InfoViewModel =
        if (LocalInspectionMode.current) {
            InfoViewModelPreview()
        }
        else {
            hiltViewModel<InfoViewModelImpl>()
        }
) {
    val info = viewModel.uiState.collectAsState()

    val menuItems = listOf(
        DrawerMenuItem(
            route = TracksRootRoute,
            title = R.string.menu_tracks,
            icon = R.drawable.ic_icon_tracks
        ),
        DrawerMenuItem(
            route = SamplesRoute,
            title = R.string.menu_samples,
            icon = R.drawable.ic_icon_sample,
            badge = info.value.samplesCount.toString()
        ),
        DrawerMenuItem(
            route = CurvesRoute,
            title = R.string.menu_curves,
            icon = R.drawable.ic_icon_curves,
            badge = info.value.curvesCount.toString()
        ),
        DrawerMenuItem(
            route = SettingsRoute,
            title = R.string.menu_settings,
            icon = R.drawable.ic_icon_settings
        )
    )

    ModalDrawerSheet(
        modifier = Modifier
            .fillMaxHeight()
            .width(320.dp),
        drawerContainerColor = PureWaveTheme.colorScheme.surfaceContainerHighest,
        drawerContentColor = PureWaveTheme.colorScheme.onSurface,
        drawerShape = MaterialTheme.shapes.extraSmall
    ) {

        Column(
            modifier = Modifier
                .fillMaxHeight()
                .verticalScroll(rememberScrollState())
        ) {

            // =========================================================
            // LOGO
            // =========================================================

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp)
                    .padding(top = 8.dp, start = 16.dp),
                verticalArrangement = Arrangement.Center
            ) {
                Image(
                    painter = painterResource(R.drawable.ic_logo_gradient),
                    contentDescription = null
                )
            }

            HorizontalDivider(
                thickness = 8.dp,
                color = PureWaveTheme.additionalColors.drawerDividerColor,
            )

            Spacer(Modifier.height(14.dp))

            // =========================================================
            // MENU ITEMS
            // =========================================================

            menuItems.forEach { item ->

                NavigationDrawerItem(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(
                            horizontal = 16.dp,
                            vertical = 5.dp
                        )
                        .height(64.dp),

                    label = {
                        Text(
                            text = stringResource(item.title),
                            style = MaterialTheme.typography.titleMedium,
                        )
                    },

                    icon = {
                        Icon(
                            painter = painterResource(item.icon),
                            contentDescription = stringResource(item.title),
                            modifier = Modifier.width(28.dp),
                        )
                    },

                    badge = {
                        item.badge?.let { count ->
                            Text(
                                text = count,
                                style = MaterialTheme.typography.titleMedium,
                            )
                        }
                    },

                    selected = selectedRoute == item.route,

                    onClick = {
                        onNavigate(item.route)
                    },

                    colors = NavigationDrawerItemDefaults.colors(
                            selectedContainerColor = MaterialTheme.colorScheme.tertiaryContainer,
                            unselectedContainerColor = Color.Transparent
                        ),

                    shape = MaterialTheme.shapes.large
                )
            }
        }
    }
}

@Preview
@Composable
private fun PureWaveDrawerPreview() {
    PureWaveTheme {
        PureWaveDrawer("tracks", {})
    }
}