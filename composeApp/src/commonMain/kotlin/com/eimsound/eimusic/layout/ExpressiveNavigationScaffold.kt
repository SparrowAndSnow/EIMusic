package com.eimsound.eimusic.layout

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.eimsound.eimusic.route.Route

@Composable
expect fun ExpressiveNavigationScaffold(
    modifier: Modifier,
    routes: List<Route>,
    selectedRoute: Route,
    settingsSelected: Boolean,
    onSelect: (Route) -> Unit,
    onSettings: () -> Unit,
    icon: @Composable (Route) -> Unit,
    label: @Composable (Route) -> Unit,
    content: @Composable () -> Unit,
)
