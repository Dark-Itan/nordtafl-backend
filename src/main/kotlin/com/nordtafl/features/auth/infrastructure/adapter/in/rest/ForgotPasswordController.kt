package com.nordtafl.features.auth.infrastructure.adapter.`in`.rest

import com.nordtafl.features.auth.domain.port.`in`.ForgotPasswordCommand
import com.nordtafl.features.auth.domain.port.`in`.ForgotPasswordUseCase
import com.nordtafl.features.auth.infrastructure.adapter.`in`.rest.dto.ForgotPasswordRequest
import com.nordtafl.features.auth.infrastructure.adapter.`in`.rest.dto.ForgotPasswordResponse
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
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/v1/auth/password")
@Tag(name = "Autenticación - Contraseña", description = "Endpoints para cambio y recuperación de contraseña")
class ForgotPasswordController(
    private val forgotPasswordUseCase: ForgotPasswordUseCase,
    private val metaFactory: MetaFactory
) {
    private val log = LoggerFactory.getLogger(ForgotPasswordController::class.java)

    @Operation(
        summary = "Solicitar recuperación de contraseña",
        description = "Envía un correo con instrucciones para restablecer la contraseña (si el correo existe)."
    )
    @ApiResponses(
        value = [
            SwaggerApiResponse(
                responseCode = "202",
                description = "Solicitud aceptada. Se enviará un correo si el usuario existe.",
                content = [Content(schema = Schema(implementation = ForgotPasswordResponse::class))]
            ),
            SwaggerApiResponse(
                responseCode = "400",
                description = "Correo electrónico con formato inválido.",
                content = [Content(schema = Schema(implementation = ErrorResponse::class))]
            ),
            SwaggerApiResponse(
                responseCode = "429",
                description = "Demasiadas solicitudes (Rate Limit).",
                content = [Content(schema = Schema(implementation = ErrorResponse::class))]
            ),
            SwaggerApiResponse(
                responseCode = "500",
                description = "Error interno del servidor",
                content = [Content(schema = Schema(implementation = ErrorResponse::class))]
            )
        ]
    )
    @PostMapping("/forgot")
    fun forgotPassword(@Valid @RequestBody request: ForgotPasswordRequest): ResponseEntity<ApiResponse<ForgotPasswordResponse>> {
        log.info("POST /api/v1/auth/password/forgot")
        val result = forgotPasswordUseCase.forgotPassword(ForgotPasswordCommand(correo = request.correo))
        return ResponseEntity.status(HttpStatus.ACCEPTED).body(
            ApiResponse.success(ForgotPasswordResponse(mensaje = result.mensaje, expiraEn = result.expiraEn), metaFactory.build())
        )
    }
}