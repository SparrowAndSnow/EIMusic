package com.eimsound.eimusic.views.components.setting

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.eimsound.eimusic.viewmodel.ThemeState
import com.eimsound.eimusic.views.SettingSection
import eimusic.composeapp.generated.resources.Res
import eimusic.composeapp.generated.resources.setting_appearance
import eimusic.composeapp.generated.resources.setting_dark_mode
import eimusic.composeapp.generated.resources.setting_follow_system
import eimusic.composeapp.generated.resources.setting_follow_system_desc
import eimusic.composeapp.generated.resources.setting_light_mode
import org.jetbrains.compose.resources.stringResource

@Composable
fun SettingTheme(themeState: ThemeState, setThemeFollowSystem: (Boolean) -> Unit, setDarkMode: (Boolean) -> Unit) {
    SettingSection(title = stringResource(Res.string.setting_appearance)) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = themeState.themeFollowSystem,
                    onClick = { setThemeFollowSystem(true) },
                    label = { Text(stringResource(Res.string.setting_follow_system)) }
                )
                FilterChip(
                    selected = !themeState.themeFollowSystem && !themeState.darkMode,
                    onClick = {
                        setThemeFollowSystem(false)
                        setDarkMode(false)
                    },
                    label = { Text(stringResource(Res.string.setting_light_mode)) }
                )
                FilterChip(
                    selected = !themeState.themeFollowSystem && themeState.darkMode,
                    onClick = {
                        setThemeFollowSystem(false)
                        setDarkMode(true)
                    },
                    label = { Text(stringResource(Res.string.setting_dark_mode)) }
                )
            }
            Text(
                text = stringResource(Res.string.setting_follow_system_desc),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
