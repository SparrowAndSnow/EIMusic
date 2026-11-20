package com.eimsound.eimusic.views

import androidx.compose.runtime.Composable
import com.eimsound.eimusic.viewmodel.SearchResultViewModel
import org.koin.compose.viewmodel.koinViewModel

@Composable
actual fun rememberSearchResultViewModel(): SearchResultViewModel = koinViewModel()

actual fun disposeSearchResultViewModel(viewModel: SearchResultViewModel) = Unit
