package com.nordtafl.features.auth.infrastructure.adapter.`in`.rest.dto

import com.nordtafl.shared.dto.UserResponse
import io.swagger.v3.oas.annotations.media.Schema

@Schema(description = "Respuesta exitosa al iniciar sesión")
data class LoginResponse(
    @field:Schema(description = "Token JWT de acceso", example = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...")
    val accessToken: String,

    @field:Schema(description = "Token JWT de refresco", example = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...")
    val refreshToken: String,

    @field:Schema(description = "Tiempo de expiración del access token en segundos", example = "900")
    val expiresIn: Long,

    @field:Schema(description = "Tipo de token", example = "Bearer")
    val tokenType: String,

    @field:Schema(description = "Datos del usuario autenticado")
    val user: UserResponse
)

@Schema(description = "Respuesta exitosa al iniciar sesión con Google")
data class GoogleLoginResponse(
    @field:Schema(description = "Token JWT de acceso", example = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...")
    val accessToken: String,

    @field:Schema(description = "Token JWT de refresco", example = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...")
    val refreshToken: String,

    @field:Schema(description = "Tiempo de expiración del access token en segundos", example = "900")
    val expiresIn: Long,

    @field:Schema(description = "Tipo de token", example = "Bearer")
    val tokenType: String,

    @field:Schema(description = "Datos del usuario autenticado")
    val user: UserResponse,

    @field:Schema(description = "Indica si el usuario es nuevo en el sistema", example = "false")
    val isNewUser: Boolean
)

@Schema(description = "Respuesta exitosa al renovar el token")
data class RefreshTokenResponse(
    @field:Schema(description = "Nuevo token JWT de acceso", example = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...")
    val accessToken: String,

    @field:Schema(description = "Nuevo token JWT de refresco", example = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...")
    val refreshToken: String,

    @field:Schema(description = "Tiempo de expiración del access token en segundos", example = "900")
    val expiresIn: Long,

    @field:Schema(description = "Tipo de token", example = "Bearer")
    val tokenType: String
)

@Schema(description = "Respuesta al solicitar un código OTP")
data class RequestOtpResponse(
    @field:Schema(description = "Mensaje informativo sobre el envío del OTP", example = "Si el correo existe, recibirás un código en breve.")
    val mensaje: String,

    @field:Schema(description = "Tiempo de expiración del OTP en segundos", example = "300")
    val expiraEn: Long
)

@Schema(description = "Respuesta al verificar un código OTP")
data class VerifyOtpResponse(
    @field:Schema(description = "Indica si el OTP fue verificado correctamente", example = "true")
    val verificado: Boolean,

    @field:Schema(description = "Propósito del OTP verificado", example = "eliminar_cuenta")
    val proposito: String,

    @field:Schema(description = "Mensaje informativo", example = "Código verificado. Tienes 5 minutos para confirmar la acción.")
    val mensaje: String,

    @field:Schema(description = "Token de acceso o confirmación (solo para acciones sensibles)", example = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...")
    val accessToken: String? = null,

    @field:Schema(description = "Token de refresco (solo en login)", example = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...")
    val refreshToken: String? = null,

    @field:Schema(description = "Datos del usuario (si aplica)")
    val user: UserResponse? = null
)

@Schema(description = "Respuesta al solicitar recuperación de contraseña")
data class ForgotPasswordResponse(
    @field:Schema(description = "Mensaje informativo", example = "Si el correo existe, recibirás instrucciones en breve.")
    val mensaje: String,

    @field:Schema(description = "Tiempo de expiración del enlace en segundos", example = "900")
    val expiraEn: Long
)

@Schema(description = "Respuesta al restablecer la contraseña")
data class ResetPasswordResponse(
    @field:Schema(description = "Mensaje de éxito", example = "Contraseña actualizada correctamente.")
    val mensaje: String
)

@Schema(description = "Respuesta cuando se requiere verificación adicional para login con Google")
data class GoogleLoginVerificationResponse(
    @field:Schema(description = "Indica si se requiere verificación", example = "true")
    val requiereVerificacion: Boolean,

    @field:Schema(description = "Correo al que se envió el OTP", example = "nuevo@nordtafl.com")
    val correo: String,

    @field:Schema(description = "Mensaje informativo", example = "Revisa tu correo para verificar tu cuenta.")
    val mensaje: String
)