package com.eimsound.eimusic.viewmodel

import com.eimsound.eimusic.media.NotificationService
import com.eimsound.eimusic.together.ChannelMessage
import com.eimsound.eimusic.together.ChannelState
import com.eimsound.eimusic.together.ConnectionState
import com.eimsound.eimusic.together.TogetherService
import com.eimsound.eimusic.together.User
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Instant

/** composeApp 的薄适配层；连接/频道/队列逻辑在共享 TogetherService。 */
class ChannelViewModel(
    private val service: TogetherService,
    private val notificationService: NotificationService,
) : AppViewModel() {

    val channelState: StateFlow<ChannelState> = service.state
        .map { it.channelState }
        .stateIn(viewModelScope, SharingStarted.Eagerly, ChannelState.Disconnected)

    val connectionState: StateFlow<ConnectionState> = service.state
        .map { it.connectionState }
        .stateIn(viewModelScope, SharingStarted.Eagerly, ConnectionState.DISCONNECTED)

    val messages: StateFlow<List<ChannelMessage>> = service.state
        .map { it.messages }
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val isLoading: StateFlow<Boolean> = service.state
        .map { it.isLoading }
        .stateIn(viewModelScope, SharingStarted.Eagerly, false)

    init {
        viewModelScope.launch {
            service.incomingMessages.collect { message ->
                if (!isMessageCurrentUser(message) && message is ChannelMessage.Text) {
                    notificationService.notify(message.sender.username, message.content)
                }
            }
        }
    }

    fun connect() = service.connect()

    fun joinChannel(channelId: String) = service.joinChannel(channelId)

    fun leaveChannel() = service.leaveChannel()

    fun sendMessage(content: String) = service.sendChatMessage(content)

    fun notifyLocalUnsupported() = service.notifyLocalUnsupported()

    fun formatTimestamp(timestamp: Instant): String =
        timestamp.toLocalDateTime(TimeZone.of("Asia/Shanghai")).toString().substring(11, 16)

    fun getCurrentUser(): User? = service.getCurrentUser()

    fun isMessageCurrentUser(message: ChannelMessage): Boolean = service.isMessageCurrentUser(message)

    override fun onCleared() {
        super.onCleared()
        service.disconnect()
    }
}
