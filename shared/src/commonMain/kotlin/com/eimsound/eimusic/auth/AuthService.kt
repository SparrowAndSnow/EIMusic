package com.eimsound.eimusic.auth

import com.eimsound.eimusic.network.AuthApi
import com.eimsound.eimusic.network.models.NetworkResult
import com.eimsound.eimusic.storage.Auth
import io.ktor.client.plugins.auth.providers.BearerTokens
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** 登录/登出/会话校验等编排逻辑，并持有界面对应的会话状态；数据读写落在 [AuthRepository]。 */
class AuthService(
    private val repository: AuthRepository,
    private val authApi: Lazy<AuthApi>,
) {
    private val _state = MutableStateFlow(initialState())
    val state: StateFlow<AuthState> = _state.asStateFlow()

    // 令牌/会话的读写对外统一从服务走，网络层只依赖这一层
    fun current(): Auth = repository.current()
    fun getToken(): BearerTokens = repository.getToken()

    fun setToken(token: BearerTokens) {
        repository.setToken(token)
        _state.value = AuthState.Authenticated(repository.current().user)
    }

    fun clear() {
        repository.clear()
        _state.value = AuthState.Unauthenticated
    }

    var onUnauthenticatedBlock: suspend () -> Unit = {}

    fun onUnauthenticated(block: suspend () -> Unit = {}) {
        onUnauthenticatedBlock = block
    }

    suspend fun unauthenticated() {
        onUnauthenticatedBlock()
    }

    suspend fun check() {
        when (val result: NetworkResult<AuthUser> = authApi.value.getCurrentUser()) {
            is NetworkResult.Error -> if (result.code == 401) markUnauthenticated()
            is NetworkResult.Success -> markAuthenticated(result.data)
            else -> {}
        }
    }

    suspend fun login(username: String): AuthState {
        _state.value = AuthState.Loading
        return when (val result: NetworkResult<AuthResponse> = authApi.value.login(username)) {
            is NetworkResult.Error -> markError(result.message)
            is NetworkResult.Exception -> markError(result.message ?: "未知错误")
            is NetworkResult.Success -> {
                val data = result.data
                repository.store(
                    Auth(
                        accessToken = data.accessToken,
                        refreshToken = data.refreshToken,
                        expiresIn = data.expiresIn,
                        user = data.user,
                    )
                )
                markAuthenticated(data.user)
            }
        }
    }

    suspend fun logout() {
        when (val result: NetworkResult<Unit> = authApi.value.logout()) {
            is NetworkResult.Error -> markError(result.message)
            is NetworkResult.Exception -> markError(result.message ?: "未知错误")
            is NetworkResult.Success -> clear()
        }
    }

    /** 有持久化会话就直接是已登录，避免启动后先用未登录状态渲染一遍。 */
    private fun initialState(): AuthState {
        val auth = repository.current()
        return if (auth.accessToken.isBlank()) AuthState.Unauthenticated else AuthState.Authenticated(auth.user)
    }

    private fun markAuthenticated(user: AuthUser): AuthState =
        AuthState.Authenticated(user).also { _state.value = it }

    private fun markError(message: String): AuthState =
        AuthState.Error(message).also { _state.value = it }

    private fun markUnauthenticated(): AuthState =
        AuthState.Unauthenticated.also { _state.value = it }
}
