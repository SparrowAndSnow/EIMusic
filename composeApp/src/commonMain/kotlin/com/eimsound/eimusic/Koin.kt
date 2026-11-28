package com.eimsound.eimusic

import com.eimsound.eimusic.di.featureModules
import com.eimsound.eimusic.di.registerFeatureFactories
import org.koin.core.context.startKoin
import org.koin.core.module.Module
import org.koin.dsl.KoinAppDeclaration

/**
 * 各平台壳共用的 Koin 启动入口。
 *
 * [platform] 由各入口提供（Android/Desktop/iOS/Wasm 用 `platformModule()`，
 * Desktop Native 用自己模块里的 `platformModule()`），只声明平台服务与存储实现。
 */
fun initKoin(
    platform: Module,
    appDeclaration: KoinAppDeclaration = {},
) =
    startKoin {
        appDeclaration()
        modules(platform, *featureModules().toTypedArray())
    }.also { registerFeatureFactories(it.koin) }
