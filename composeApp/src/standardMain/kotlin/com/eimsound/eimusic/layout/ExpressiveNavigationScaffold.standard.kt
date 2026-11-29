package com.eimsound.eimusic.layout

import androidx.compose.material3.adaptive.currentWindowAdaptiveInfo
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffoldDefaults
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffoldLayout
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteType
import androidx.compose.runtime.Composable
import androidx.compose.foundation.layout.Box
import androidx.compose.ui.Modifier
import com.eimsound.eimusic.route.Route

/**
 * 有 Suite 构件的平台（Android / JVM / iOS / Wasm）：由 `NavigationSuiteScaffoldLayout`
 * 负责摆位与 insets，导航内容自己画（侧栏带菜单与就地加宽，底栏带 IME 收起动画）。
 */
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
    val isBottomBar = type == NavigationSuiteType.NavigationBar
    Box(modifier) {
    NavigationSuiteScaffoldLayout(
        layoutType = type,
        navigationSuite = {
            if (isBottomBar) {
                ExpressiveNavigationBar(
                    routes = routes,
                    selectedRoute = selectedRoute,
                    settingsSelected = settingsSelected,
                    onSelect = onSelect,
                    onSettings = onSettings,
                    icon = icon,
                    label = label,
                )
            } else {
                ExpressiveNavigationRail(
                    routes = routes,
                    selectedRoute = selectedRoute,
                    settingsSelected = settingsSelected,
                    onSelect = onSelect,
                    onSettings = onSettings,
                    icon = icon,
                    label = label,
                )
            }
        },
    ) {
        content()
    }
    }
}
