package com.eimsound.eimusic.media

interface NotificationService {
    suspend fun playSound()

    suspend fun notify(title: String, content: String)
}
