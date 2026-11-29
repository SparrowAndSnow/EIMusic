package com.eimsound.eimusic.db

import app.cash.sqldelight.driver.native.NativeSqliteDriver
import kotlinx.io.files.Path
import kotlinx.io.files.SystemFileSystem

fun createNativeEIMusicDatabase(dir: String, log: (String) -> Unit = {}): EIMusicDatabase {
    log("SQLite: opening $dir/eimusic.db")
    SystemFileSystem.createDirectories(Path(dir))
    val driver = NativeSqliteDriver(
        schema = EIMusicDatabase.Schema,
        name = "eimusic.db",
        onConfiguration = { config ->
            config.copy(extendedConfig = config.extendedConfig.copy(basePath = dir))
        },
    )
    return EIMusicDatabase(driver).also {
        it.trackQueries.selectAllTracks().executeAsList()
        log("SQLite: ready")
    }
}
