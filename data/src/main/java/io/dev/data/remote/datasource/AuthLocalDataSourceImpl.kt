package io.dev.data.remote.datasource

import io.dev.data.local.dao.SessionDao
import io.dev.data.local.dao.UserDao
import io.dev.data.local.entity.SessionEntity
import io.dev.data.local.entity.UserEntity
import io.dev.data.mapper.toDomain
import io.dev.data.security.PasswordHasher
import io.dev.domain.datasource.AuthLocalDataSource
import io.dev.domain.model.User
import javax.inject.Inject

class AuthLocalDataSourceImpl @Inject constructor(
    private val userDao: UserDao,
    private val sessionDao: SessionDao
) : AuthLocalDataSource {
    override suspend fun createUser(email: String, password: String): User {
        val normalizedEmail = email.trim().lowercase()
        require(normalizedEmail.isNotBlank()) { "Email is required" }
        require(password.length >= 6) { "Password must be at least 6 characters" }

        if (userDao.findByEmail(normalizedEmail) != null) {
            throw IllegalStateException("Email already registered")
        }

        val salt = PasswordHasher.createSalt()
        val hash = PasswordHasher.hash(password.toCharArray(), salt)

        val nowSec = System.currentTimeMillis() / 1000L
        val id = userDao.insert(
            UserEntity(
                email = normalizedEmail,
                passwordSaltBase64 = PasswordHasher.toB64(salt),
                passwordHashBase64 = PasswordHasher.toB64(hash),
                createdAtEpochSec = nowSec
            )
        )
        val saved = userDao.findById(id) ?: error("Failed to read created user")
        return saved.toDomain()
    }

    override suspend fun login(email: String, password: String): User {
        val normalizedEmail = email.trim().lowercase()
        val user = userDao.findByEmail(normalizedEmail)
            ?: throw IllegalStateException("Invalid email or password")

        val salt = PasswordHasher.fromB64(user.passwordSaltBase64)
        val expectedHash = PasswordHasher.fromB64(user.passwordHashBase64)
        val actualHash = PasswordHasher.hash(password.toCharArray(), salt)

        if (!actualHash.contentEquals(expectedHash)) {
            throw IllegalStateException("Invalid email or password")
        }
        return user.toDomain()
    }

    override suspend fun setSession(userId: Long) {
        sessionDao.upsert(SessionEntity(userId = userId))
    }

    override suspend fun clearSession() {
        sessionDao.clear()
    }

    override suspend fun getSessionUserId(): Long? = sessionDao.getUserId()

}