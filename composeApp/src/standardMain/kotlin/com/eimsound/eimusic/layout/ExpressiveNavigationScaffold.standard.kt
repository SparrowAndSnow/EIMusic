package com.eimsound.eimusic.layout

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.eimsound.eimusic.route.Route
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfo
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffoldDefaults
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteType

@Composable
actual fun ExpressiveNavigationScaffold(
    modifier: Modifier,
    routes: List<Route>,
    selectedRoute: Route,
    settingsSelected: Boolean,
    onSelect: (Route) -> Unit,
    onSettings: () -> Unit,
    icon: @Composable (Route) -> Unit,
    label: @Composable (Route) -> Unit,
    content: @Composable () -> Unit,
) {
    val type = NavigationSuiteScaffoldDefaults.calculateFromAdaptiveInfo(currentWindowAdaptiveInfo())
    val isRail = type == NavigationSuiteType.NavigationRail ||
        type == NavigationSuiteType.WideNavigationRailCollapsed ||
        type == NavigationSuiteType.WideNavigationRailExpanded
    ExpressiveNavigationLayout(
        modifier = modifier,
        routes = routes,
        selectedRoute = selectedRoute,
        settingsSelected = settingsSelected,
        onSelect = onSelect,
        onSettings = onSettings,
        icon = icon,
        label = label,
        isRail = isRail,
        content = content,
    )
}
