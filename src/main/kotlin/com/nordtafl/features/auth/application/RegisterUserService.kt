package com.nordtafl.features.auth.application

import com.nordtafl.features.user.domain.model.User
import com.nordtafl.features.user.domain.model.value.Email
import com.nordtafl.features.auth.domain.model.value.Password
import com.nordtafl.features.user.domain.model.value.UserRole
import com.nordtafl.features.user.domain.model.value.UserStatus
import com.nordtafl.features.auth.domain.port.`in`.OtpPurpose
import com.nordtafl.features.auth.domain.port.`in`.RegisterUserCommand
import com.nordtafl.features.auth.domain.port.`in`.RegisterUserUseCase
import com.nordtafl.features.auth.domain.port.`in`.RequestOtpCommand
import com.nordtafl.features.auth.domain.port.`in`.RequestOtpUseCase
import com.nordtafl.features.auth.domain.port.out.PasswordHasherPort
import com.nordtafl.features.user.domain.port.out.UserRepositoryPort
import com.nordtafl.shared.exception.ConflictException
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.Instant

@Service
class RegisterUserService(
    private val userRepository: UserRepositoryPort,
    private val passwordHasher: PasswordHasherPort,
    private val requestOtpUseCase: RequestOtpUseCase
) : RegisterUserUseCase {

    private val log = LoggerFactory.getLogger(RegisterUserService::class.java)

    @Transactional
    override fun register(command: RegisterUserCommand): User {
        val email = Email(command.correo)
        val passwordObj = Password(command.password)
        val existingUser = userRepository.findByEmail(email)

        if (existingUser != null) {
            if (existingUser.estado == UserStatus.ACTIVO) {
                log.warn("Intento de registro con correo ya ACTIVO: ${email.value}")
                throw ConflictException("Este correo ya tiene una cuenta activa. Por favor, inicia sesión.", "USER_ALREADY_EXISTS")
            }

            log.info("Correo PENDIENTE detectado. Reanudando registro para: ${email.value}")

            val updatedUser = existingUser.copy(
                nombre = command.nombre,
                passwordHash = passwordHasher.hash(passwordObj),
                rol = UserRole.valueOf(command.rol.uppercase()),
                aceptoTerminos = command.aceptoTerminos,
                updatedAt = Instant.now()
            )
            val savedUser = userRepository.save(updatedUser)

            requestOtpUseCase.request(RequestOtpCommand(correo = email.value, proposito = OtpPurpose.VERIFICACION_CUENTA))
            return savedUser
        }

        log.info("Registrando nuevo usuario con correo: ${email.value}")

        val newUser = User(
            id = null,
            nombre = command.nombre,
            correo = email,
            passwordHash = passwordHasher.hash(passwordObj),
            rol = UserRole.valueOf(command.rol.uppercase()),
            estado = UserStatus.PENDIENTE_VERIFICACION,
            emailVerificado = false,
            aceptoTerminos = command.aceptoTerminos, // <-- SOLO UNA VEZ AQUÍ
            createdAt = Instant.now()
        )

        val savedUser = userRepository.save(newUser)

        requestOtpUseCase.request(RequestOtpCommand(correo = email.value, proposito = OtpPurpose.VERIFICACION_CUENTA))
        return savedUser
    }
}