package com.eimsound.eimusic.views.components.setting

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import com.eimsound.eimusic.util.openDirectoryPicker
import io.github.vinceglb.filekit.dialogs.FileKitDialogException
import eimusic.composeapp.generated.resources.Res
import eimusic.composeapp.generated.resources.cancel
import eimusic.composeapp.generated.resources.folder_fill_24px
import eimusic.composeapp.generated.resources.ok
import eimusic.composeapp.generated.resources.setting_add_local_path
import eimusic.composeapp.generated.resources.setting_directory_picker_error
import io.github.vinceglb.filekit.path
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Composable
fun AddLocalPathDialog(
    isVisible: Boolean,
    newPath: TextFieldValue,
    onNewPathChange: (TextFieldValue) -> Unit,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
) {
    if (!isVisible) return

    val scope = rememberCoroutineScope()
    val currentOnNewPathChange by rememberUpdatedState(onNewPathChange)
    var dialogActive by remember { mutableStateOf(true) }
    var isPickingDirectory by remember { mutableStateOf(false) }
    var showPickerError by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = {
            dialogActive = false
            onDismiss()
        },
        title = { Text(stringResource(Res.string.setting_add_local_path)) },
        text = {
            OutlinedTextField(
                value = newPath,
                onValueChange = onNewPathChange,
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                supportingText = if (showPickerError) {
                    { Text(stringResource(Res.string.setting_directory_picker_error)) }
                } else null,
                trailingIcon = {
                    IconButton(
                        enabled = !isPickingDirectory,
                        onClick = {
                            if (isPickingDirectory) return@IconButton
                            isPickingDirectory = true
                            showPickerError = false
                            scope.launch {
                                try {
                                    val selectedDirectory = openDirectoryPicker()
                                    if (dialogActive && selectedDirectory != null) {
                                        val path = selectedDirectory.path
                                        currentOnNewPathChange(
                                            TextFieldValue(
                                                text = path,
                                                selection = TextRange(path.length)
                                            )
                                        )
                                    }
                                } catch (_: FileKitDialogException) {
                                    if (dialogActive) showPickerError = true
                                } finally {
                                    isPickingDirectory = false
                                }
                            }
                        }
                    ) {
                        Icon(painterResource(Res.drawable.folder_fill_24px), contentDescription = "选择文件夹")
                    }
                }
            )
        },
        confirmButton = {
            TextButton(
                onClick = {
                    dialogActive = false
                    onConfirm()
                }
            ) { Text(stringResource(Res.string.ok)) }
        },
        dismissButton = {
            TextButton(
                onClick = {
                    dialogActive = false
                    onDismiss()
                }
            ) { Text(stringResource(Res.string.cancel)) }
        }
    )

}
