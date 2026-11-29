package com.nordtafl.features.auth.domain.port.out

import com.nordtafl.features.user.domain.model.User
import java.util.UUID

data class GeneratedTokens(
    val accessToken: String,
    val refreshToken: String,
    val accessTokenExpiresIn: Long,
    val refreshTokenExpiresIn: Long
)

data class ConfirmationToken(
    val token: String,
    val jti: String
)

interface TokenGeneratorPort {
    fun generateTokens(user: User): GeneratedTokens
    fun validateAccessToken(token: String): UUID?
    fun extractUserId(token: String): UUID?
    fun generateConfirmationToken(userId: UUID, scope: String): ConfirmationToken
    fun validateConfirmationToken(token: String, expectedScope: String): Pair<UUID, String>?
}