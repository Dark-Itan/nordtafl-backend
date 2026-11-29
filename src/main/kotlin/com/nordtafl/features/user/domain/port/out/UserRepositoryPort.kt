package com.nordtafl.features.user.domain.port.out

import com.nordtafl.features.user.domain.model.User
import com.nordtafl.features.user.domain.model.value.Email
import java.util.UUID

interface UserRepositoryPort {

    fun save(user: User): User

    fun findById(id: UUID): User?

    fun findByEmail(email: Email): User?

    fun existsByEmail(email: Email): Boolean

    fun update(user: User): User

    fun deleteById(id: UUID)
}