package com.nordtafl.features.ranking.infrastructure.adapter.`in`.rest.dto

import io.swagger.v3.oas.annotations.media.Schema

@Schema(description = "Entrada del ranking global de jugadores")
data class RankingEntryResponse(
    @field:Schema(description = "Posición en el ranking", example = "1")
    val rank: Int,

    @field:Schema(description = "ID del jugador", example = "0192f8a3-7b1c-7c9a-8b2e-4f5d6e7a8b9c")
    val userId: String,

    @field:Schema(description = "Nombre del jugador", example = "Mariana López")
    val nombre: String,

    @field:Schema(description = "Puntuación ELO", example = "2150")
    val elo: Int,

    @field:Schema(description = "URL del avatar del jugador", example = "https://res.cloudinary.com/...")
    val avatarUrl: String? = null
)