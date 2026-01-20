package io.dev.domain.repository

import io.dev.domain.model.User

interface AuthRepository {
    suspend fun register(email: String, passwordPlain: String): User
    suspend fun login(email: String, passwordPlain: String): User

    suspend fun setLoggedIn(userId: Long)
    suspend fun logout()
    suspend fun currentUserId(): Long?
}