package com.eimsound.eimusic

import org.koin.core.context.startKoin
import org.koin.core.module.Module
import org.koin.dsl.KoinAppDeclaration

/** 各平台壳共用的 Koin 启动入口。 */
fun initKoin(
    platformModule: Module,
    appDeclaration: KoinAppDeclaration = {},
) =
    startKoin {
        appDeclaration()
        modules(
            platformModule,
            *featureModules().toTypedArray(),
        )
    }.also { registerFeatureFactories(it.koin) }
