package com.nordtafl.features.auth.domain.port.out

data class GoogleUserInfo(
    val email: String,
    val name: String,
    val googleId: String
)

interface GoogleTokenValidatorPort {
    fun validate(idToken: String): GoogleUserInfo?
}