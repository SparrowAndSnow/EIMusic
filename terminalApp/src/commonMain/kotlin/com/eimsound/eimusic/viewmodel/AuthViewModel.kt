package com.eimsound.eimusic.viewmodel

import com.eimsound.eimusic.auth.AuthState
import com.eimsound.eimusic.auth.AuthService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.withContext

class AuthViewModel(
    private val authService: AuthService,
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    val authState: StateFlow<AuthState> = authService.state

    init {
        scope.launch { authService.check() }
    }

    fun login(username: String) {
        if (username.isBlank()) return
        scope.launch { authService.login(username) }
    }

    fun logout() {
        scope.launch { authService.logout() }
    }

    fun release() { scope.cancel() }
}
