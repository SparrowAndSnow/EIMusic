package com.eimsound.eimusic.layout

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.eimsound.eimusic.components.PlayerBar
import com.eimsound.eimusic.di.koinViewModel
import com.eimsound.eimusic.viewmodel.DefaultLayoutViewModel

@Composable
fun BottomBar() {
    val viewModel = koinViewModel<DefaultLayoutViewModel>()
    val sidebar by viewModel.sideBarState.collectAsState()
    PlayerBar(
        onOpenPlayer = { viewModel.updateFullScreenPlayer(true) },
        onToggleQueue = { viewModel.updateSideBar(!sidebar.showSideBar, SidebarComponent.PLAYLIST) },
        queueOpen = sidebar.showSideBar,
    )
}
