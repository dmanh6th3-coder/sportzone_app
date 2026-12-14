package com.devpro.sportzone.core.domain.model

data class ChatRoom(
    val id: String = "",
    val participantIds: List<String> = emptyList(),
    val lastMessage: String = "",
    val lastMessageTimestamp: Long = System.currentTimeMillis(),
    val receiverName: String = "",
    val receiverAvatar: String = "",
    val receiverId: String = ""
)
