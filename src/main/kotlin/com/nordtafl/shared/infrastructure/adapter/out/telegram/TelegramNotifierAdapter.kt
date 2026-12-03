package com.nordtafl.shared.infrastructure.adapter.out.telegram

import com.fasterxml.jackson.annotation.JsonProperty
import com.nordtafl.shared.domain.port.out.TelegramNotifierPort
import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Value
import org.springframework.http.HttpEntity
import org.springframework.http.HttpHeaders
import org.springframework.http.MediaType
import org.springframework.http.client.SimpleClientHttpRequestFactory
import org.springframework.stereotype.Component
import org.springframework.web.client.RestTemplate

/**
 * Adaptador de salida que envía notificaciones operativas a un chat de Telegram.
 *
 * Las credenciales se leen de application.properties, que a su vez las mapea
 * desde variables de entorno. Nunca se escriben valores en el código.
 *
 * Cualquier fallo de red o de la API de Telegram se registra en el log y se
 * ignora: una notificación caída no debe afectar el flujo original.
 */
@Component
class TelegramNotifierAdapter(
    @Value("\${app.telegram.enabled:false}") private val enabled: Boolean,
    @Value("\${app.telegram.bot-token:}") private val botToken: String,
    @Value("\${app.telegram.chat-id:}") private val chatId: String
) : TelegramNotifierPort {

    private val log = LoggerFactory.getLogger(TelegramNotifierAdapter::class.java)

    private val restTemplate: RestTemplate = RestTemplate(
        SimpleClientHttpRequestFactory().apply {
            setConnectTimeout(CONNECT_TIMEOUT_MS)
            setReadTimeout(READ_TIMEOUT_MS)
        }
    )

    init {
        log.info(
            "Notificador Telegram inicializado: enabled={}, tokenConfigurado={}, chatConfigurado={}",
            enabled,
            botToken.isNotBlank(),
            chatId.isNotBlank()
        )
    }

    override fun sendError(message: String) {
        if (!enabled || botToken.isBlank() || chatId.isBlank()) {
            log.warn(
                "Notificación a Telegram omitida: enabled={}, tokenConfigurado={}, chatConfigurado={}",
                enabled,
                botToken.isNotBlank(),
                chatId.isNotBlank()
            )
            return
        }

        try {
            val headers = HttpHeaders().apply { contentType = MediaType.APPLICATION_JSON }
            val body = TelegramSendMessageRequest(
                chatId = chatId,
                text = message.take(MAX_TEXT_LENGTH)
            )

            restTemplate.postForEntity(sendMessageUrl(), HttpEntity(body, headers), String::class.java)
            log.info("Notificación enviada a Telegram")
        } catch (ex: Exception) {
            // No se relanza: la notificación es best-effort y no debe romper la respuesta original.
            log.warn("No se pudo enviar la notificación a Telegram: {}", ex.message)
        }
    }

    private fun sendMessageUrl(): String = "https://api.telegram.org/bot$botToken/sendMessage"

    private data class TelegramSendMessageRequest(
        @JsonProperty("chat_id") val chatId: String,
        @JsonProperty("text") val text: String
    )

    private companion object {
        const val CONNECT_TIMEOUT_MS = 2_000
        const val READ_TIMEOUT_MS = 2_000
        const val MAX_TEXT_LENGTH = 4_000
    }
}
