package com.eimsound.eimusic.layout

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.eimsound.eimusic.route.Route
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfo
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteDefaults
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffold
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffoldDefaults
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteType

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
    val colorScheme = MaterialTheme.colorScheme
    val itemColors = NavigationSuiteDefaults.itemColors(
        navigationRailItemColors = NavigationRailItemDefaults.colors(
            indicatorColor = colorScheme.primaryContainer,
            selectedIconColor = colorScheme.onPrimaryContainer,
        ),
    )
    NavigationSuiteScaffold(
        modifier = modifier,
        layoutType = type,
        navigationSuiteColors = NavigationSuiteDefaults.colors(
            navigationRailContainerColor = colorScheme.background,
            navigationBarContainerColor = colorScheme.surfaceContainer,
        ),
        navigationSuiteItems = {
            routes.forEach { route ->
                item(
                    icon = { icon(route) },
                    label = if (
                        type == NavigationSuiteType.NavigationRail ||
                        type == NavigationSuiteType.WideNavigationRailCollapsed ||
                        type == NavigationSuiteType.WideNavigationRailExpanded
                    ) null else ({ label(route) }),
                    selected = route == selectedRoute,
                    onClick = { onSelect(route) },
                    colors = itemColors,
                )
            }
        },
    ) {
        content()
    }
}
