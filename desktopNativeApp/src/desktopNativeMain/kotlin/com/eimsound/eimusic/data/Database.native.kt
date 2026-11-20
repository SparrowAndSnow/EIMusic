package com.eimsound.eimusic.data

import com.eimsound.eimusic.db.EIMusicDatabase
import com.eimsound.eimusic.db.createNativeEIMusicDatabase
import com.eimsound.eimusic.nativeConfigDir

fun createEIMusicDatabase(): EIMusicDatabase {
    return createNativeEIMusicDatabase(nativeConfigDir())
}
