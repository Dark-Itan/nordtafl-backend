package com.nordtafl.features.auth.domain.port.`in`

import com.nordtafl.features.user.domain.model.User

data class GoogleLoginCommand(val idToken: String)

data class GoogleLoginResult(
    val accessToken: String?,
    val refreshToken: String?,
    val accessTokenExpiresIn: Long,
    val user: User?,
    val isNewUser: Boolean,
    val requiereVerificacion: Boolean,
    val correoParaOtp: String?
)

interface GoogleLoginUseCase {
    fun loginWithGoogle(command: GoogleLoginCommand): GoogleLoginResult
}