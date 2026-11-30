package com.eimsound.eimusic.views.components.setting

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Switch
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.eimsound.eimusic.theme.systemColorSupported
import com.eimsound.eimusic.storage.AppearanceSettings
import com.eimsound.eimusic.views.SettingSection
import eimusic.composeapp.generated.resources.Res
import eimusic.composeapp.generated.resources.setting_appearance
import eimusic.composeapp.generated.resources.setting_dark_mode
import eimusic.composeapp.generated.resources.setting_dynamic_color_desc
import eimusic.composeapp.generated.resources.setting_dynamic_color
import eimusic.composeapp.generated.resources.setting_follow_system
import eimusic.composeapp.generated.resources.setting_follow_system_desc
import eimusic.composeapp.generated.resources.setting_light_mode
import org.jetbrains.compose.resources.stringResource

@Composable
fun SettingTheme(
    appearance: AppearanceSettings,
    onThemeSelected: (Boolean?) -> Unit,
    onDynamicColorChanged: (Boolean) -> Unit = {},
) {
    SettingSection(title = stringResource(Res.string.setting_appearance)) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = appearance.themeFollowSystem,
                    onClick = { onThemeSelected(null) },
                    label = { Text(stringResource(Res.string.setting_follow_system)) }
                )
                FilterChip(
                    selected = !appearance.themeFollowSystem && !appearance.darkMode,
                    onClick = { onThemeSelected(false) },
                    label = { Text(stringResource(Res.string.setting_light_mode)) }
                )
                FilterChip(
                    selected = !appearance.themeFollowSystem && appearance.darkMode,
                    onClick = { onThemeSelected(true) },
                    label = { Text(stringResource(Res.string.setting_dark_mode)) }
                )
            }
            Text(
                text = stringResource(Res.string.setting_follow_system_desc),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (systemColorSupported) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(
                            text = stringResource(Res.string.setting_dynamic_color),
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = stringResource(Res.string.setting_dynamic_color_desc),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Switch(
                        checked = appearance.dynamicColor,
                        onCheckedChange = onDynamicColorChanged,
                    )
                }
            }
        }
    }
}
