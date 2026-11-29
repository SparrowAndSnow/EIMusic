package com.eimsound.eimusic.layout

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Text
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.rememberDrawerState
import androidx.compose.material3.DrawerValue
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.movableContentOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.eimsound.eimusic.route.Route
import eimusic.composeapp.generated.resources.Res
import eimusic.composeapp.generated.resources.close_24px
import eimusic.composeapp.generated.resources.music_note_24px
import eimusic.composeapp.generated.resources.route_setting
import eimusic.composeapp.generated.resources.settings_fill_24px
import eimusic.composeapp.generated.resources.menu_24px
import eimusic.composeapp.generated.resources.navigation_open
import eimusic.composeapp.generated.resources.navigation_close
import com.eimsound.eimusic.util.onBackHandler
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun ExpressiveNavigationLayout(
    modifier: Modifier,
    routes: List<Route>,
    selectedRoute: Route,
    settingsSelected: Boolean,
    onSelect: (Route) -> Unit,
    onSettings: () -> Unit,
    icon: @Composable (Route) -> Unit,
    label: @Composable (Route) -> Unit,
    isRail: Boolean,
    content: @Composable () -> Unit,
) {
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val currentContent = rememberUpdatedState(content)
    val movableContent = remember { movableContentOf { currentContent.value() } }
    val closeDrawer: () -> Unit = { scope.launch { drawerState.close() } }
    LaunchedEffect(isRail) {
        if (!isRail && drawerState.isOpen) drawerState.close()
    }
    onBackHandler(
        isBackEnabled = isRail && drawerState.isOpen,
        onBackCompleted = closeDrawer,
    )

    ModalNavigationDrawer(
        modifier = modifier,
        drawerState = drawerState,
        gesturesEnabled = isRail && drawerState.isOpen,
        drawerContent = {
            ModalDrawerSheet {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(start = 20.dp, end = 8.dp, top = 12.dp, bottom = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text("EIMusic", style = MaterialTheme.typography.titleLarge)
                    IconButton(onClick = closeDrawer) {
                        Icon(painterResource(Res.drawable.close_24px), contentDescription = stringResource(Res.string.navigation_close))
                    }
                }
                routes.forEach { route ->
                    NavigationDrawerItem(
                        label = { label(route) },
                        icon = { icon(route) },
                        selected = !settingsSelected && route == selectedRoute,
                        onClick = {
                            onSelect(route)
                            closeDrawer()
                        },
                        modifier = Modifier.padding(horizontal = 12.dp),
                    )
                }
                NavigationDrawerItem(
                    label = { Text(stringResource(Res.string.route_setting)) },
                    icon = { Icon(painterResource(Res.drawable.settings_fill_24px), contentDescription = null) },
                    selected = settingsSelected,
                    onClick = {
                        onSettings()
                        closeDrawer()
                    },
                    modifier = Modifier.padding(horizontal = 12.dp),
                )
            }
        },
    ) {
        if (isRail) {
            Row(Modifier.fillMaxSize()) {
                NavigationRail(
                    modifier = Modifier
                        .fillMaxHeight()
                        .background(MaterialTheme.colorScheme.background)
                        .verticalScroll(rememberScrollState()),
                    containerColor = MaterialTheme.colorScheme.background,
                ) {
                    IconButton(
                        onClick = { scope.launch { if (drawerState.isClosed) drawerState.open() else drawerState.close() } },
                        modifier = Modifier.size(48.dp),
                    ) {
                        Icon(painterResource(Res.drawable.menu_24px), contentDescription = stringResource(Res.string.navigation_open))
                    }
                    Spacer(Modifier.height(8.dp))
                    OutlinedButton(
                        onClick = {},
                        enabled = false,
                        modifier = Modifier.size(56.dp),
                        contentPadding = androidx.compose.foundation.layout.PaddingValues(0.dp),
                        shape = MaterialTheme.shapes.large,
                        colors = ButtonDefaults.outlinedButtonColors(
                            disabledContainerColor = MaterialTheme.colorScheme.tertiaryContainer,
                            disabledContentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                        ),
                        border = null,
                    ) {
                        Icon(painterResource(Res.drawable.music_note_24px), contentDescription = null)
                    }
                    Spacer(Modifier.height(32.dp))
                    routes.forEach { route ->
                        NavigationRailItem(
                            selected = !settingsSelected && route == selectedRoute,
                            onClick = { onSelect(route) },
                            icon = { icon(route) },
                            colors = androidx.compose.material3.NavigationRailItemDefaults.colors(
                                selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                selectedTextColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                            ),
                        )
                    }
                    NavigationRailItem(
                        selected = settingsSelected,
                        onClick = onSettings,
                        icon = { Icon(painterResource(Res.drawable.settings_fill_24px), contentDescription = stringResource(Res.string.route_setting)) },
                        colors = androidx.compose.material3.NavigationRailItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                            selectedTextColor = MaterialTheme.colorScheme.onPrimaryContainer,
                            indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                        ),
                    )
                }
                Box(Modifier.weight(1f).fillMaxHeight()) { movableContent() }
            }
        } else {
            Column(Modifier.fillMaxSize()) {
                Box(Modifier.weight(1f).fillMaxWidth()) { movableContent() }
                NavigationBar(containerColor = MaterialTheme.colorScheme.surfaceContainer) {
                    routes.forEach { route ->
                        NavigationBarItem(
                            selected = !settingsSelected && route == selectedRoute,
                            onClick = { onSelect(route) },
                            icon = { icon(route) },
                            label = { label(route) },
                        )
                    }
                    NavigationBarItem(
                        selected = settingsSelected,
                        onClick = onSettings,
                        icon = { Icon(painterResource(Res.drawable.settings_fill_24px), contentDescription = null) },
                        label = { Text(stringResource(Res.string.route_setting)) },
                    )
                }
            }
        }
    }
}
