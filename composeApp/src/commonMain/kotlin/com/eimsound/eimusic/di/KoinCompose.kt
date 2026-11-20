package com.eimsound.eimusic.di

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import org.koin.mp.KoinPlatform

/**
 * Minimal Koin composition helpers.
 *
 * They replace `koin-compose`/`koin-compose-viewmodel`, which currently do not
 * publish Kotlin/Native variants for Linux/Windows. The instance is remembered
 * for the composition lifetime so `factory` definitions are not recreated on
 * every recomposition.
 */
@Composable
inline fun <reified T : Any> koinInject(): T =
    remember { KoinPlatform.getKoin().get<T>() }

@Composable
inline fun <reified T : Any> koinViewModel(): T =
    remember { KoinPlatform.getKoin().get<T>() }
