package com.nordtafl.features.auth.infrastructure.adapter.`in`.rest

import com.nordtafl.features.auth.domain.port.`in`.OtpPurpose
import com.nordtafl.features.auth.domain.port.`in`.RequestOtpCommand
import com.nordtafl.features.auth.domain.port.`in`.RequestOtpUseCase
import com.nordtafl.features.auth.domain.port.`in`.VerifyOtpCommand
import com.nordtafl.features.auth.domain.port.`in`.VerifyOtpUseCase
import com.nordtafl.features.auth.infrastructure.adapter.`in`.rest.dto.RequestOtpRequest
import com.nordtafl.features.auth.infrastructure.adapter.`in`.rest.dto.RequestOtpResponse
import com.nordtafl.features.auth.infrastructure.adapter.`in`.rest.dto.VerifyOtpRequest
import com.nordtafl.features.auth.infrastructure.adapter.`in`.rest.dto.VerifyOtpResponse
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
@RequestMapping("/api/v1/auth/otp")
@Tag(name = "Autenticación - OTP", description = "Endpoints para solicitar y verificar códigos de un solo uso")
class OtpController(
    private val requestOtpUseCase: RequestOtpUseCase,
    private val verifyOtpUseCase: VerifyOtpUseCase,
    private val metaFactory: MetaFactory
) {
    private val log = LoggerFactory.getLogger(OtpController::class.java)

    @Operation(
        summary = "Solicitar código OTP",
        description = "Envía un código OTP de 6 dígitos al correo especificado para el propósito indicado."
    )
    @ApiResponses(
        value = [
            SwaggerApiResponse(
                responseCode = "202",
                description = "OTP enviado exitosamente (si el correo existe).",
                content = [Content(schema = Schema(implementation = RequestOtpResponse::class))]
            ),
            SwaggerApiResponse(
                responseCode = "400",
                description = "Datos de entrada inválidos (correo o propósito incorrectos).",
                content = [Content(schema = Schema(implementation = ErrorResponse::class))]
            ),
            SwaggerApiResponse(
                responseCode = "429",
                description = "Demasiadas solicitudes de OTP (Rate Limit).",
                content = [Content(schema = Schema(implementation = ErrorResponse::class))]
            ),
            SwaggerApiResponse(
                responseCode = "500",
                description = "Error interno del servidor",
                content = [Content(schema = Schema(implementation = ErrorResponse::class))]
            )
        ]
    )
    @PostMapping("/request")
    fun requestOtp(@Valid @RequestBody request: RequestOtpRequest): ResponseEntity<ApiResponse<RequestOtpResponse>> {
        log.info("POST /api/v1/auth/otp/request")
        val result = requestOtpUseCase.request(
            RequestOtpCommand(correo = request.correo, proposito = parseOtpPurpose(request.proposito))
        )
        return ResponseEntity.status(HttpStatus.ACCEPTED).body(
            ApiResponse.success(RequestOtpResponse(mensaje = result.mensaje, expiraEn = result.expiraEn), metaFactory.build())
        )
    }

    @Operation(
        summary = "Verificar código OTP",
        description = "Verifica el código OTP enviado. Si es correcto, devuelve los tokens JWT (o el token de confirmación para acciones sensibles)."
    )
    @ApiResponses(
        value = [
            SwaggerApiResponse(
                responseCode = "200",
                description = "OTP verificado exitosamente. Tokens generados.",
                content = [Content(schema = Schema(implementation = VerifyOtpResponse::class))]
            ),
            SwaggerApiResponse(
                responseCode = "400",
                description = "Datos inválidos o código incorrecto/expirado.",
                content = [Content(schema = Schema(implementation = ErrorResponse::class))]
            ),
            SwaggerApiResponse(
                responseCode = "429",
                description = "Demasiados intentos de verificación (Rate Limit).",
                content = [Content(schema = Schema(implementation = ErrorResponse::class))]
            ),
            SwaggerApiResponse(
                responseCode = "500",
                description = "Error interno del servidor",
                content = [Content(schema = Schema(implementation = ErrorResponse::class))]
            )
        ]
    )
    @PostMapping("/verify")
    fun verifyOtp(@Valid @RequestBody request: VerifyOtpRequest): ResponseEntity<ApiResponse<VerifyOtpResponse>> {
        log.info("POST /api/v1/auth/otp/verify")
        val result = verifyOtpUseCase.verify(
            VerifyOtpCommand(correo = request.correo, codigo = request.codigo, proposito = parseOtpPurpose(request.proposito))
        )
        return ResponseEntity.ok(
            ApiResponse.success(
                VerifyOtpResponse(
                    verificado = result.verificado,
                    proposito = result.proposito.name,
                    mensaje = result.mensaje,
                    accessToken = result.accessToken,
                    refreshToken = result.refreshToken,
                    user = result.user?.toResponse()
                ),
                metaFactory.build()
            )
        )
    }

    private fun parseOtpPurpose(purpose: String): OtpPurpose {
        return when (purpose.uppercase()) {
            "VERIFICACION_CUENTA" -> OtpPurpose.VERIFICACION_CUENTA
            "RECUPERACION_PASSWORD" -> OtpPurpose.RECUPERACION_PASSWORD
            "ACCION_SENSIBLE" -> OtpPurpose.ACCION_SENSIBLE
            "ELIMINAR_CUENTA" -> OtpPurpose.ELIMINAR_CUENTA
            else -> throw IllegalArgumentException("Proposito invalido: $purpose")
        }
    }
}