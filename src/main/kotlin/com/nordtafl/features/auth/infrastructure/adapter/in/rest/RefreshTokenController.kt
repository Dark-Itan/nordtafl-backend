package com.nordtafl.features.auth.infrastructure.adapter.`in`.rest

import com.nordtafl.features.auth.domain.port.`in`.RefreshTokenCommand
import com.nordtafl.features.auth.domain.port.`in`.RefreshTokenUseCase
import com.nordtafl.features.auth.infrastructure.adapter.`in`.rest.dto.RefreshTokenRequest
import com.nordtafl.features.auth.infrastructure.adapter.`in`.rest.dto.RefreshTokenResponse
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
@RequestMapping("/api/v1/auth")
@Tag(name = "Autenticación", description = "Endpoints para inicio de sesión, registro y gestión de tokens")
class RefreshTokenController(
    private val refreshTokenUseCase: RefreshTokenUseCase,
    private val metaFactory: MetaFactory
) {
    private val log = LoggerFactory.getLogger(RefreshTokenController::class.java)

    @Operation(
        summary = "Renovar token de acceso",
        description = "Usa un refresh token válido para obtener un nuevo par de tokens (access y refresh)."
    )
    @ApiResponses(
        value = [
            SwaggerApiResponse(
                responseCode = "200",
                description = "Tokens renovados exitosamente.",
                content = [Content(schema = Schema(implementation = RefreshTokenResponse::class))]
            ),
            SwaggerApiResponse(
                responseCode = "400",
                description = "Refresh token inválido o expirado.",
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
    @PostMapping("/token/refresh")
    fun refreshToken(@Valid @RequestBody request: RefreshTokenRequest): ResponseEntity<ApiResponse<RefreshTokenResponse>> {
        log.info("POST /api/v1/auth/token/refresh")
        val result = refreshTokenUseCase.refresh(RefreshTokenCommand(refreshToken = request.refreshToken))
        return ResponseEntity.ok(
            ApiResponse.success(
                RefreshTokenResponse(
                    accessToken = result.accessToken,
                    refreshToken = result.refreshToken,
                    expiresIn = result.accessTokenExpiresIn,
                    tokenType = "Bearer"
                ),
                metaFactory.build()
            )
        )
    }
}