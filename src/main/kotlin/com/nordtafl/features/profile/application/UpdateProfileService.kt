package com.nordtafl.features.profile.application

import com.nordtafl.features.user.domain.model.User
import com.nordtafl.features.profile.domain.port.`in`.UpdateProfileCommand
import com.nordtafl.features.profile.domain.port.`in`.UpdateProfileUseCase
import com.nordtafl.features.user.domain.port.out.UserRepositoryPort
import com.nordtafl.shared.exception.ResourceNotFoundException
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class UpdateProfileService(
    private val userRepository: UserRepositoryPort
) : UpdateProfileUseCase {

    @Transactional
    override fun execute(command: UpdateProfileCommand): User {
        val user = userRepository.findById(command.userId)
            ?: throw ResourceNotFoundException("USER_NOT_FOUND", "Usuario no encontrado")

        val updatedUser = user.copy(nombre = command.nuevoNombre)
        return userRepository.save(updatedUser)
    }
}