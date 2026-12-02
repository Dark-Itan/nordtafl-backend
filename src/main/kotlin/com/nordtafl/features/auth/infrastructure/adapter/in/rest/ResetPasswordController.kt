package com.nordtafl.features.auth.infrastructure.adapter.`in`.rest

import com.nordtafl.features.auth.domain.port.`in`.ResetPasswordCommand
import com.nordtafl.features.auth.domain.port.`in`.ResetPasswordUseCase
import com.nordtafl.features.auth.infrastructure.adapter.`in`.rest.dto.ResetPasswordRequest
import com.nordtafl.features.auth.infrastructure.adapter.`in`.rest.dto.ResetPasswordResponse
import com.nordtafl.shared.config.MetaFactory
import com.nordtafl.shared.dto.ApiResponse
import com.nordtafl.shared.dto.ErrorResponse
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.media.Content
import io.swagger.v3.oas.annotations.media.Schema
import io.swagger.v3.oas.annotations.responses.ApiResponse as SwaggerApiResponse
import io.swagger.v3.oas.annotations.responses.ApiResponses
import io.swagger.v3.oas.annotations.tags.Tag
import jakarta.validation.Valid
import org.slf4j.LoggerFactory
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/v1/auth/password")
@Tag(name = "Autenticación - Contraseña", description = "Endpoints para cambio y recuperación de contraseña")
class ResetPasswordController(
    private val resetPasswordUseCase: ResetPasswordUseCase,
    private val metaFactory: MetaFactory
) {
    private val log = LoggerFactory.getLogger(ResetPasswordController::class.java)

    @Operation(
        summary = "Restablecer contraseña",
        description = "Permite al usuario establecer una nueva contraseña usando el código OTP de recuperación."
    )
    @ApiResponses(
        value = [
            SwaggerApiResponse(
                responseCode = "200",
                description = "Contraseña restablecida exitosamente.",
                content = [Content(schema = Schema(implementation = ResetPasswordResponse::class))]
            ),
            SwaggerApiResponse(
                responseCode = "400",
                description = "Datos inválidos, código OTP incorrecto o expirado.",
                content = [Content(schema = Schema(implementation = ErrorResponse::class))]
            ),
            SwaggerApiResponse(
                responseCode = "429",
                description = "Demasiados intentos (Rate Limit).",
                content = [Content(schema = Schema(implementation = ErrorResponse::class))]
            ),
            SwaggerApiResponse(
                responseCode = "500",
                description = "Error interno del servidor",
                content = [Content(schema = Schema(implementation = ErrorResponse::class))]
            )
        ]
    )
    @PostMapping("/reset")
    fun resetPassword(@Valid @RequestBody request: ResetPasswordRequest): ResponseEntity<ApiResponse<ResetPasswordResponse>> {
        log.info("POST /api/v1/auth/password/reset")
        val result = resetPasswordUseCase.resetPassword(
            ResetPasswordCommand(correo = request.correo, codigo = request.codigo, nuevaPassword = request.nuevaPassword)
        )
        return ResponseEntity.ok(
            ApiResponse.success(ResetPasswordResponse(mensaje = result.mensaje), metaFactory.build())
        )
    }
}