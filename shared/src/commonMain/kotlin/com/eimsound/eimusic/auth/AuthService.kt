package com.eimsound.eimusic.auth

import com.eimsound.eimusic.network.AuthApi
import com.eimsound.eimusic.network.models.NetworkResult
import com.eimsound.eimusic.storage.Auth
import kotlinx.coroutines.flow.StateFlow

/** 登录/登出/会话校验等编排逻辑；数据读写与状态在 [AuthRepository]。 */
class AuthService(
    private val repository: AuthRepository,
    private val authApi: Lazy<AuthApi>,
) {
    val state: StateFlow<AuthState> = repository.state

    // 令牌/会话的读写对外统一从服务走，网络层只依赖这一层
    fun current() = repository.current()
    fun getToken() = repository.getToken()
    fun setToken(token: io.ktor.client.plugins.auth.providers.BearerTokens) = repository.setToken(token)
    fun clear() = repository.clear()

    var onUnauthenticatedBlock: suspend () -> Unit = {}

    fun onUnauthenticated(block: suspend () -> Unit = {}) {
        onUnauthenticatedBlock = block
    }

    suspend fun unauthenticated() {
        onUnauthenticatedBlock()
    }

    suspend fun check() {
        when (val result: NetworkResult<AuthUser> = authApi.value.getCurrentUser()) {
            is NetworkResult.Error -> if (result.code == 401) repository.markUnauthenticated()
            is NetworkResult.Success -> repository.markAuthenticated(result.data)
            else -> {}
        }
    }

    suspend fun login(username: String): AuthState {
        repository.markLoading()
        return when (val result: NetworkResult<AuthResponse> = authApi.value.login(username)) {
            is NetworkResult.Error -> repository.markError(result.message)
            is NetworkResult.Exception -> repository.markError(result.message ?: "未知错误")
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
                repository.markAuthenticated(data.user)
            }
        }
    }

    suspend fun logout() {
        when (val result: NetworkResult<Unit> = authApi.value.logout()) {
            is NetworkResult.Error -> repository.markError(result.message)
            is NetworkResult.Exception -> repository.markError(result.message ?: "未知错误")
            is NetworkResult.Success -> {
                repository.clear()
                repository.markUnauthenticated()
            }
        }
    }
}
