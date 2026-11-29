package com.nordtafl.features.auth.application

import com.nordtafl.features.user.domain.model.value.Email
import com.nordtafl.features.user.domain.model.value.UserStatus
import com.nordtafl.features.auth.domain.port.`in`.OtpPurpose
import com.nordtafl.features.auth.domain.port.`in`.VerifyOtpCommand
import com.nordtafl.features.auth.domain.port.`in`.VerifyOtpResult
import com.nordtafl.features.auth.domain.port.`in`.VerifyOtpUseCase
import com.nordtafl.features.auth.domain.port.out.OtpRepositoryPort
import com.nordtafl.features.auth.domain.port.out.TokenGeneratorPort
import com.nordtafl.features.user.domain.port.out.UserRepositoryPort
import com.nordtafl.shared.exception.ValidationException
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.security.MessageDigest
import java.time.Instant

@Service
class VerifyOtpService(
    private val userRepository: UserRepositoryPort,
    private val otpRepository: OtpRepositoryPort,
    private val tokenGenerator: TokenGeneratorPort
) : VerifyOtpUseCase {

    private val log = LoggerFactory.getLogger(VerifyOtpService::class.java)

    @Transactional
    override fun verify(command: VerifyOtpCommand): VerifyOtpResult {
        log.info("Verificando OTP para correo: ${command.correo}, propósito: ${command.proposito}")

        val email = Email(command.correo)
        val codigoHash = hashToken(command.codigo)

        val otp = otpRepository.findLatestByEmailAndProposito(email, command.proposito)
            ?: throw ValidationException(
                code = "OTP_INVALID",
                message = "Código inválido o expirado",
                field = "codigo"
            )

        if (otp.expiraEn.isBefore(Instant.now())) {
            log.warn("OTP expirado para correo: ${command.correo}")
            throw ValidationException(
                code = "OTP_EXPIRED",
                message = "El código ha expirado. Solicita uno nuevo.",
                field = "codigo"
            )
        }

        if (otp.usado) {
            throw ValidationException(
                code = "OTP_ALREADY_USED",
                message = "El código ya fue utilizado",
                field = "codigo"
            )
        }

        if (otp.intentos >= otp.maxIntentos) {
            throw ValidationException(
                code = "OTP_MAX_ATTEMPTS",
                message = "Has superado el número máximo de intentos",
                field = "codigo"
            )
        }

        if (otp.codigoHash != codigoHash) {
            otpRepository.incrementAttempts(otp.id)
            log.warn("Intento fallido de OTP para correo: ${command.correo}")
            throw ValidationException(
                code = "OTP_INVALID",
                message = "Código inválido",
                field = "codigo"
            )
        }

        otpRepository.markAsUsed(otp.id)

        var user = userRepository.findByEmail(email)

        // Si es verificación de cuenta y el usuario está pendiente, lo activamos
        if (command.proposito == OtpPurpose.VERIFICACION_CUENTA && user != null && user.estado == UserStatus.PENDIENTE_VERIFICACION) {
            user = user.copy(
                estado = UserStatus.ACTIVO,
                emailVerificado = true
            )
            userRepository.update(user)
            log.info("Cuenta activada para usuario: ${user.id}")
        }

        // GENERAMOS LOS TOKENS
        if (user != null) {
            if (command.proposito == OtpPurpose.ELIMINAR_CUENTA || command.proposito == OtpPurpose.ACCION_SENSIBLE) {
                // Aseguramos que el ID no sea nulo (el usuario existe, por ende tiene ID)
                val userId = user.id ?: throw IllegalStateException("Usuario sin ID en base de datos")

                val confirmation = tokenGenerator.generateConfirmationToken(userId, command.proposito.name)
                log.info("OTP de acción sensible verificado. Confirmation token generado para: ${command.correo}")

                return VerifyOtpResult(
                    verificado = true,
                    proposito = command.proposito,
                    mensaje = "Código verificado. Tienes 5 minutos para confirmar la acción.",
                    accessToken = confirmation.token,
                    refreshToken = null,
                    user = user
                )
            }

            // FLUJO 2: LOGIN NORMAL / VERIFICACIÓN DE CUENTA
            val tokens = tokenGenerator.generateTokens(user)
            log.info("OTP verificado exitosamente y tokens generados para: ${command.correo}")

            return VerifyOtpResult(
                verificado = true,
                proposito = command.proposito,
                mensaje = "Código verificado correctamente.",
                accessToken = tokens.accessToken,
                refreshToken = tokens.refreshToken,
                user = user
            )
        }

        return VerifyOtpResult(
            verificado = true,
            proposito = command.proposito,
            mensaje = "Código verificado correctamente."
        )
    }

    private fun hashToken(token: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
        val hashBytes = digest.digest(token.toByteArray())
        return hashBytes.joinToString("") { "%02x".format(it) }
    }
}