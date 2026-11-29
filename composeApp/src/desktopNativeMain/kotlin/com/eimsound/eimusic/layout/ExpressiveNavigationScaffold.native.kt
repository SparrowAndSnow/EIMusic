package com.eimsound.eimusic.layout

import androidx.compose.runtime.Composable
import androidx.compose.runtime.movableContentOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import com.eimsound.eimusic.route.Route
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.unit.dp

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
    // 窗口在 820dp 前后跨越时保留页面状态
    val currentContent = rememberUpdatedState(content)
    val movableContent = remember { movableContentOf { currentContent.value() } }
    BoxWithConstraints(modifier.fillMaxSize()) {
        val useNavigationRail = maxWidth >= 820.dp ||
            (maxWidth >= 720.dp && maxHeight < 560.dp && maxHeight >= 360.dp)

        if (useNavigationRail) {
            Row(Modifier.fillMaxSize()) {
                NavigationRail(
                    containerColor = MaterialTheme.colorScheme.background,
                ) {
                    routes.forEach { route ->
                        NavigationRailItem(
                            selected = route == selectedRoute,
                            onClick = { onSelect(route) },
                            icon = { icon(route) },
                            colors = NavigationRailItemDefaults.colors(
                                selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                selectedTextColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                            ),
                        )
                    }
                }
                Box(Modifier.weight(1f)) { movableContent() }
            }
        } else {
            Column(Modifier.fillMaxSize()) {
                Box(Modifier.weight(1f)) { movableContent() }
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surfaceContainer,
                ) {
                    routes.forEach { route ->
                        NavigationBarItem(
                            selected = route == selectedRoute,
                            onClick = { onSelect(route) },
                            icon = { icon(route) },
                            label = { label(route) },
                        )
                    }
                }
            }
        }
    }
}
