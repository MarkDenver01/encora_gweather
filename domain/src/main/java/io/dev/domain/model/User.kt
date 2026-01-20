package io.dev.domain.model

data class User(
    val id: Long,
    val email: String,
    val createdAtEpochSec: Long,
)