package com.eimsound.eimusic.layout

import androidx.compose.runtime.Composable
import androidx.navigation3.runtime.NavEntryDecorator
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import com.eimsound.eimusic.route.Route

@Composable
actual fun rememberNavEntryDecorators(): List<NavEntryDecorator<Route>> =
    listOf(rememberSaveableStateHolderNavEntryDecorator())
