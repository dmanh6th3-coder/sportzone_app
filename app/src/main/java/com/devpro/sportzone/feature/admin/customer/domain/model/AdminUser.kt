package com.devpro.sportzone.feature.admin.customer.domain.model

data class AdminUser(
    val uid: String = "",
    val name: String = "",
    val email: String = "",
    val role: String = "user",
    val avatarUrl: String = "",
    val isProtected: Boolean = false
)
