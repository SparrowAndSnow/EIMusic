package com.eimsound.eimusic.viewmodel

import androidx.lifecycle.ViewModel
import com.eimsound.eimusic.util.appMainDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel

/**
 * ViewModel base that owns a platform-safe coroutine scope.
 *
 * AndroidX `viewModelScope` requires `Dispatchers.Main.immediate`, which is not
 * available on Kotlin/Native Linux/Windows. This base keeps the same lifecycle
 * semantics while using [appMainDispatcher].
 */
open class AppViewModel : ViewModel() {
    val viewModelScope: CoroutineScope = CoroutineScope(SupervisorJob() + appMainDispatcher)

    override fun onCleared() {
        viewModelScope.cancel()
    }
}
