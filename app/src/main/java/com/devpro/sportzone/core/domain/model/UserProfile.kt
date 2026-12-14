package com.devpro.sportzone.core.domain.model

data class UserProfile(
    val uid: String = "",
    val name: String = "",
    val email: String = "",
    val phone: String = "",
    val dateOfBirth: String = "",
    val address: String = "",
    val avatarUrl: String = "",
    val role: String = "user"
)

