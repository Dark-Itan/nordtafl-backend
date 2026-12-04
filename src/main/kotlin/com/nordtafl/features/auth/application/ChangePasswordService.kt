package com.nordtafl.features.auth.application

import com.nordtafl.features.auth.domain.model.value.Password
import com.nordtafl.features.auth.domain.port.`in`.ChangePasswordCommand
import com.nordtafl.features.auth.domain.port.`in`.ChangePasswordUseCase
import com.nordtafl.features.auth.domain.port.out.PasswordHasherPort
import com.nordtafl.features.user.domain.port.out.UserRepositoryPort
import com.nordtafl.shared.exception.ResourceNotFoundException
import com.nordtafl.shared.exception.ValidationException
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.util.UUID

@Service
class ChangePasswordService(
    private val userRepository: UserRepositoryPort,
    private val passwordHasher: PasswordHasherPort
) : ChangePasswordUseCase {

    @Transactional
    override fun execute(command: ChangePasswordCommand) {
        val user = userRepository.findById(command.userId)
            ?: throw ResourceNotFoundException("USER_NOT_FOUND", "Usuario no encontrado")

        // 1. Validar que la contraseña actual sea correcta
        val currentPasswordObj = Password(command.currentPassword)
        if (!passwordHasher.verify(currentPasswordObj, user.passwordHash)) {
            throw ValidationException("La contraseña actual es incorrecta", "INVALID_CURRENT_PASSWORD", "currentPassword")
        }

        // 2. Validar y hashear la nueva contraseña
        val newPasswordObj = Password(command.newPassword)
        val newHash = passwordHasher.hash(newPasswordObj)

        // 3. Guardar
        userRepository.save(user.copy(passwordHash = newHash))
    }
}