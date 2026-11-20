package com.eimsound.eimusic.data

import app.cash.sqldelight.driver.android.AndroidSqliteDriver
import com.eimsound.eimusic.AndroidAppContext
import com.eimsound.eimusic.db.EIMusicDatabase

fun createEIMusicDatabase(): EIMusicDatabase {
    val driver = AndroidSqliteDriver(
        schema = EIMusicDatabase.Schema,
        context = AndroidAppContext.application,
        name = "eimusic.db",
    )
    return EIMusicDatabase(driver)
}
