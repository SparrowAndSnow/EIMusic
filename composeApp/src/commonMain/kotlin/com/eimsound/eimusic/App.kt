package com.eimsound.eimusic

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.runtime.Composable
import com.eimsound.eimusic.viewmodel.DefaultLayoutViewModel
import org.koin.core.context.startKoin
import org.koin.core.module.Module
import org.koin.dsl.KoinAppDeclaration
import org.koin.dsl.module

@Composable
fun App(
    windowFrame: @Composable (
        content: @Composable (windowInset: WindowInsets, contentInset: WindowInsets) -> Unit
    ) -> Unit = { it(WindowInsets(), WindowInsets()) },
) {
    ExpressiveApp(windowFrame)
}

val viewModelModule = module {
    single(createdAtStart = true) { DefaultLayoutViewModel(get()) }
}

fun initKoin(
    platformModule: Module,
    appDeclaration: KoinAppDeclaration = {},
) =
    startKoin {
        appDeclaration()
        modules(
            platformModule,
            *featureModules().toTypedArray(),
            viewModelModule,
        )
    }.also { registerFeatureFactories(it.koin) }
