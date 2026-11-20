package com.eimsound.eimusic.layout

import androidx.compose.runtime.Composable
import androidx.navigation3.runtime.NavEntryDecorator
import com.eimsound.eimusic.route.Route

@Composable
expect fun rememberNavEntryDecorators(): List<NavEntryDecorator<Route>>
