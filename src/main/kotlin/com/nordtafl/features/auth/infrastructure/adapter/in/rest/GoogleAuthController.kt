package com.nordtafl.features.auth.infrastructure.adapter.`in`.rest

import com.nordtafl.features.auth.domain.port.`in`.GoogleLoginCommand
import com.nordtafl.features.auth.domain.port.`in`.GoogleLoginUseCase
import com.nordtafl.features.auth.infrastructure.adapter.`in`.rest.dto.GoogleLoginRequest
import com.nordtafl.features.auth.infrastructure.adapter.`in`.rest.dto.GoogleLoginResponse
import com.nordtafl.features.auth.infrastructure.adapter.`in`.rest.dto.GoogleLoginVerificationResponse // NUEVO
import com.nordtafl.shared.dto.toResponse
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
@RequestMapping("/api/v1/auth/google")
@Tag(name = "Autenticación", description = "Endpoints para inicio de sesión, registro y gestión de tokens")
class GoogleAuthController(
    private val googleLoginUseCase: GoogleLoginUseCase,
    private val metaFactory: MetaFactory
) {
    private val log = LoggerFactory.getLogger(GoogleAuthController::class.java)

    @Operation(
        summary = "Iniciar sesión con Google",
        description = "Autentica al usuario usando un ID Token de Google. Puede devolver tokens JWT o requerir verificación de correo."
    )
    @ApiResponses(
        value = [
            SwaggerApiResponse(
                responseCode = "200",
                description = "Autenticación exitosa o verificación requerida.",
                // Usamos GoogleLoginResponse para el caso de éxito y GoogleLoginVerificationResponse para el caso de verificación.
                content = [Content(schema = Schema(implementation = GoogleLoginResponse::class))]
            ),
            SwaggerApiResponse(
                responseCode = "400",
                description = "Token de Google inválido o mal formado.",
                content = [Content(schema = Schema(implementation = ErrorResponse::class))]
            ),
            SwaggerApiResponse(
                responseCode = "401",
                description = "Token de Google expirado o no válido.",
                content = [Content(schema = Schema(implementation = ErrorResponse::class))]
            ),
            SwaggerApiResponse(
                responseCode = "500",
                description = "Error interno del servidor",
                content = [Content(schema = Schema(implementation = ErrorResponse::class))]
            )
        ]
    )
    @PostMapping
    fun googleLogin(@Valid @RequestBody request: GoogleLoginRequest): ResponseEntity<ApiResponse<Any>> {
        log.info("POST /api/v1/auth/google")
        val result = googleLoginUseCase.loginWithGoogle(GoogleLoginCommand(idToken = request.idToken))

        if (result.requiereVerificacion) {
            // Usamos el DTO específico en lugar del Map genérico
            val verificationResponse = GoogleLoginVerificationResponse(
                requiereVerificacion = true,
                correo = result.correoParaOtp ?: "",
                mensaje = "Revisa tu correo para verificar tu cuenta."
            )
            return ResponseEntity.ok(
                ApiResponse.success(verificationResponse, metaFactory.build())
            )
        }

        return ResponseEntity.ok(
            ApiResponse.success(
                GoogleLoginResponse(
                    accessToken = result.accessToken!!,
                    refreshToken = result.refreshToken!!,
                    expiresIn = result.accessTokenExpiresIn,
                    tokenType = "Bearer",
                    user = result.user!!.toResponse(),
                    isNewUser = result.isNewUser
                ),
                metaFactory.build()
            )
        )
    }
}