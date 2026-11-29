package com.eimsound.eimusic.layout

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.eimsound.eimusic.route.Route
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.unit.dp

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
    // 窗口在 820dp 前后跨越时保留页面状态；共享布局负责移动页面内容。
    BoxWithConstraints(modifier.fillMaxSize()) {
        val useNavigationRail = maxWidth >= 820.dp ||
            (maxWidth >= 720.dp && maxHeight < 560.dp && maxHeight >= 360.dp)

        ExpressiveNavigationLayout(
            modifier = Modifier.fillMaxSize(),
            routes = routes,
            selectedRoute = selectedRoute,
            settingsSelected = settingsSelected,
            onSelect = onSelect,
            onSettings = onSettings,
            icon = icon,
            label = label,
            isRail = useNavigationRail,
            content = content,
        )
    }
}
