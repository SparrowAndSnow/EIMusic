package com.eimsound.eimusic.views

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import com.eimsound.eimusic.viewmodel.SearchResultViewModel
import org.koin.mp.KoinPlatform

@Composable
actual fun rememberSearchResultViewModel(): SearchResultViewModel =
    remember { KoinPlatform.getKoin().get<SearchResultViewModel>() }

actual fun disposeSearchResultViewModel(viewModel: SearchResultViewModel) = viewModel.releaseFromRoute()
