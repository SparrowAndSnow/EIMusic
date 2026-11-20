package com.eimsound.eimusic.data

import app.cash.sqldelight.driver.native.NativeSqliteDriver
import com.eimsound.eimusic.db.EIMusicDatabase
import com.eimsound.eimusic.desktopNativeConfigDir
import kotlinx.io.files.Path
import kotlinx.io.files.SystemFileSystem

actual fun createEIMusicDatabase(): EIMusicDatabase {
    val dir = desktopNativeConfigDir()
    SystemFileSystem.createDirectories(Path(dir))
    val driver = NativeSqliteDriver(
        schema = EIMusicDatabase.Schema,
        name = "eimusic.db",
        onConfiguration = { config ->
            config.copy(extendedConfig = config.extendedConfig.copy(basePath = dir))
        },
    )
    return EIMusicDatabase(driver)
}
