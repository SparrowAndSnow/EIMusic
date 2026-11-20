package com.eimsound.eimusic.util

import androidx.compose.ui.InternalComposeUiApi
import androidx.compose.ui.window.ComposeWindow
import kotlinx.atomicfu.locks.reentrantLock
import kotlinx.atomicfu.locks.withLock
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Runnable
import kotlin.coroutines.CoroutineContext

/**
 * Desktop Native 的主线程 dispatcher。
 *
 * Compose Native 的 SDL 窗口是 UI 线程；[ComposeWindow.runOnUiThread] 会把任务投递到
 * SDL host 并等待执行。窗口创建前进入的任务先排队，安装窗口后再按序执行。
 */
actual val appMainDispatcher: CoroutineDispatcher = DesktopNativeUiDispatcher

@OptIn(InternalComposeUiApi::class)
object DesktopNativeUiDispatcher : CoroutineDispatcher() {
    private val lock = reentrantLock()
    private var window: ComposeWindow? = null
    private val pending = ArrayDeque<Runnable>()

    fun install(window: ComposeWindow) {
        val tasks = lock.withLock {
            if (this.window != null) return
            this.window = window
            pending.toList().also { pending.clear() }
        }
        tasks.forEach { task -> window.runOnUiThread { task.run() } }
    }

    override fun dispatch(context: CoroutineContext, block: Runnable) {
        val currentWindow = lock.withLock {
            val current = window
            if (current == null) {
                pending.addLast(block)
                return
            }
            current
        }
        currentWindow.runOnUiThread { block.run() }
    }

    override fun isDispatchNeeded(context: CoroutineContext): Boolean {
        val currentWindow = lock.withLock { window } ?: return true
        return !currentWindow.isUiThread
    }
}
