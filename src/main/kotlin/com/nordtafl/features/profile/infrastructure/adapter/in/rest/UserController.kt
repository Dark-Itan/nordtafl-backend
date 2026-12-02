package com.nordtafl.features.profile.infrastructure.adapter.`in`.rest

import com.nordtafl.features.profile.domain.port.`in`.DeleteAccountUseCase
import com.nordtafl.features.profile.domain.port.`in`.GetProfileCommand
import com.nordtafl.features.profile.domain.port.`in`.GetProfileUseCase
import com.nordtafl.features.profile.domain.port.`in`.UploadAvatarCommand
import com.nordtafl.features.profile.domain.port.`in`.UploadAvatarUseCase
import com.nordtafl.features.profile.infrastructure.adapter.`in`.rest.dto.UploadAvatarResponse
import com.nordtafl.shared.dto.UserResponse
import com.nordtafl.features.profile.domain.model.UserStats
import com.nordtafl.features.profile.domain.port.`in`.GetStatsUseCase
import com.nordtafl.shared.config.MetaFactory
import com.nordtafl.shared.dto.ApiResponse
import com.nordtafl.shared.dto.ErrorResponse
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.Parameter
import io.swagger.v3.oas.annotations.media.Content
import io.swagger.v3.oas.annotations.media.Schema
import io.swagger.v3.oas.annotations.responses.ApiResponse as SwaggerApiResponse
import io.swagger.v3.oas.annotations.responses.ApiResponses
import io.swagger.v3.oas.annotations.security.SecurityRequirement
import io.swagger.v3.oas.annotations.tags.Tag
import org.slf4j.LoggerFactory
import org.springframework.http.MediaType
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestAttribute
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.multipart.MultipartFile
import java.util.UUID
import com.nordtafl.features.profile.domain.port.`in`.UpdateProfileCommand
import com.nordtafl.features.profile.domain.port.`in`.UpdateProfileUseCase
import com.nordtafl.features.profile.infrastructure.adapter.`in`.rest.dto.UpdateProfileRequest
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import jakarta.validation.Valid
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.RequestHeader
import com.nordtafl.features.profile.infrastructure.adapter.`in`.rest.dto.UserStatsResponse
import io.swagger.v3.oas.annotations.enums.ParameterIn

@RestController
@RequestMapping("/api/v1/users")
@Tag(name = "Perfil de Usuario", description = "Endpoints para gestionar el perfil, estadísticas y cuenta del jugador")
class UserController(
    private val getProfileUseCase: GetProfileUseCase,
    private val uploadAvatarUseCase: UploadAvatarUseCase,
    private val getStatsUseCase: GetStatsUseCase,
    private val updateProfileUseCase: UpdateProfileUseCase,
    private val deleteAccountUseCase: DeleteAccountUseCase,
    private val metaFactory: MetaFactory
) {

    private val log = LoggerFactory.getLogger(UserController::class.java)

    @Operation(
        summary = "Obtener mi perfil",
        description = "Devuelve los datos del usuario autenticado usando el token JWT.",
        security = [SecurityRequirement(name = "bearerAuth")]
    )
    @ApiResponses(
        value = [
            SwaggerApiResponse(
                responseCode = "200",
                description = "Perfil obtenido exitosamente.",
                content = [Content(schema = Schema(implementation = UserResponse::class))]
            ),
            SwaggerApiResponse(
                responseCode = "401",
                description = "No autorizado (token inválido o expirado).",
                content = [Content(schema = Schema(implementation = ErrorResponse::class))]
            ),
            SwaggerApiResponse(
                responseCode = "500",
                description = "Error interno del servidor",
                content = [Content(schema = Schema(implementation = ErrorResponse::class))]
            )
        ]
    )
    @GetMapping("/me")
    fun getProfile(
        @RequestAttribute("userId") userId: UUID
    ): ResponseEntity<ApiResponse<UserResponse>> {
        log.info("GET /api/v1/users/me")

        val user = getProfileUseCase.getProfile(GetProfileCommand(userId = userId))

        return ResponseEntity.ok(
            ApiResponse.success(
                UserResponse(
                    id = user.id.toString(),
                    nombre = user.nombre,
                    correo = user.correo.value,
                    rol = user.rol.name.lowercase(),
                    estado = user.estado.name.lowercase(),
                    emailVerificado = user.emailVerificado,
                    avatarUrl = user.avatarUrl,
                    ultimoAcceso = user.ultimoAcceso,
                    creadoEn = user.createdAt
                ),
                metaFactory.build()
            )
        )
    }

    @Operation(
        summary = "Subir avatar",
        description = "Sube una nueva imagen de perfil para el usuario autenticado.",
        security = [SecurityRequirement(name = "bearerAuth")]
    )
    @ApiResponses(
        value = [
            SwaggerApiResponse(
                responseCode = "200",
                description = "Avatar subido exitosamente.",
                content = [Content(schema = Schema(implementation = UploadAvatarResponse::class))]
            ),
            SwaggerApiResponse(
                responseCode = "400",
                description = "Archivo inválido o formato no soportado.",
                content = [Content(schema = Schema(implementation = ErrorResponse::class))]
            ),
            SwaggerApiResponse(
                responseCode = "401",
                description = "No autorizado.",
                content = [Content(schema = Schema(implementation = ErrorResponse::class))]
            ),
            SwaggerApiResponse(
                responseCode = "500",
                description = "Error interno del servidor",
                content = [Content(schema = Schema(implementation = ErrorResponse::class))]
            )
        ]
    )
    @PostMapping("/me/avatar", consumes = [MediaType.MULTIPART_FORM_DATA_VALUE])
    fun uploadAvatar(
        @Parameter(description = "Archivo de imagen a subir", required = true)
        @RequestParam("file") file: MultipartFile,
        @RequestAttribute("userId") userId: UUID
    ): ResponseEntity<ApiResponse<UploadAvatarResponse>> {
        log.info("POST /api/v1/users/me/avatar")

        val result = uploadAvatarUseCase.uploadAvatar(
            UploadAvatarCommand(
                userId = userId,
                fileName = file.originalFilename ?: "avatar",
                contentType = file.contentType ?: "application/octet-stream",
                fileBytes = file.bytes
            )
        )

        return ResponseEntity.ok(
            ApiResponse.success(
                UploadAvatarResponse(avatarUrl = result.avatarUrl, mensaje = result.mensaje),
                metaFactory.build()
            )
        )
    }

    @Operation(
        summary = "Obtener mis estadísticas",
        description = "Devuelve las estadísticas de juego del usuario autenticado (partidas, victorias, ELO, etc.).",
        security = [SecurityRequirement(name = "bearerAuth")]
    )
    @ApiResponses(
        value = [
            SwaggerApiResponse(
                responseCode = "200",
                description = "Estadísticas obtenidas exitosamente.",
                content = [Content(schema = Schema(implementation = UserStatsResponse::class))] // <-- Cambiado
            ),
            SwaggerApiResponse(
                responseCode = "401",
                description = "No autorizado.",
                content = [Content(schema = Schema(implementation = ErrorResponse::class))]
            ),
            SwaggerApiResponse(
                responseCode = "500",
                description = "Error interno del servidor",
                content = [Content(schema = Schema(implementation = ErrorResponse::class))]
            )
        ]
    )
    @GetMapping("/me/stats")
    fun getMyStats(
        @RequestAttribute("userId") userId: UUID
    ): ResponseEntity<ApiResponse<UserStatsResponse>> { // <-- Cambiado
        log.info("GET /api/v1/users/me/stats")

        val stats = getStatsUseCase.execute(userId)

        // Mapeo manual al DTO de infraestructura
        val response = UserStatsResponse(
            userId = stats.userId.toString(),
            partidasTotales = stats.partidasTotales,
            victoriasDefensor = stats.victoriasDefensor,
            victoriasAtacante = stats.victoriasAtacante,
            derrotasDefensor = stats.derrotasDefensor,
            derrotasAtacante = stats.derrotasAtacante,
            movimientosTotales = stats.movimientosTotales,
            capturasTotales = stats.capturasTotales,
            tiempoJugadoSeg = stats.tiempoJugadoSeg
        )

        return ResponseEntity.ok(
            ApiResponse.success(response, metaFactory.build())
        )
    }

    @Operation(
        summary = "Eliminar cuenta permanentemente",
        description = "Requiere validar un OTP y enviar el token de confirmación en el header X-Confirmation-Token.",
        security = [SecurityRequirement(name = "bearerAuth")]
    )
    @ApiResponses(
        value = [
            SwaggerApiResponse(
                responseCode = "204",
                description = "Cuenta eliminada exitosamente (sin contenido en la respuesta)."
            ),
            SwaggerApiResponse(
                responseCode = "400",
                description = "Token de confirmación inválido o expirado.",
                content = [Content(schema = Schema(implementation = ErrorResponse::class))]
            ),
            SwaggerApiResponse(
                responseCode = "401",
                description = "No autorizado.",
                content = [Content(schema = Schema(implementation = ErrorResponse::class))]
            ),
            SwaggerApiResponse(
                responseCode = "500",
                description = "Error interno del servidor",
                content = [Content(schema = Schema(implementation = ErrorResponse::class))]
            )
        ]
    )
    @DeleteMapping("/me")
    fun deleteAccount(
        @Parameter(
            description = "Token JWT de confirmación obtenido tras verificar el OTP",
            required = true,
            `in` = ParameterIn.HEADER // <-- ESTO HACE QUE SWAGGER MUESTRE EL HEADER
        )
        @RequestHeader("X-Confirmation-Token") confirmationToken: String,
        @RequestAttribute("userId") userId: UUID
    ): ResponseEntity<Void> {
        log.info("DELETE /api/v1/users/me")

        deleteAccountUseCase.deleteAccount(userId, confirmationToken)

        return ResponseEntity.noContent().build()
    }

    @Operation(
        summary = "Actualizar mi perfil",
        description = "Permite actualizar el nombre del usuario autenticado.",
        security = [SecurityRequirement(name = "bearerAuth")]
    )
    @ApiResponses(
        value = [
            SwaggerApiResponse(
                responseCode = "200",
                description = "Perfil actualizado exitosamente.",
                content = [Content(schema = Schema(implementation = UserResponse::class))]
            ),
            SwaggerApiResponse(
                responseCode = "400",
                description = "Datos de entrada inválidos.",
                content = [Content(schema = Schema(implementation = ErrorResponse::class))]
            ),
            SwaggerApiResponse(
                responseCode = "401",
                description = "No autorizado.",
                content = [Content(schema = Schema(implementation = ErrorResponse::class))]
            ),
            SwaggerApiResponse(
                responseCode = "500",
                description = "Error interno del servidor",
                content = [Content(schema = Schema(implementation = ErrorResponse::class))]
            )
        ]
    )
    @PutMapping("/me")
    fun updateProfile(
        @RequestAttribute("userId") userId: UUID,
        @Valid @RequestBody request: UpdateProfileRequest
    ): ResponseEntity<ApiResponse<UserResponse>> {
        log.info("PUT /api/v1/users/me")

        val updatedUser = updateProfileUseCase.execute(
            UpdateProfileCommand(userId = userId, nuevoNombre = request.nombre)
        )

        return ResponseEntity.ok(
            ApiResponse.success(
                UserResponse(
                    id = updatedUser.id.toString(),
                    nombre = updatedUser.nombre,
                    correo = updatedUser.correo.value,
                    rol = updatedUser.rol.name.lowercase(),
                    estado = updatedUser.estado.name.lowercase(),
                    emailVerificado = updatedUser.emailVerificado,
                    avatarUrl = updatedUser.avatarUrl,
                    ultimoAcceso = updatedUser.ultimoAcceso,
                    creadoEn = updatedUser.createdAt
                ),
                metaFactory.build()
            )
        )
    }
}