package com.nordtafl.shared.domain.port.out

/**
 * Puerto de salida para enviar notificaciones operativas a Telegram.
 *
 * Pertenece al dominio compartido: no debe importar nada de Spring, JPA,
 * Jackson ni clases HTTP. La implementación concreta vive en
 * infrastructure/adapter/out/telegram.
 */
interface TelegramNotifierPort {

    fun sendError(message: String)
}
