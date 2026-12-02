package com.nordtafl.features.auth.infrastructure.adapter.`in`.rest

import com.nordtafl.features.auth.domain.port.`in`.LoginCommand
import com.nordtafl.features.auth.domain.port.`in`.LoginUseCase
import com.nordtafl.features.auth.infrastructure.adapter.`in`.rest.dto.LoginRequest
import com.nordtafl.features.auth.infrastructure.adapter.`in`.rest.dto.LoginResponse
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
@RequestMapping("/api/v1/auth")
@Tag(name = "Autenticación", description = "Endpoints para inicio de sesión, registro y gestión de tokens")
class LoginController(
    private val loginUseCase: LoginUseCase,
    private val metaFactory: MetaFactory
) {
    private val log = LoggerFactory.getLogger(LoginController::class.java)

    @Operation(
        summary = "Iniciar sesión",
        description = "Autentica al usuario con correo y contraseña. Devuelve tokens JWT (access y refresh)."
    )
    @ApiResponses(
        value = [
            SwaggerApiResponse(
                responseCode = "200",
                description = "Login exitoso. Tokens generados.",
                content = [Content(schema = Schema(implementation = LoginResponse::class))]
            ),
            SwaggerApiResponse(
                responseCode = "400",
                description = "Datos de entrada inválidos (correo o contraseña mal formados).",
                content = [Content(schema = Schema(implementation = ErrorResponse::class))]
            ),
            SwaggerApiResponse(
                responseCode = "401",
                description = "Credenciales incorrectas o usuario no verificado.",
                content = [Content(schema = Schema(implementation = ErrorResponse::class))]
            ),
            SwaggerApiResponse(
                responseCode = "429",
                description = "Demasiados intentos de inicio de sesión (Rate Limit).",
                content = [Content(schema = Schema(implementation = ErrorResponse::class))]
            ),
            SwaggerApiResponse(
                responseCode = "500",
                description = "Error interno del servidor",
                content = [Content(schema = Schema(implementation = ErrorResponse::class))]
            )
        ]
    )
    @PostMapping("/login")
    fun login(@Valid @RequestBody request: LoginRequest): ResponseEntity<ApiResponse<LoginResponse>> {
        log.info("POST /api/v1/auth/login")
        val result = loginUseCase.login(LoginCommand(correo = request.correo, password = request.password))
        return ResponseEntity.ok(
            ApiResponse.success(
                LoginResponse(
                    accessToken = result.accessToken,
                    refreshToken = result.refreshToken,
                    expiresIn = result.accessTokenExpiresIn,
                    tokenType = "Bearer",
                    user = result.user.toResponse()
                ),
                metaFactory.build()
            )
        )
    }
}