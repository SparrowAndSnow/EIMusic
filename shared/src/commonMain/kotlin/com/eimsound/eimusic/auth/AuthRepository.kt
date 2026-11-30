package com.eimsound.eimusic.auth

import com.eimsound.eimusic.storage.Auth
import com.eimsound.eimusic.storage.IStorage
import com.eimsound.eimusic.storage.StorageKey
import com.eimsound.eimusic.storage.storageJson
import io.ktor.client.plugins.auth.providers.BearerTokens

/** 会话数据的唯一真源：只读写 token/user，不含任何状态机；登录流程在 [AuthService]。 */
class AuthRepository(
    private val storage: IStorage,
) {
    fun current(): Auth = readAuth()

    fun store(auth: Auth) = writeAuth(auth)

    fun clear() = writeAuth(Auth.EMPTY)

    fun getToken(): BearerTokens {
        val auth = current()
        return BearerTokens(accessToken = auth.accessToken, refreshToken = auth.refreshToken)
    }

    fun setToken(token: BearerTokens) {
        // 整对象写一次，避免按字段 read-modify-write
        val auth = current()
        writeAuth(
            auth.copy(
                accessToken = token.accessToken,
                refreshToken = token.refreshToken ?: auth.refreshToken,
            )
        )
    }

    private fun readAuth(): Auth {
        val raw = storage.read(StorageKey.Auth) ?: return Auth.EMPTY
        return runCatching { storageJson.decodeFromString(Auth.serializer(), raw) }.getOrDefault(Auth.EMPTY)
    }

    private fun writeAuth(auth: Auth) {
        storage.write(StorageKey.Auth, storageJson.encodeToString(Auth.serializer(), auth))
    }
}
