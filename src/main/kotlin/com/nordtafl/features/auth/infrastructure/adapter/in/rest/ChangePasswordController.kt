package com.nordtafl.features.auth.infrastructure.adapter.`in`.rest

import com.nordtafl.features.auth.domain.port.`in`.ChangePasswordCommand
import com.nordtafl.features.auth.domain.port.`in`.ChangePasswordUseCase
import com.nordtafl.features.auth.infrastructure.adapter.`in`.rest.dto.ChangePasswordRequest
import com.nordtafl.shared.dto.ErrorResponse
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.media.Content
import io.swagger.v3.oas.annotations.media.Schema
import io.swagger.v3.oas.annotations.responses.ApiResponse as SwaggerApiResponse
import io.swagger.v3.oas.annotations.responses.ApiResponses
import io.swagger.v3.oas.annotations.security.SecurityRequirement
import io.swagger.v3.oas.annotations.tags.Tag
import jakarta.validation.Valid
import org.slf4j.LoggerFactory
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestAttribute
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import java.util.UUID

@RestController
@RequestMapping("/api/v1/auth/password")
@Tag(name = "Autenticación - Contraseña", description = "Endpoints para cambio y recuperación de contraseña")
class ChangePasswordController(
    private val changePasswordUseCase: ChangePasswordUseCase
) {
    private val log = LoggerFactory.getLogger(ChangePasswordController::class.java)

    @Operation(
        summary = "Cambiar contraseña",
        description = "Permite al usuario autenticado cambiar su contraseña actual por una nueva.",
        security = [SecurityRequirement(name = "bearerAuth")]
    )
    @ApiResponses(
        value = [
            SwaggerApiResponse(
                responseCode = "204",
                description = "Contraseña cambiada exitosamente (sin contenido en la respuesta)."
            ),
            SwaggerApiResponse(
                responseCode = "400",
                description = "Datos de entrada inválidos o la contraseña actual no coincide.",
                content = [Content(schema = Schema(implementation = ErrorResponse::class))]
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
    @PutMapping("/change")
    fun changePassword(
        @RequestAttribute("userId") userId: UUID,
        @Valid @RequestBody request: ChangePasswordRequest
    ): ResponseEntity<Void> {
        log.info("PUT /api/v1/auth/password/change")
        changePasswordUseCase.execute(ChangePasswordCommand(userId, request.currentPassword, request.newPassword))
        return ResponseEntity.noContent().build()
    }
}