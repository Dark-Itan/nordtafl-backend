package com.nordtafl.features.game.infrastructure.adapter.`in`.rest

import com.nordtafl.features.game.domain.port.`in`.CreateGameUseCase
import com.nordtafl.features.game.domain.port.`in`.GetGameHistoryUseCase
import com.nordtafl.features.game.domain.port.`in`.GetGameUseCase
import com.nordtafl.features.game.domain.port.`in`.JoinGameUseCase
import com.nordtafl.features.game.domain.port.`in`.MakeMoveUseCase
import com.nordtafl.features.game.domain.port.`in`.MatchmakingUseCase
import com.nordtafl.features.game.infrastructure.adapter.`in`.rest.dto.*
import com.nordtafl.shared.config.MetaFactory
import com.nordtafl.shared.dto.ApiResponse
import com.nordtafl.shared.dto.ErrorResponse
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.Parameter
import io.swagger.v3.oas.annotations.enums.ParameterIn
import io.swagger.v3.oas.annotations.media.Content
import io.swagger.v3.oas.annotations.media.Schema
import io.swagger.v3.oas.annotations.responses.ApiResponse as SwaggerApiResponse
import io.swagger.v3.oas.annotations.responses.ApiResponses
import io.swagger.v3.oas.annotations.security.SecurityRequirement
import io.swagger.v3.oas.annotations.tags.Tag
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.web.bind.annotation.*
import java.util.UUID

@RestController
@RequestMapping("/api/v1/games")
@Tag(name = "Juego", description = "Endpoints para crear, unirse y jugar partidas de Hnefatafl")
class GameController(
    private val createGameUseCase: CreateGameUseCase,
    private val joinGameUseCase: JoinGameUseCase,
    private val makeMoveUseCase: MakeMoveUseCase,
    private val matchmakingUseCase: MatchmakingUseCase,
    private val metaFactory: MetaFactory,
    private val getGameUseCase: GetGameUseCase,
    private val getGameHistoryUseCase: GetGameHistoryUseCase
) {
    private fun getAuthenticatedUserId(): UUID {
        return UUID.fromString(SecurityContextHolder.getContext().authentication.name)
    }

    @Operation(
        summary = "Crear nueva partida",
        description = "Crea una nueva partida de Hnefatafl con el tamaño de tablero especificado.",
        security = [SecurityRequirement(name = "bearerAuth")]
    )
    @ApiResponses(
        value = [
            SwaggerApiResponse(
                responseCode = "201",
                description = "Partida creada exitosamente.",
                content = [Content(schema = Schema(implementation = GameResponse::class))]
            ),
            SwaggerApiResponse(
                responseCode = "400",
                description = "Datos de entrada inválidos.",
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
    fun createGame(@Valid @RequestBody request: CreateGameRequest): ResponseEntity<ApiResponse<GameResponse>> {
        val userId = getAuthenticatedUserId()
        val game = createGameUseCase.execute(userId, request.tableroTamano)

        val response = GameResponse(
            id = game.id!!,
            jugadorDefensor = game.jugadorDefensor,
            estado = game.estado.name,
            tableroTamano = game.tableroTamano,
            turnoActual = game.turnoActual
        )

        return ResponseEntity.status(HttpStatus.CREATED).body(
            ApiResponse.success(response, metaFactory.build())
        )
    }

    @Operation(
        summary = "Unirse a una partida",
        description = "Permite a un jugador unirse como atacante a una partida existente.",
        security = [SecurityRequirement(name = "bearerAuth")]
    )
    @ApiResponses(
        value = [
            SwaggerApiResponse(
                responseCode = "200",
                description = "Unido exitosamente.",
                content = [Content(schema = Schema(implementation = GameResponse::class))]
            ),
            SwaggerApiResponse(
                responseCode = "404",
                description = "Partida no encontrada o llena.",
                content = [Content(schema = Schema(implementation = ErrorResponse::class))]
            ),
            SwaggerApiResponse(
                responseCode = "500",
                description = "Error interno del servidor",
                content = [Content(schema = Schema(implementation = ErrorResponse::class))]
            )
        ]
    )
    @PostMapping("/{gameId}/join")
    fun joinGame(@PathVariable gameId: UUID): ResponseEntity<ApiResponse<GameResponse>> {
        val userId = getAuthenticatedUserId()
        val game = joinGameUseCase.execute(gameId, userId)

        val response = GameResponse(
            id = game.id!!,
            jugadorDefensor = game.jugadorDefensor,
            estado = game.estado.name,
            tableroTamano = game.tableroTamano,
            turnoActual = game.turnoActual
        )

        return ResponseEntity.ok(
            ApiResponse.success(response, metaFactory.build())
        )
    }

    @Operation(
        summary = "Realizar un movimiento",
        description = "Mueve una ficha de origen a destino. Si es contra bot, devuelve también el movimiento del bot.",
        security = [SecurityRequirement(name = "bearerAuth")]
    )
    @ApiResponses(
        value = [
            SwaggerApiResponse(
                responseCode = "200",
                description = "Movimiento realizado exitosamente.",
                content = [Content(schema = Schema(implementation = MoveResponse::class))]
            ),
            SwaggerApiResponse(
                responseCode = "400",
                description = "Movimiento inválido.",
                content = [Content(schema = Schema(implementation = ErrorResponse::class))]
            ),
            SwaggerApiResponse(
                responseCode = "500",
                description = "Error interno del servidor",
                content = [Content(schema = Schema(implementation = ErrorResponse::class))]
            )
        ]
    )
    @PostMapping("/{gameId}/move")
    fun makeMove(
        @PathVariable gameId: UUID,
        @Valid @RequestBody request: MoveRequest
    ): ResponseEntity<ApiResponse<MoveResponse>> {
        val userId = getAuthenticatedUserId()

        val result = makeMoveUseCase.execute(gameId, userId, request.origen, request.destino)

        val response = MoveResponse(
            id = result.playerMove.id!!,
            numeroMovimiento = result.playerMove.numeroMovimiento,
            bando = result.playerMove.bando,
            origen = result.playerMove.posicionOrigen,
            destino = result.playerMove.posicionDestino,
            tablero = result.tablero,
            botMove = result.botMove?.let {
                BotMoveResponse(
                    origen = it.posicionOrigen,
                    destino = it.posicionDestino
                )
            },
            estado = result.estado,
            ganador = result.ganador?.toString(),
            turnoActual = result.turnoActual
        )

        return ResponseEntity.ok(
            ApiResponse.success(response, metaFactory.build())
        )
    }

    @Operation(
        summary = "Obtener detalles de una partida",
        description = "Devuelve el estado actual de una partida.",
        security = [SecurityRequirement(name = "bearerAuth")]
    )
    @ApiResponses(
        value = [
            SwaggerApiResponse(
                responseCode = "200",
                description = "Detalles de la partida.",
                content = [Content(schema = Schema(implementation = GameDetailsResponse::class))]
            ),
            SwaggerApiResponse(
                responseCode = "404",
                description = "Partida no encontrada.",
                content = [Content(schema = Schema(implementation = ErrorResponse::class))]
            ),
            SwaggerApiResponse(
                responseCode = "500",
                description = "Error interno del servidor",
                content = [Content(schema = Schema(implementation = ErrorResponse::class))]
            )
        ]
    )
    @GetMapping("/{gameId}")
    fun getGame(@PathVariable gameId: String): ResponseEntity<ApiResponse<GameDetailsResponse>> {
        val userId = getAuthenticatedUserId()
        val result = getGameUseCase.execute(gameId, userId)

        // Mapeo manual al DTO de infraestructura
        val response = GameDetailsResponse(
            id = result.id,
            jugadorDefensor = result.jugadorDefensor,
            jugadorAtacante = result.jugadorAtacante,
            estado = result.estado,
            turnoActual = result.turnoActual,
            tableroTamano = result.tableroTamano,
            tablero = result.tablero
        )

        return ResponseEntity.ok(ApiResponse.success(response, metaFactory.build()))
    }

    @Operation(
        summary = "Buscar partida (Matchmaking)",
        description = "Busca un oponente para jugar. Si no hay partida, devuelve un mensaje de espera.",
        security = [SecurityRequirement(name = "bearerAuth")]
    )
    @ApiResponses(
        value = [
            SwaggerApiResponse(
                responseCode = "200",
                description = "Partida encontrada o en espera.",
                content = [Content(schema = Schema(implementation = MatchmakingResponse::class))]
            ),
            SwaggerApiResponse(
                responseCode = "401",
                description = "No autorizado.",
                content = [Content(schema = Schema(implementation = ErrorResponse::class))]
            ),
            SwaggerApiResponse(
                responseCode = "500",
                description = "Error interno del servidor",
                content = [Content(schema = Schema(implementation = ErrorResponse::class))]
            )
        ]
    )
    @PostMapping("/matchmaking")
    fun findMatch(): ResponseEntity<ApiResponse<MatchmakingResponse>> {
        val userId = getAuthenticatedUserId()
        val game = matchmakingUseCase.findMatch(userId, 1200)

        return if (game != null) {
            val gameResponse = GameResponse(
                id = game.id!!,
                jugadorDefensor = game.jugadorDefensor,
                estado = game.estado.name,
                tableroTamano = game.tableroTamano,
                turnoActual = game.turnoActual
            )
            ResponseEntity.ok(
                ApiResponse.success(MatchmakingResponse(mensaje = null, game = gameResponse), metaFactory.build())
            )
        } else {
            ResponseEntity.ok(
                ApiResponse.success(MatchmakingResponse(mensaje = "En cola de espera...", game = null), metaFactory.build())
            )
        }
    }

    @Operation(
        summary = "Obtener historial de partidas",
        description = "Devuelve las partidas finalizadas del jugador autenticado, de la más reciente a la más antigua.",
        security = [SecurityRequirement(name = "bearerAuth")]
    )
    @ApiResponses(
        value = [
            SwaggerApiResponse(
                responseCode = "200",
                description = "Historial obtenido exitosamente.",
                content = [Content(schema = Schema(implementation = GameHistoryResponse::class))]
            ),
            SwaggerApiResponse(
                responseCode = "401",
                description = "No autorizado.",
                content = [Content(schema = Schema(implementation = ErrorResponse::class))]
            ),
            SwaggerApiResponse(
                responseCode = "500",
                description = "Error interno del servidor",
                content = [Content(schema = Schema(implementation = ErrorResponse::class))]
            )
        ]
    )
    @GetMapping("/history")
    fun getHistory(
        @RequestAttribute("userId") userId: UUID,
        @RequestParam(defaultValue = "20") limit: Int
    ): ResponseEntity<ApiResponse<List<GameHistoryResponse>>> {
        val history = getGameHistoryUseCase.execute(userId, limit).map { item ->
            GameHistoryResponse(
                id = item.id,
                oponenteNombre = item.oponenteNombre,
                resultado = item.resultado,
                fecha = item.fecha,
                eloCambio = item.eloCambio
            )
        }

        return ResponseEntity.ok(ApiResponse.success(history, metaFactory.build()))
    }
}