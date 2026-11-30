package com.eimsound.eimusic.auth

/** 登录流程的状态，由 [AuthService] 维护；持久化的会话数据在 [AuthRepository]。 */
sealed interface AuthState {
    data object Unauthenticated : AuthState
    data object Loading : AuthState
    data class Authenticated(val user: AuthUser) : AuthState
    data class Error(val message: String) : AuthState
}
