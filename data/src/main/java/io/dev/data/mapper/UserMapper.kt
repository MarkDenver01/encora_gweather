package io.dev.data.mapper

import io.dev.data.local.entity.UserEntity
import io.dev.domain.model.User

fun UserEntity.toDomain(): User = User(
    id = id,
    email = email,
    createdAtEpochSec = createdAtEpochSec
)