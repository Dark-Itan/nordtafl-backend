package com.nordtafl.features.auth.infrastructure.adapter.`in`.rest

import com.nordtafl.features.auth.domain.port.`in`.RegisterUserCommand
import com.nordtafl.features.auth.domain.port.`in`.RegisterUserUseCase
import com.nordtafl.features.auth.infrastructure.adapter.`in`.rest.dto.RegisterRequest
import com.nordtafl.shared.dto.UserResponse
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
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/v1/auth")
@Tag(name = "Autenticación", description = "Endpoints para inicio de sesión, registro y gestión de tokens")
class RegisterController(
    private val registerUserUseCase: RegisterUserUseCase,
    private val metaFactory: MetaFactory
) {
    private val log = LoggerFactory.getLogger(RegisterController::class.java)

    @Operation(
        summary = "Registrar un nuevo usuario",
        description = "Crea una cuenta de jugador. El usuario debe aceptar los términos y condiciones."
    )
    @ApiResponses(
        value = [
            SwaggerApiResponse(
                responseCode = "201",
                description = "Usuario registrado exitosamente.",
                content = [Content(schema = Schema(implementation = UserResponse::class))]
            ),
            SwaggerApiResponse(
                responseCode = "400",
                description = "Datos de entrada inválidos (nombre, correo o contraseña incorrectos).",
                content = [Content(schema = Schema(implementation = ErrorResponse::class))]
            ),
            SwaggerApiResponse(
                responseCode = "409",
                description = "El correo ya está registrado.",
                content = [Content(schema = Schema(implementation = ErrorResponse::class))]
            ),
            SwaggerApiResponse(
                responseCode = "429",
                description = "Demasiados intentos de registro (Rate Limit).",
                content = [Content(schema = Schema(implementation = ErrorResponse::class))]
            ),
            SwaggerApiResponse(
                responseCode = "500",
                description = "Error interno del servidor",
                content = [Content(schema = Schema(implementation = ErrorResponse::class))]
            )
        ]
    )
    @PostMapping("/register")
    fun register(@Valid @RequestBody request: RegisterRequest): ResponseEntity<ApiResponse<UserResponse>> {
        log.info("POST /api/v1/auth/register")
        val user = registerUserUseCase.register(
            RegisterUserCommand(
                nombre = request.nombre,
                correo = request.correo,
                password = request.password,
                aceptoTerminos = request.aceptoTerminos
            )
        )
        return ResponseEntity.status(HttpStatus.CREATED).body(
            ApiResponse.success(user.toResponse(), metaFactory.build())
        )
    }
}