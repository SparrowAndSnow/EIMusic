package com.eimsound.eimusic.views

import androidx.compose.runtime.Composable
import com.eimsound.eimusic.viewmodel.SearchResultViewModel

@Composable
expect fun rememberSearchResultViewModel(): SearchResultViewModel

expect fun disposeSearchResultViewModel(viewModel: SearchResultViewModel)
