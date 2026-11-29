package com.eimsound.eimusic.viewmodel

import androidx.lifecycle.ViewModel
import com.eimsound.eimusic.util.appMainDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel

/** Owns a coroutine scope on [appMainDispatcher] and cancels it when cleared. */
open class AppViewModel : ViewModel() {
    val viewModelScope: CoroutineScope = CoroutineScope(SupervisorJob() + appMainDispatcher)

    override fun onCleared() {
        viewModelScope.cancel()
    }
}
