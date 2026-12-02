package com.nordtafl.features.auth.infrastructure.adapter.`in`.rest

import com.nordtafl.features.auth.domain.port.`in`.LogoutCommand
import com.nordtafl.features.auth.domain.port.`in`.LogoutUseCase
import com.nordtafl.features.auth.infrastructure.adapter.`in`.rest.dto.LogoutRequest
import com.nordtafl.shared.dto.ErrorResponse
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.media.Content
import io.swagger.v3.oas.annotations.media.Schema
import io.swagger.v3.oas.annotations.responses.ApiResponse as SwaggerApiResponse
import io.swagger.v3.oas.annotations.responses.ApiResponses
import io.swagger.v3.oas.annotations.security.SecurityRequirement
import io.swagger.v3.oas.annotations.tags.Tag
import jakarta.servlet.http.HttpServletRequest
import jakarta.validation.Valid
import org.slf4j.LoggerFactory
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/v1/auth")
@Tag(name = "Autenticación", description = "Endpoints para inicio de sesión, registro y gestión de tokens")
class LogoutController(
    private val logoutUseCase: LogoutUseCase
) {
    private val log = LoggerFactory.getLogger(LogoutController::class.java)

    @Operation(
        summary = "Cerrar sesión",
        description = "Invalida el token de acceso actual y revoca el refresh token.",
        security = [SecurityRequirement(name = "bearerAuth")]
    )
    @ApiResponses(
        value = [
            SwaggerApiResponse(
                responseCode = "204",
                description = "Sesión cerrada exitosamente (sin contenido en la respuesta)."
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
    @PostMapping("/logout")
    fun logout(
        @Valid @RequestBody request: LogoutRequest,
        httpRequest: HttpServletRequest
    ): ResponseEntity<Void> {
        log.info("POST /api/v1/auth/logout")
        val authHeader = httpRequest.getHeader("Authorization")
        val accessToken = if (authHeader != null && authHeader.startsWith("Bearer ")) authHeader.substring(7) else ""
        logoutUseCase.logout(LogoutCommand(accessToken = accessToken, refreshToken = request.refreshToken))
        return ResponseEntity.noContent().build()
    }
}