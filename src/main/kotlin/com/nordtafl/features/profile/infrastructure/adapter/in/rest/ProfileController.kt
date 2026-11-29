package com.nordtafl.features.profile.infrastructure.adapter.`in`.rest

import com.nordtafl.features.profile.domain.port.`in`.GetPreferencesUseCase
import com.nordtafl.features.profile.domain.port.`in`.UpdatePreferencesUseCase
import com.nordtafl.features.profile.infrastructure.adapter.`in`.rest.dto.PreferencesResponse
import com.nordtafl.features.profile.infrastructure.adapter.`in`.rest.dto.UpdatePreferencesRequest
import com.nordtafl.shared.config.MetaFactory
import com.nordtafl.shared.dto.ApiResponse
import com.nordtafl.shared.dto.ErrorResponse
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.media.Content
import io.swagger.v3.oas.annotations.media.Schema
import io.swagger.v3.oas.annotations.responses.ApiResponse as SwaggerApiResponse
import io.swagger.v3.oas.annotations.responses.ApiResponses
import io.swagger.v3.oas.annotations.security.SecurityRequirement
import io.swagger.v3.oas.annotations.tags.Tag
import jakarta.validation.Valid
import org.springframework.http.ResponseEntity
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.web.bind.annotation.*
import java.util.UUID

@RestController
@RequestMapping("/api/v1/users")
@Tag(name = "Perfil de Usuario - Preferencias", description = "Endpoints para gestionar las preferencias del usuario")
class ProfileController(
    private val getPreferencesUseCase: GetPreferencesUseCase,
    private val updatePreferencesUseCase: UpdatePreferencesUseCase,
    private val metaFactory: MetaFactory
) {
    private fun getAuthenticatedUserId(): UUID {
        val authentication = SecurityContextHolder.getContext().authentication
        return UUID.fromString(authentication.name)
    }

    @Operation(
        summary = "Obtener mis preferencias",
        description = "Devuelve las preferencias de configuración del usuario autenticado (tema, idioma, notificaciones, etc.).",
        security = [SecurityRequirement(name = "bearerAuth")]
    )
    @ApiResponses(
        value = [
            SwaggerApiResponse(
                responseCode = "200",
                description = "Preferencias obtenidas exitosamente.",
                content = [Content(schema = Schema(implementation = PreferencesResponse::class))]
            ),
            SwaggerApiResponse(
                responseCode = "401",
                description = "No autorizado (token inválido o expirado).",
                content = [Content(schema = Schema(implementation = ErrorResponse::class))]
            )
        ]
    )
    @GetMapping("/me/preferences")
    fun getPreferences(): ResponseEntity<ApiResponse<PreferencesResponse>> {
        val userId = getAuthenticatedUserId()
        val prefs = getPreferencesUseCase.execute(userId)

        val response = PreferencesResponse(
            tema = prefs.tema,
            idioma = prefs.idioma,
            notificacionesPush = prefs.notificacionesPush,
            notificacionesEmail = prefs.notificacionesEmail,
            mostrarElo = prefs.mostrarElo
        )

        return ResponseEntity.ok(
            ApiResponse.success(response, metaFactory.build())
        )
    }

    @Operation(
        summary = "Actualizar mis preferencias",
        description = "Permite al usuario autenticado cambiar sus preferencias de configuración.",
        security = [SecurityRequirement(name = "bearerAuth")]
    )
    @ApiResponses(
        value = [
            SwaggerApiResponse(
                responseCode = "200",
                description = "Preferencias actualizadas exitosamente.",
                content = [Content(schema = Schema(implementation = PreferencesResponse::class))]
            ),
            SwaggerApiResponse(
                responseCode = "400",
                description = "Datos de entrada inválidos (ej. tema o idioma no permitidos).",
                content = [Content(schema = Schema(implementation = ErrorResponse::class))]
            ),
            SwaggerApiResponse(
                responseCode = "401",
                description = "No autorizado.",
                content = [Content(schema = Schema(implementation = ErrorResponse::class))]
            )
        ]
    )
    @PutMapping("/me/preferences")
    fun updatePreferences(@Valid @RequestBody request: UpdatePreferencesRequest): ResponseEntity<ApiResponse<PreferencesResponse>> {
        val userId = getAuthenticatedUserId()

        val updated = updatePreferencesUseCase.execute(
            userId = userId,
            tema = request.tema,
            idioma = request.idioma,
            notificacionesPush = request.notificacionesPush,
            notificacionesEmail = request.notificacionesEmail,
            mostrarElo = request.mostrarElo
        )

        val response = PreferencesResponse(
            tema = updated.tema,
            idioma = updated.idioma,
            notificacionesPush = updated.notificacionesPush,
            notificacionesEmail = updated.notificacionesEmail,
            mostrarElo = updated.mostrarElo
        )

        return ResponseEntity.ok(
            ApiResponse.success(response, metaFactory.build())
        )
    }
}