package com.nordtafl.features.auth.application

import com.nordtafl.features.user.domain.model.User
import com.nordtafl.features.user.domain.model.value.Email
import com.nordtafl.features.user.domain.model.value.UserRole
import com.nordtafl.features.user.domain.model.value.UserStatus
import com.nordtafl.features.auth.domain.port.`in`.GoogleLoginCommand
import com.nordtafl.features.auth.domain.port.`in`.GoogleLoginResult
import com.nordtafl.features.auth.domain.port.`in`.GoogleLoginUseCase
import com.nordtafl.features.auth.domain.port.`in`.OtpPurpose
import com.nordtafl.features.auth.domain.port.`in`.RequestOtpCommand
import com.nordtafl.features.auth.domain.port.`in`.RequestOtpUseCase
import com.nordtafl.features.auth.domain.port.out.GoogleTokenValidatorPort
import com.nordtafl.features.auth.domain.port.out.TokenGeneratorPort
import com.nordtafl.features.user.domain.port.out.EmailValidationOutcome
import com.nordtafl.features.user.domain.port.out.EmailValidatorPort
import com.nordtafl.features.user.domain.port.out.UserRepositoryPort
import com.nordtafl.shared.exception.UnauthorizedException
import com.nordtafl.shared.exception.ValidationException
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import java.time.Instant

@Service
class GoogleLoginService(
    private val googleTokenValidator: GoogleTokenValidatorPort,
    private val userRepository: UserRepositoryPort,
    private val tokenGenerator: TokenGeneratorPort,
    private val requestOtpUseCase: RequestOtpUseCase,
    private val emailValidator: EmailValidatorPort
) : GoogleLoginUseCase {

    private val log = LoggerFactory.getLogger(GoogleLoginService::class.java)

    override fun loginWithGoogle(command: GoogleLoginCommand): GoogleLoginResult {
        log.info("Iniciando login con Google")

        val googleUser = googleTokenValidator.validate(command.idToken)
            ?: throw UnauthorizedException("Token de Google invalido", "INVALID_GOOGLE_TOKEN")

        var user = userRepository.findByEmail(Email(googleUser.email))
        var isNewUser = false

        if (user == null) {
            when (emailValidator.validate(Email(googleUser.email).normalized())) {
                EmailValidationOutcome.Invalid -> {
                    log.warn(
                        "Login con Google rechazado por correo no permitido (dominio=${googleUser.email.substringAfter('@')})"
                    )
                    throw ValidationException(
                        code = "EMAIL_NOT_ALLOWED",
                        message = "El correo no es válido o es un dominio temporal no permitido",
                        field = "correo"
                    )
                }

                EmailValidationOutcome.Unverifiable -> {
                    log.warn(
                        "No se pudo verificar el correo de Google; se permite el registro (dominio=${googleUser.email.substringAfter('@')})"
                    )
                }

                EmailValidationOutcome.Valid -> Unit
            }

            log.info("Registrando nuevo usuario desde Google: ${googleUser.email}")
            user = userRepository.save(
                User(
                    id = null,
                    nombre = googleUser.name,
                    correo = Email(googleUser.email),
                    passwordHash = "",
                    rol = UserRole.JUGADOR,
                    estado = UserStatus.PENDIENTE_VERIFICACION,
                    emailVerificado = false,
                    googleId = googleUser.googleId,
                    createdAt = Instant.now()
                )
            )
            isNewUser = true

            log.info("Enviando OTP de verificación al nuevo usuario de Google: ${googleUser.email}")
            try {
                requestOtpUseCase.request(
                    RequestOtpCommand(
                        correo = googleUser.email,
                        proposito = OtpPurpose.VERIFICACION_CUENTA
                    )
                )
            } catch (e: Exception) {
                log.warn("No se pudo enviar el OTP automático: ${e.message}")
            }
        } else {
            log.info("Usuario de Google ya existe: ${googleUser.email}")
        }

        //  LANZAMOS EXCEPCIÓN
        if (user.estado != UserStatus.ACTIVO) {
            log.warn("El usuario ${googleUser.email} está en estado ${user.estado}. Se requiere OTP.")

            return GoogleLoginResult(
                accessToken = null,
                refreshToken = null,
                accessTokenExpiresIn = 0,
                user = null,
                isNewUser = isNewUser,
                requiereVerificacion = true,
                correoParaOtp = googleUser.email
            )
        }

        val tokens = tokenGenerator.generateTokens(user)

        return GoogleLoginResult(
            accessToken = tokens.accessToken,
            refreshToken = tokens.refreshToken,
            accessTokenExpiresIn = tokens.accessTokenExpiresIn,
            user = user,
            isNewUser = isNewUser,
            requiereVerificacion = false,
            correoParaOtp = null
        )
    }
}