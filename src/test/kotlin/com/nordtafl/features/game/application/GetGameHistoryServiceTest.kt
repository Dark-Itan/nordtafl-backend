package com.nordtafl.features.game.application

import com.nordtafl.features.game.domain.model.GameHistoryEntry
import com.nordtafl.features.game.domain.port.out.GameHistoryRepositoryPort
import com.nordtafl.features.game.domain.port.out.SystemOpponentPort
import com.nordtafl.features.user.domain.model.User
import com.nordtafl.features.user.domain.model.value.Email
import com.nordtafl.features.user.domain.model.value.UserRole
import com.nordtafl.features.user.domain.model.value.UserStatus
import com.nordtafl.features.user.domain.port.out.UserRepositoryPort
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import java.time.Instant
import java.util.UUID

@DisplayName("GetGameHistoryService")
class GetGameHistoryServiceTest {

    private lateinit var gameHistoryRepository: GameHistoryRepositoryPort
    private lateinit var userRepository: UserRepositoryPort
    private lateinit var systemOpponent: SystemOpponentPort
    private lateinit var service: GetGameHistoryService

    private val userId = UUID.randomUUID()
    private val oponenteId = UUID.randomUUID()
    private val botId = UUID.fromString("00000000-0000-0000-0000-000000000000")
    private val fecha = Instant.parse("2026-11-30T05:23:56Z")

    @BeforeEach
    fun setUp() {
        gameHistoryRepository = mockk()
        userRepository = mockk(relaxed = true)
        systemOpponent = mockk()
        every { systemOpponent.getSystemOpponentId() } returns botId
        service = GetGameHistoryService(gameHistoryRepository, userRepository, systemOpponent)
    }

    @Nested
    @DisplayName("Casos exitosos")
    inner class SuccessCases {

        @Test
        fun `debe mapear el historial con el nombre del oponente`() {
            val entry = GameHistoryEntry(
                id = UUID.randomUUID(),
                oponenteId = oponenteId,
                resultado = "VICTORIA",
                fecha = fecha,
                eloCambio = null
            )
            every { gameHistoryRepository.findHistoryByUserId(userId, 20) } returns listOf(entry)
            every { userRepository.findById(oponenteId) } returns buildUser(oponenteId, "Ragnar")

            val result = service.execute(userId, 20)

            assertThat(result).hasSize(1)
            assertThat(result[0].id).isEqualTo(entry.id)
            assertThat(result[0].oponenteNombre).isEqualTo("Ragnar")
            assertThat(result[0].resultado).isEqualTo("VICTORIA")
            assertThat(result[0].fecha).isEqualTo(fecha)
            assertThat(result[0].eloCambio).isNull()
        }

        @Test
        fun `debe devolver lista vacia cuando no hay partidas`() {
            every { gameHistoryRepository.findHistoryByUserId(userId, 20) } returns emptyList()

            val result = service.execute(userId, 20)

            assertThat(result).isEmpty()
            verify(exactly = 0) { userRepository.findById(any()) }
        }
    }

    private fun buildUser(id: UUID, nombre: String): User = User(
        id = id,
        nombre = nombre,
        correo = Email("oponente@ejemplo.com"),
        passwordHash = "hashed_password",
        rol = UserRole.JUGADOR,
        estado = UserStatus.ACTIVO,
        emailVerificado = true
    )
}
