package com.eimsound.eimusic.layout

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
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
import androidx.compose.runtime.setValue
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.Text
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.ButtonDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.movableContentOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import com.eimsound.eimusic.route.Route
import eimusic.composeapp.generated.resources.Res
import eimusic.composeapp.generated.resources.music_note_24px
import eimusic.composeapp.generated.resources.route_setting
import eimusic.composeapp.generated.resources.settings_fill_24px
import eimusic.composeapp.generated.resources.menu_24px
import eimusic.composeapp.generated.resources.navigation_open
import eimusic.composeapp.generated.resources.navigation_close
import com.eimsound.eimusic.util.isImeVisible
import com.eimsound.eimusic.util.onBackHandler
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
    val currentContent = rememberUpdatedState(content)
    val movableContent = remember { movableContentOf { currentContent.value() } }
    // 展开是「就地加宽侧栏」，不是覆盖内容的抽屉
    var expanded by rememberSaveable { mutableStateOf(false) }
    onBackHandler(
        isBackEnabled = isRail && expanded,
        onBackCompleted = { expanded = false },
    )

    if (isRail) {
        val railWidth by animateDpAsState(if (expanded) 220.dp else 80.dp, label = "railWidth")
        Row(modifier) {
            Column(
                modifier = Modifier
                    .width(railWidth)
                    .fillMaxHeight()
                    .background(MaterialTheme.colorScheme.background)
                    .verticalScroll(rememberScrollState())
                    .padding(bottom = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                IconButton(
                    onClick = { expanded = !expanded },
                    modifier = Modifier.size(48.dp),
                ) {
                    Icon(
                        painterResource(Res.drawable.menu_24px),
                        contentDescription = stringResource(
                            if (expanded) Res.string.navigation_close else Res.string.navigation_open
                        ),
                    )
                }
                Spacer(Modifier.height(8.dp))
                MusicButton()
                Spacer(Modifier.height(24.dp))
                routes.forEach { route ->
                    RailEntry(
                        expanded = expanded,
                        selected = !settingsSelected && route == selectedRoute,
                        onClick = { onSelect(route) },
                        icon = { icon(route) },
                        label = { label(route) },
                    )
                }
                RailEntry(
                    expanded = expanded,
                    selected = settingsSelected,
                    onClick = onSettings,
                    icon = { Icon(painterResource(Res.drawable.settings_fill_24px), contentDescription = null) },
                    label = { Text(stringResource(Res.string.route_setting)) },
                )
            }
            Box(Modifier.weight(1f).fillMaxHeight()) { movableContent() }
        }
    } else {
        Column(modifier.fillMaxSize()) {
            Box(Modifier.weight(1f).fillMaxWidth()) { movableContent() }
            // 键盘弹起时收起底栏，把空间全部让给输入区域
            AnimatedVisibility(
                visible = !isImeVisible(),
                enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
                exit = slideOutVertically(targetOffsetY = { it }) + fadeOut(),
            ) {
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

/** 收起时是图标按钮，展开时是「图标 + 文字」整行，选中态用胶囊 indicator。 */
@Composable
private fun RailEntry(
    expanded: Boolean,
    selected: Boolean,
    onClick: () -> Unit,
    icon: @Composable () -> Unit,
    label: @Composable () -> Unit,
) {
    if (expanded) {
        NavigationDrawerItem(
            label = label,
            icon = icon,
            selected = selected,
            onClick = onClick,
            modifier = Modifier.padding(horizontal = 12.dp),
            colors = NavigationDrawerItemDefaults.colors(
                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                selectedTextColor = MaterialTheme.colorScheme.onPrimaryContainer,
            ),
        )
    } else {
        NavigationRailItem(
            selected = selected,
            onClick = onClick,
            icon = icon,
            colors = NavigationRailItemDefaults.colors(
                selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                selectedTextColor = MaterialTheme.colorScheme.onPrimaryContainer,
                indicatorColor = MaterialTheme.colorScheme.primaryContainer,
            ),
        )
    }
}

/** Reply 右上角的标志性音符按钮，用途待定。 */
@Composable
private fun MusicButton() {
    OutlinedButton(
        onClick = {},
        enabled = false,
        modifier = Modifier.size(56.dp),
        contentPadding = PaddingValues(0.dp),
        shape = MaterialTheme.shapes.large,
        colors = ButtonDefaults.outlinedButtonColors(
            disabledContainerColor = MaterialTheme.colorScheme.tertiaryContainer,
            disabledContentColor = MaterialTheme.colorScheme.onTertiaryContainer,
        ),
        border = null,
    ) {
        Icon(painterResource(Res.drawable.music_note_24px), contentDescription = null)
    }
}
