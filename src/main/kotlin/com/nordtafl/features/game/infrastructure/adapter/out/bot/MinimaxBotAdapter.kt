package com.nordtafl.features.game.infrastructure.adapter.out.bot

import com.nordtafl.features.game.domain.model.BoardEvaluator
import com.nordtafl.features.game.domain.model.MinimaxAlgorithm
import com.nordtafl.features.game.domain.port.out.SystemOpponentPort
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Component
import java.util.UUID

@Component
class MinimaxBotAdapter : SystemOpponentPort {

    private val log = LoggerFactory.getLogger(MinimaxBotAdapter::class.java)
    private val systemOpponentId = UUID.fromString("00000000-0000-0000-0000-000000000000")
    private val minimax = MinimaxAlgorithm(BoardEvaluator, maxDepth = 3)

    override fun generateMove(board: List<String>, bando: String): Pair<String, String>? {
        log.debug("BOT: generando movimiento para bando: {}", bando)
        log.debug("BOT: tablero recibido con {} elementos", board.size)

        val movimiento = minimax.findBestMove(board, bando, size = 11)

        if (movimiento != null) {
            log.debug("BOT: movimiento elegido: {} -> {}", movimiento.first, movimiento.second)
        } else {
            log.warn("BOT: no se encontró movimiento legal para el bando: {}", bando)
        }

        return movimiento
    }

    override fun getSystemOpponentId(): UUID = systemOpponentId
}