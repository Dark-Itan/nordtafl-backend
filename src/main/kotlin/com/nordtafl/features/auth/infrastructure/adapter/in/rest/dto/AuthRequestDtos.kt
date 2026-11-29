package com.nordtafl.features.auth.infrastructure.adapter.`in`.rest.dto

import io.swagger.v3.oas.annotations.media.Schema
import jakarta.validation.constraints.Email
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Pattern
import jakarta.validation.constraints.Size
import jakarta.validation.constraints.AssertTrue

@Schema(description = "Datos requeridos para registrar un nuevo usuario")
data class RegisterRequest(
    @field:Schema(description = "Nombre completo del usuario", example = "Mariana López", requiredMode = Schema.RequiredMode.REQUIRED)
    @field:NotBlank(message = "El nombre es obligatorio")
    @field:Size(min = 2, max = 100, message = "El nombre debe tener entre 2 y 100 caracteres")
    @field:Pattern(
        regexp = "^[a-zA-ZáéíóúÁÉÍÓÚñÑ\\s]+$",
        message = "El nombre solo puede contener letras y espacios"
    )
    val nombre: String,

    @field:Schema(description = "Correo electrónico del usuario", example = "jugador@nordtafl.com", requiredMode = Schema.RequiredMode.REQUIRED)
    @field:NotBlank(message = "El correo es obligatorio")
    @field:Email(message = "El correo no tiene un formato valido")
    @field:Size(max = 254, message = "El correo no puede superar los 254 caracteres")
    val correo: String,

    @field:Schema(description = "Contraseña del usuario (mín. 8 caracteres, 1 mayúscula, 1 minúscula, 1 número, 1 símbolo !@#)", example = "Password123!", requiredMode = Schema.RequiredMode.REQUIRED)
    @field:NotBlank(message = "La contrasena es obligatoria")
    @field:Size(min = 8, max = 128, message = "La contrasena debe tener entre 8 y 128 caracteres")
    @field:Pattern(
        regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[!@#]).+$",
        message = "La contrasena debe tener al menos una mayuscula, una minuscula, un numero y un simbolo (!, @, #)"
    )
    val password: String,

    @field:Schema(description = "Rol del usuario en el sistema", example = "jugador", allowableValues = ["jugador", "admin"], defaultValue = "jugador")
    @field:NotBlank(message = "El rol es obligatorio")
    @field:Pattern(
        regexp = "^(jugador|admin)$",
        message = "El rol debe ser 'jugador' o 'admin'"
    )
    val rol: String = "jugador",

    @field:Schema(description = "Aceptación de términos y condiciones", example = "true", requiredMode = Schema.RequiredMode.REQUIRED)
    @field:AssertTrue(message = "Debes aceptar los terminos y condiciones para registrarte")
    val aceptoTerminos: Boolean = false
)

@Schema(description = "Credenciales de inicio de sesión")
data class LoginRequest(
    @field:Schema(description = "Correo electrónico registrado", example = "jugador@nordtafl.com", requiredMode = Schema.RequiredMode.REQUIRED)
    @field:NotBlank(message = "El correo es obligatorio")
    @field:Email(message = "El correo no tiene un formato valido")
    val correo: String,

    @field:Schema(description = "Contraseña del usuario", example = "Password123!", requiredMode = Schema.RequiredMode.REQUIRED)
    @field:NotBlank(message = "La contraseña es obligatoria")
    val password: String
)

@Schema(description = "Token de refresco para renovar el acceso")
data class LogoutRequest(
    @field:Schema(description = "Refresh Token JWT", example = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...", requiredMode = Schema.RequiredMode.REQUIRED)
    @field:NotBlank(message = "El refresh token es obligatorio")
    val refreshToken: String
)

@Schema(description = "Solicitud para enviar un código OTP")
data class RequestOtpRequest(
    @field:Schema(description = "Correo electrónico del usuario", example = "jugador@nordtafl.com", requiredMode = Schema.RequiredMode.REQUIRED)
    @field:NotBlank(message = "El correo es obligatorio")
    @field:Email(message = "El correo no tiene un formato válido")
    val correo: String,

    @field:Schema(description = "Propósito del OTP", example = "verificacion_cuenta", allowableValues = ["verificacion_cuenta", "recuperacion_password", "accion_sensible", "eliminar_cuenta"], requiredMode = Schema.RequiredMode.REQUIRED)
    @field:NotBlank(message = "El propósito es obligatorio")
    val proposito: String
)

@Schema(description = "Verificación de un código OTP")
data class VerifyOtpRequest(
    @field:Schema(description = "Correo electrónico del usuario", example = "jugador@nordtafl.com", requiredMode = Schema.RequiredMode.REQUIRED)
    @field:NotBlank(message = "El correo es obligatorio")
    @field:Email(message = "El correo no tiene un formato válido")
    val correo: String,

    @field:Schema(description = "Código OTP de 6 dígitos", example = "123456", requiredMode = Schema.RequiredMode.REQUIRED)
    @field:NotBlank(message = "El código es obligatorio")
    @field:Size(min = 6, max = 6, message = "El código debe tener 6 dígitos")
    val codigo: String,

    @field:Schema(description = "Propósito del OTP", example = "verificacion_cuenta", allowableValues = ["verificacion_cuenta", "recuperacion_password", "accion_sensible", "eliminar_cuenta"], requiredMode = Schema.RequiredMode.REQUIRED)
    @field:NotBlank(message = "El propósito es obligatorio")
    val proposito: String
)

@Schema(description = "Solicitud para renovar el token de acceso")
data class RefreshTokenRequest(
    @field:Schema(description = "Refresh Token JWT", example = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...", requiredMode = Schema.RequiredMode.REQUIRED)
    @field:NotBlank(message = "El refresh token es obligatorio")
    val refreshToken: String
)

@Schema(description = "Solicitud para recuperar contraseña")
data class ForgotPasswordRequest(
    @field:Schema(description = "Correo electrónico registrado", example = "jugador@nordtafl.com", requiredMode = Schema.RequiredMode.REQUIRED)
    @field:NotBlank(message = "El correo es obligatorio")
    @field:Email(message = "El correo no tiene un formato válido")
    val correo: String
)

@Schema(description = "Solicitud para restablecer contraseña")
data class ResetPasswordRequest(
    @field:Schema(description = "Correo electrónico registrado", example = "jugador@nordtafl.com", requiredMode = Schema.RequiredMode.REQUIRED)
    @field:NotBlank(message = "El correo es obligatorio")
    @field:Email(message = "El correo no tiene un formato válido")
    val correo: String,

    @field:Schema(description = "Código OTP de recuperación", example = "123456", requiredMode = Schema.RequiredMode.REQUIRED)
    @field:NotBlank(message = "El código es obligatorio")
    val codigo: String,

    @field:Schema(description = "Nueva contraseña (mín. 12 caracteres)", example = "NewPassword123!", requiredMode = Schema.RequiredMode.REQUIRED)
    @field:NotBlank(message = "La nueva contraseña es obligatoria")
    @field:Size(min = 12, max = 128, message = "La contraseña debe tener entre 12 y 128 caracteres")
    val nuevaPassword: String
)

@Schema(description = "Solicitud de inicio de sesión con Google")
data class GoogleLoginRequest(
    @field:Schema(description = "ID Token proporcionado por Google", example = "eyJhbGciOiJSUzI1NiIsImtpZCI6...", requiredMode = Schema.RequiredMode.REQUIRED)
    @field:NotBlank(message = "El ID Token es obligatorio")
    val idToken: String
)

@Schema(description = "Solicitud para cambiar la contraseña")
data class ChangePasswordRequest(
    @field:Schema(description = "Contraseña actual", example = "OldPassword123!", requiredMode = Schema.RequiredMode.REQUIRED)
    @field:NotBlank(message = "La contrasena actual es obligatoria")
    val currentPassword: String,

    @field:Schema(description = "Nueva contraseña (mín. 12 caracteres, 1 mayúscula, 1 minúscula, 1 número, 1 símbolo !@#)", example = "NewPassword123!", requiredMode = Schema.RequiredMode.REQUIRED)
    @field:NotBlank(message = "La nueva contrasena es obligatoria")
    @field:Size(min = 12, max = 128, message = "La contrasena debe tener entre 12 y 128 caracteres")
    @field:Pattern(
        regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[!@#]).+$",
        message = "La nueva contrasena debe tener al menos una mayuscula, una minuscula, un número y un simbolo (!, @, #)"
    )
    val newPassword: String
)