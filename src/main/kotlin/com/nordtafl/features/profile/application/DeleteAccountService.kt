package com.nordtafl.features.profile.application

import com.nordtafl.features.auth.domain.port.out.TokenGeneratorPort
import com.nordtafl.features.profile.domain.port.`in`.DeleteAccountUseCase
import com.nordtafl.features.profile.domain.port.out.GameCleanupPort
import com.nordtafl.features.user.domain.port.out.UserRepositoryPort
import com.nordtafl.shared.exception.ValidationException
import org.slf4j.LoggerFactory
import org.springframework.data.redis.core.StringRedisTemplate
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.Duration
import java.util.UUID

@Service
class DeleteAccountService(
    private val userRepository: UserRepositoryPort,
    private val gameCleanupPort: GameCleanupPort,
    private val tokenGenerator: TokenGeneratorPort,
    private val redisTemplate: StringRedisTemplate // <-- INYECTAMOS REDIS
) : DeleteAccountUseCase {

    private val log = LoggerFactory.getLogger(DeleteAccountService::class.java)

    @Transactional
    override fun deleteAccount(userId: UUID, confirmationToken: String) {
        log.info("Iniciando eliminación de cuenta para usuario: {}", userId)

        // 1. Validar token de confirmación y extraer JTI
        val (tokenUserId, jti) = tokenGenerator.validateConfirmationToken(confirmationToken, "ELIMINAR_CUENTA")
            ?: throw ValidationException("INVALID_TOKEN", "Token de confirmación inválido o expirado")

        // 2. Verificar que el token pertenezca al usuario autenticado
        if (tokenUserId != userId) {
            throw ValidationException("TOKEN_MISMATCH", "El token no pertenece al usuario autenticado")
        }

        // 3. Verificar en Redis si el JTI ya fue usado
        val redisKey = "used_confirmation_jti:$jti"
        if (redisTemplate.hasKey(redisKey) == true) {
            log.warn("Intento de reuso de token detectado para JTI: {}", jti)
            throw ValidationException("TOKEN_REPLAYED", "Este token ya ha sido utilizado")
        }

        // 4. Marcar el token como usado ANTES de borrar
        redisTemplate.opsForValue().set(redisKey, "used", Duration.ofMinutes(5))

        // 5. Ejecutar la eliminación (Transaccional)
        userRepository.findById(userId)
            ?: throw ValidationException("USER_NOT_FOUND", "Usuario no encontrado")

        gameCleanupPort.deleteAllByUserId(userId)
        userRepository.deleteById(userId)

        log.info("Cuenta eliminada permanentemente: {}", userId)
    }
}