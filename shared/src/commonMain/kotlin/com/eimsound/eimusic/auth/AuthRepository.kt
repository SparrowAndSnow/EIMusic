package com.eimsound.eimusic.auth

import com.eimsound.eimusic.storage.Auth
import com.eimsound.eimusic.storage.IStorage
import com.eimsound.eimusic.storage.get
import com.eimsound.eimusic.storage.save
import io.ktor.client.plugins.auth.providers.BearerTokens
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

sealed interface AuthState {
    object Unauthenticated : AuthState
    object Loading : AuthState
    data class Authenticated(val user: AuthUser) : AuthState
    data class Error(val message: String) : AuthState
}

/** 会话数据的唯一真源：读写 token/user 并暴露当前会话状态。登录流程在 [AuthService]。 */
class AuthRepository(
    private val storage: IStorage,
) {
    private val _state = MutableStateFlow<AuthState>(AuthState.Unauthenticated)
    val state: StateFlow<AuthState> = _state.asStateFlow()

    fun current() = storage.get(Auth.EMPTY)

    fun store(auth: Auth) {
        storage.save(auth)
        _state.value = AuthState.Authenticated(auth.user)
    }

    fun clear() {
        storage.save(Auth.EMPTY)
        _state.value = AuthState.Unauthenticated
    }

    fun setToken(token: BearerTokens) {
        // 整对象写一次，避免按字段 read-modify-write
        storage.save(
            current().copy(
                accessToken = token.accessToken,
                refreshToken = token.refreshToken ?: current().refreshToken,
            )
        )
        _state.value = AuthState.Authenticated(current().user)
    }

    fun getToken(): BearerTokens {
        val auth = current()
        return BearerTokens(
            accessToken = auth.accessToken,
            refreshToken = auth.refreshToken,
        )
    }

    fun markLoading() {
        _state.value = AuthState.Loading
    }

    fun markAuthenticated(user: AuthUser): AuthState {
        _state.value = AuthState.Authenticated(user)
        return _state.value
    }

    fun markError(message: String): AuthState {
        _state.value = AuthState.Error(message)
        return _state.value
    }

    fun markUnauthenticated(): AuthState {
        _state.value = AuthState.Unauthenticated
        return _state.value
    }
}
