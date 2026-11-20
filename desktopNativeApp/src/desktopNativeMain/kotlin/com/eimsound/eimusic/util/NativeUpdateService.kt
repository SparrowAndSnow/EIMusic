package com.eimsound.eimusic.util

import com.eimsound.eimusic.PlatformType
import com.eimsound.eimusic.network.UpdateApi
import com.eimsound.eimusic.network.models.NetworkResult
import com.eimsound.eimusic.version.UpdateInfo
import com.eimsound.eimusic.version.UpdateResponse

class NativeUpdateService(private val updateApi: UpdateApi) : UpdateService {
    override suspend fun checkUpdate(
        currentVersion: String,
        platformType: PlatformType,
        os: String,
    ): NetworkResult<UpdateResponse> = updateApi.checkUpdate(currentVersion, platformType, os)

    override suspend fun openDownload(updateInfo: UpdateInfo): Boolean {
        // Opening URLs is platform-specific on native; the update dialog still
        // shows the download URL, so this is a no-op for now.
        return false
    }
}
