package com.nordtafl.features.auth.domain.port.`in`

import com.nordtafl.features.user.domain.model.User

data class VerifyOtpCommand(
    val correo: String,
    val codigo: String,
    val proposito: OtpPurpose
)

data class VerifyOtpResult(
    val verificado: Boolean,
    val proposito: OtpPurpose,
    val mensaje: String,
    val accessToken: String? = null,
    val refreshToken: String? = null,
    val user: User? = null
)

interface VerifyOtpUseCase {

    fun verify(command: VerifyOtpCommand): VerifyOtpResult
}