package com.eimsound.eimusic.layout

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.eimsound.eimusic.route.Route
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfo
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffold
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffoldDefaults

@Composable
actual fun ExpressiveNavigationScaffold(
    modifier: Modifier,
    routes: List<Route>,
    selectedRoute: Route,
    onSelect: (Route) -> Unit,
    icon: @Composable (Route) -> Unit,
    label: @Composable (Route) -> Unit,
    content: @Composable () -> Unit,
) {
    val type = NavigationSuiteScaffoldDefaults.calculateFromAdaptiveInfo(currentWindowAdaptiveInfo())
    NavigationSuiteScaffold(
        modifier = modifier,
        layoutType = type,
        navigationSuiteItems = {
            routes.forEach { route ->
                item(
                    icon = { icon(route) },
                    label = { label(route) },
                    selected = route == selectedRoute,
                    onClick = { onSelect(route) },
                )
            }
        },
    ) {
        content()
    }
}
