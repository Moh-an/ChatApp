package com.example.chatapp

import android.app.Application
import io.getstream.chat.android.client.ChatClient

class ChatApp: Application() {
    override fun onCreate() {
        super.onCreate()
        ChatClient.Builder("4kp2udku75m3", applicationContext).build()
    }
}