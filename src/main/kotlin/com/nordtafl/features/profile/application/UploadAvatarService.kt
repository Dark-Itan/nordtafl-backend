package com.nordtafl.features.profile.application

import com.nordtafl.features.profile.domain.port.`in`.UploadAvatarCommand
import com.nordtafl.features.profile.domain.port.`in`.UploadAvatarResult
import com.nordtafl.features.profile.domain.port.`in`.UploadAvatarUseCase
import com.nordtafl.features.profile.domain.port.out.CloudinaryPort
import com.nordtafl.features.user.domain.port.out.UserRepositoryPort
import com.nordtafl.shared.exception.ResourceNotFoundException
import com.nordtafl.shared.exception.ValidationException
import org.apache.tika.Tika
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.io.ByteArrayInputStream
import javax.imageio.ImageIO

@Service
class UploadAvatarService(
    private val userRepository: UserRepositoryPort,
    private val cloudinary: CloudinaryPort
) : UploadAvatarUseCase {

    private val log = LoggerFactory.getLogger(UploadAvatarService::class.java)

    @Transactional
    override fun uploadAvatar(command: UploadAvatarCommand): UploadAvatarResult {
        log.info("Subiendo avatar para usuario: ${command.userId}")

        validateImage(command.contentType, command.fileBytes.size.toLong(), command.fileBytes)

        val user = userRepository.findById(command.userId)
            ?: throw ResourceNotFoundException(
                resource = "Usuario",
                id = command.userId.toString()
            )

        val avatarUrl = cloudinary.uploadAvatar(
            userId = command.userId.toString(),
            fileName = command.fileName,
            contentType = command.contentType,
            bytes = command.fileBytes
        )

        val updatedUser = user.copy(avatarUrl = avatarUrl)
        userRepository.update(updatedUser)

        log.info("Avatar actualizado para usuario: ${command.userId}")

        return UploadAvatarResult(
            avatarUrl = avatarUrl,
            mensaje = "Avatar actualizado correctamente."
        )
    }

    private fun validateImage(contentType: String, size: Long, fileBytes: ByteArray) {
        // 1. Validar tamaño
        val maxSize = 5 * 1024 * 1024L
        if (size > maxSize) {
            throw ValidationException(
                code = "AVATAR_TOO_LARGE",
                message = "El avatar no puede superar los 5 MB.",
                field = "avatar"
            )
        }
        if (size == 0L) {
            throw ValidationException(
                code = "AVATAR_EMPTY",
                message = "El archivo está vacío.",
                field = "avatar"
            )
        }

        // 2. Validar MIME real con Tika
        val tika = Tika()
        val detectedMime = tika.detect(fileBytes)
        val allowedMimes = listOf("image/jpeg", "image/png", "image/webp")
        if (detectedMime !in allowedMimes) {
            throw ValidationException(
                code = "INVALID_AVATAR_FORMAT",
                message = "El archivo no es una imagen válida (detectado: $detectedMime).",
                field = "avatar"
            )
        }

        // 3. Verificar que se puede decodificar como imagen
        val image = ImageIO.read(ByteArrayInputStream(fileBytes))
            ?: throw ValidationException(
                code = "INVALID_IMAGE",
                message = "El archivo no se puede decodificar como imagen.",
                field = "avatar"
            )

        // 4. Limitar dimensiones
        if (image.width > 1024 || image.height > 1024) {
            throw ValidationException(
                code = "IMAGE_TOO_LARGE",
                message = "La imagen no puede superar 1024x1024 píxeles.",
                field = "avatar"
            )
        }
    }
}