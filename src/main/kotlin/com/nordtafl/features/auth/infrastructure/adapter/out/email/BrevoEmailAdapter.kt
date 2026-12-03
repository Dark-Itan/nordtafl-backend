package com.nordtafl.features.auth.infrastructure.adapter.out.email

import com.nordtafl.features.user.domain.model.value.Email
import com.nordtafl.features.auth.domain.port.`in`.OtpPurpose
import com.nordtafl.features.auth.domain.port.out.OtpSenderPort
import com.nordtafl.features.auth.domain.port.out.PasswordResetSenderPort
import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Value
import org.springframework.http.HttpEntity
import org.springframework.http.HttpHeaders
import org.springframework.http.MediaType
import org.springframework.stereotype.Component
import org.springframework.web.client.RestTemplate

@Component
class BrevoEmailAdapter(
    @Value("\${BREVO_API_KEY:}")
    private val apiKey: String,
    @Value("\${app.brevo.from-email:noreply@nordtafl.app}")
    private val fromEmail: String
) : OtpSenderPort, PasswordResetSenderPort {

    private val log = LoggerFactory.getLogger(BrevoEmailAdapter::class.java)
    private val restTemplate = RestTemplate()

    override fun sendOtp(email: Email, codigo: String, proposito: OtpPurpose) {
        log.info("Enviando OTP a: ${email.value}, proposito: $proposito")

        val subject = when (proposito) {
            OtpPurpose.VERIFICACION_CUENTA -> "Verifica tu cuenta en NordTafl"
            OtpPurpose.RECUPERACION_PASSWORD -> "Recupera tu contrasena de NordTafl"
            OtpPurpose.ACCION_SENSIBLE -> "Codigo de verificacion NordTafl"
            OtpPurpose.ELIMINAR_CUENTA -> "Confirma la eliminacion de tu cuenta NordTafl"
        }

        val body = buildOtpBody(codigo)

        sendEmail(to = email.value, subject = subject, body = body)
    }

    override fun sendPasswordResetToken(email: Email, token: String) {
        log.info("Enviando token de recuperacion a: ${email.value}")

        val subject = "Recupera tu contrasena de NordTafl"
        val body = buildPasswordResetBody(token)

        sendEmail(to = email.value, subject = subject, body = body)
    }

    private fun sendEmail(to: String, subject: String, body: String) {
        try {
            val headers = HttpHeaders().apply {
                set("api-key", apiKey)
                contentType = MediaType.APPLICATION_JSON
            }
            val payload = mapOf(
                "sender" to mapOf("email" to fromEmail),
                "to" to listOf(mapOf("email" to to)),
                "subject" to subject,
                "htmlContent" to body.toHtmlContent()
            )

            restTemplate.postForEntity(
                BREVO_EMAIL_API_URL,
                HttpEntity(payload, headers),
                String::class.java
            )
            log.debug("Correo enviado exitosamente a: $to")
        } catch (ex: Exception) {
            log.error("Error enviando correo a $to: ${ex.message}", ex)
            throw RuntimeException("Error enviando correo", ex)
        }
    }

    private fun String.toHtmlContent(): String =
        "<html><body><pre>${escapeHtml()}</pre></body></html>"

    private fun String.escapeHtml(): String = replace("&", "&amp;")
        .replace("<", "&lt;")
        .replace(">", "&gt;")
        .replace("\"", "&quot;")
        .replace("'", "&#39;")

    private fun buildOtpBody(codigo: String): String {
        return """
            NordTafl

            Tu codigo de verificacion es:

                $codigo

            Este codigo expira en 5 minutos.
            Si no solicitaste esto, ignora este correo.

            --
            NordTafl - Ajedrez Vikingo
        """.trimIndent()
    }

    private fun buildPasswordResetBody(token: String): String {
        return """
            NordTafl

            Recibimos una solicitud para restablecer tu contrasena.

            Usa el siguiente codigo en la app:

                $token

            Este codigo expira en 10 minutos.
            Si no solicitaste esto, ignora este correo.

            --
            NordTafl - Ajedrez Vikingo
        """.trimIndent()
    }

    private companion object {
        const val BREVO_EMAIL_API_URL = "https://api.brevo.com/v3/smtp/email"
    }
}