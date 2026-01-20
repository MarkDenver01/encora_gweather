package io.dev.domain.usecases

import io.dev.domain.model.User
import io.dev.domain.repository.AuthRepository
import javax.inject.Inject

class RegisterUseCase @Inject constructor(
    private val repo: AuthRepository
) {
    suspend operator fun invoke(email: String, password: String): User {
        return repo.register(email, password)
    }
}

class LoginUseCase @Inject constructor(
    private val repo: AuthRepository
) {
    suspend operator fun invoke(email: String, password: String): User {
        return repo.login(email, password)
    }
}

class GetSessionUserIdUseCase @Inject constructor(
    private val repo: AuthRepository
) {
    suspend operator fun invoke(): Long? = repo.currentUserId()
}

class LogoutUseCase @Inject constructor(
    private val repo: AuthRepository
) {
    suspend operator fun invoke() = repo.logout()
}