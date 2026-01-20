package io.dev.data.repository

import io.dev.domain.datasource.AuthLocalDataSource
import io.dev.domain.model.User
import io.dev.domain.repository.AuthRepository
import javax.inject.Inject

class AuthRepositoryImpl @Inject constructor(
    private val local: AuthLocalDataSource
) : AuthRepository {

    override suspend fun register(email: String, passwordPlain: String): User {
        val user = local.createUser(email, passwordPlain)
        local.setSession(user.id)
        return user
    }

    override suspend fun login(email: String, passwordPlain: String): User {
        val user = local.login(email, passwordPlain)
        local.setSession(user.id)
        return user
    }

    override suspend fun setLoggedIn(userId: Long) = local.setSession(userId)

    override suspend fun logout() = local.clearSession()

    override suspend fun currentUserId(): Long? = local.getSessionUserId()
}