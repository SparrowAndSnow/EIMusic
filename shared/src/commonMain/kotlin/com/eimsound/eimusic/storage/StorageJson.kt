package com.eimsound.eimusic.storage

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

/** 所有落盘对象共用的 JSON 配置：容忍未知字段，写全默认值。 */
val storageJson = Json {
    ignoreUnknownKeys = true
    encodeDefaults = true
}
