package io.dev.domain.datasource

import io.dev.domain.model.User

interface AuthLocalDataSource {
    suspend fun createUser(email: String, password: String): User
    suspend fun login(email: String, password: String): User

    suspend fun setSession(userId: Long)
    suspend fun clearSession()
    suspend fun getSessionUserId(): Long?
}