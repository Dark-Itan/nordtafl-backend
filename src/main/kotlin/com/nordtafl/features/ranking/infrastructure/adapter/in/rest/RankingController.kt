package com.nordtafl.features.ranking.infrastructure.adapter.`in`.rest

import com.nordtafl.features.ranking.domain.port.`in`.GetRankingUseCase
import com.nordtafl.features.ranking.infrastructure.adapter.`in`.rest.dto.RankingEntryResponse
import com.nordtafl.shared.config.MetaFactory
import com.nordtafl.shared.dto.ApiResponse
import com.nordtafl.shared.dto.ErrorResponse
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.Parameter
import io.swagger.v3.oas.annotations.media.Content
import io.swagger.v3.oas.annotations.media.Schema
import io.swagger.v3.oas.annotations.responses.ApiResponse as SwaggerApiResponse
import io.swagger.v3.oas.annotations.responses.ApiResponses
import io.swagger.v3.oas.annotations.tags.Tag
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/v1/ranking")
@Tag(name = "Ranking", description = "Endpoints para consultar la tabla de clasificación global")
class RankingController(
    private val getRankingUseCase: GetRankingUseCase,
    private val metaFactory: MetaFactory
) {

    @Operation(
        summary = "Obtener ranking global",
        description = "Devuelve los mejores jugadores ordenados por ELO. Por defecto, el Top 10."
    )
    @ApiResponses(
        value = [
            SwaggerApiResponse(
                responseCode = "200",
                description = "Ranking obtenido exitosamente.",
                content = [Content(schema = Schema(implementation = RankingEntryResponse::class))]
            ),
            SwaggerApiResponse(
                responseCode = "400",
                description = "Parámetros de consulta inválidos.",
                content = [Content(schema = Schema(implementation = ErrorResponse::class))]
            )
        ]
    )

    @GetMapping
    fun getRanking(
        @Parameter(description = "Número de jugadores a devolver", example = "10")
        @RequestParam(defaultValue = "10") limit: Int
    ): ResponseEntity<ApiResponse<List<RankingEntryResponse>>> {
        val entries = getRankingUseCase.execute(limit)
            .map { entry ->
                RankingEntryResponse(
                    rank = entry.rank,
                    userId = entry.userId.toString(),
                    nombre = entry.nombre,
                    elo = entry.elo,
                    avatarUrl = entry.avatarUrl
                )
            }
        return ResponseEntity.ok(ApiResponse.success(entries, metaFactory.build()))
    }
}