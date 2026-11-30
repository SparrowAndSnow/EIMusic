package com.eimsound.eimusic.together

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlin.time.Clock
import kotlin.time.Instant

/**
 * 频道事件类型
 */
@Serializable
sealed interface ChannelEvent {
    val channelId: String

    /**
     * 用户加入频道
     */
    @SerialName("evt_user_joined")
    @Serializable
    data class UserJoined(
        override val channelId: String,
        val user: User,
        val members: List<User>
    ) : ChannelEvent

    /**
     * 用户离开频道
     */
    @SerialName("evt_user_left")
    @Serializable
    data class UserLeft(
        override val channelId: String,
        val user: User,
        val members: List<User>
    ) : ChannelEvent

    /**
     * 播放状态变更
     */
    @SerialName("evt_play_state_changed")
    @Serializable
    data class PlayStateChanged(
        override val channelId: String,
        val event: PlayControlEvent,
        val state: SyncState
    ) : ChannelEvent

    /**
     * 新消息
     */
    @SerialName("evt_new_message")
    @Serializable
    data class NewMessage(
        override val channelId: String,
        val message: ChannelMessage
    ) : ChannelEvent

    @Serializable
    @SerialName("evt_room_meta")
    data class RoomMetadataChanged(override val channelId: String, val channel: Channel) : ChannelEvent
}

/**
 * 频道消息类型
 */
@Serializable
sealed interface ChannelMessage {
    val channelId: String
    val sender: User      // 发送者信息（系统消息时通常为 SYSTEM 用户）
    val isShow: Boolean
    val timestamp: Instant

    /**
     * 用户发送的纯文本聊天
     */
    @Serializable
    @SerialName("msg_text")
    data class Text(
        override val channelId: String,
        override val sender: User,
        override val timestamp: Instant = Clock.System.now(),
        val content: String,
        override val isShow: Boolean = true
    ) : ChannelMessage

    /**
     * 系统自动生成的通知（进入、退出、踢人、房间更新）
     */
    @Serializable
    @SerialName("msg_system")
    data class System(
        override val channelId: String,
        override val sender: User, // 通常是固定的系统虚拟用户
        override val timestamp: Instant = Clock.System.now(),
        val content: String,
        val messageType: SystemMessageType,
        override val isShow: Boolean = true
    ) : ChannelMessage

    /**
     * 播放操作记录（用于在聊天列表中显示：“XX 暂停了音乐”）
     */
    @Serializable
    @SerialName("msg_control_log")
    data class PlayControl(
        override val channelId: String,
        override val sender: User,
        override val timestamp: Instant = Clock.System.now(),
        val event: PlayControlEvent,
        override val isShow: Boolean = true
    ) : ChannelMessage
}

/**
 * 将播放控制动作转换为对应的播放状态
 */
fun PlayControlType.toPlayState(): PlayState {
    return when (this) {
        PlayControlType.PLAY -> PlayState.PLAYING
        PlayControlType.PAUSE -> PlayState.PAUSED
        PlayControlType.STOP -> PlayState.STOPPED
        PlayControlType.SEEK -> PlayState.PLAYING         // 跳转进度通常意味着继续播放
        PlayControlType.NEXT -> PlayState.PLAYING         // 切歌后自动开始播放
        PlayControlType.PREVIOUS -> PlayState.PLAYING     // 同上
        PlayControlType.CHANGE_TRACK -> PlayState.PLAYING // 同上
        PlayControlType.ADD_TO_QUEUE -> PlayState.PLAYING // 逻辑依业务而定
        PlayControlType.CHANGE_TRACK_LIST -> PlayState.PLAYING
    }
}

/**
 * 播放控制类型
 */
@Serializable
enum class PlayControlType {
    PLAY,
    PAUSE,
    STOP,
    SEEK,
    NEXT,
    PREVIOUS,
    CHANGE_TRACK,
    ADD_TO_QUEUE,
    CHANGE_TRACK_LIST,
}

/**
 * 系统消息类型
 */
@Serializable
enum class SystemMessageType {
    JOIN,
    LEAVE,
    KICK,
    CHANNEL_CREATED,
    CHANNEL_DELETED
}
