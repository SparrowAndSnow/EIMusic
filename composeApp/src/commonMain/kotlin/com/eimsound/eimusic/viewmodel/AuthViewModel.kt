package com.eimsound.eimusic.viewmodel

import com.eimsound.eimusic.auth.AuthState
import com.eimsound.eimusic.auth.AuthService
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

/**
 * 用户认证状态
 */

/**
 * 用户认证ViewModel
 */
class AuthViewModel(
    private val authService: AuthService,
) : AppViewModel() {
    val authState: StateFlow<AuthState> = authService.state

    init {
        checkAuthState()
    }

    fun checkAuthState() {
        viewModelScope.launch {
            authService.check()
        }
    }

    /**
     * 用户登录
     */
    fun login(username: String) {
        if (username.isBlank()) {
            return
        }

        viewModelScope.launch {
            authService.login(username)
        }
    }

    /**
     * 用户登出
     */
    fun logout() {
        viewModelScope.launch {
            authService.logout()
        }
    }

}