package com.nordtafl.features.auth.application

import com.nordtafl.features.user.domain.model.value.Email
import com.nordtafl.features.auth.domain.port.`in`.RequestOtpCommand
import com.nordtafl.features.auth.domain.port.`in`.RequestOtpResult
import com.nordtafl.features.auth.domain.port.`in`.RequestOtpUseCase
import com.nordtafl.features.auth.domain.port.out.OtpRepositoryPort
import com.nordtafl.features.auth.domain.port.out.OtpSenderPort
import com.nordtafl.features.user.domain.port.out.UserRepositoryPort
import com.nordtafl.shared.exception.TooManyRequestsException
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.security.MessageDigest
import java.security.SecureRandom
import java.time.Duration
import java.time.Instant

@Service
class RequestOtpService(
    private val userRepository: UserRepositoryPort,
    private val otpRepository: OtpRepositoryPort,
    private val otpSender: OtpSenderPort
) : RequestOtpUseCase {

    private val log = LoggerFactory.getLogger(RequestOtpService::class.java)
    private val secureRandom = SecureRandom()

    @Transactional
    override fun request(command: RequestOtpCommand): RequestOtpResult {
        log.info("Solicitando OTP para correo: ${command.correo}, propósito: ${command.proposito}")

        val email = Email(command.correo)

        // 1. GUARDIA DE TRÁFICO: Verificamos el cooldown ANTES de hacer cualquier otra cosa
        val latestOtp = otpRepository.findLatestByEmailAndProposito(email, command.proposito)
        if (latestOtp != null) {
            val secondsSinceLastOtp = Duration.between(latestOtp.createdAt, Instant.now()).seconds
            if (secondsSinceLastOtp < 60) {
                log.warn("Cooldown activo para: ${command.correo}. Intento a los ${secondsSinceLastOtp}s")
                throw TooManyRequestsException(
                    message = "Debes esperar ${60 - secondsSinceLastOtp} segundos para solicitar otro codigo.",
                    code = "OTP_COOLDOWN"
                )
            }
        }

        val user = userRepository.findByEmail(email)

        if (user == null) {
            log.warn("Solicitud de OTP para correo no registrado: ${command.correo}")
            return RequestOtpResult(
                mensaje = "Si el correo existe, recibirás un código en breve.",
                expiraEn = 300
            )
        }

        // 2. Si pasó el cooldown, invalidamos el anterior y generamos uno nuevo
        otpRepository.invalidatePrevious(email, command.proposito)

        val codigo = generateOtpCode()
        val codigoHash = hashToken(codigo)
        val expiraEn = Instant.now().plus(Duration.ofMinutes(5))

        otpRepository.save(
            userId = user.id,
            correo = email,
            codigoHash = codigoHash,
            proposito = command.proposito,
            expiraEn = expiraEn
        )

        otpSender.sendOtp(email = email, codigo = codigo, proposito = command.proposito)

        log.info("OTP enviado exitosamente a: ${command.correo}")

        return RequestOtpResult(
            mensaje = "Si el correo existe, recibirás un código en breve.",
            expiraEn = 300
        )
    }

    private fun generateOtpCode(): String {
        return (100000 + secureRandom.nextInt(900000)).toString()
    }

    private fun hashToken(token: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
        val hashBytes = digest.digest(token.toByteArray())
        return hashBytes.joinToString("") { "%02x".format(it) }
    }
}