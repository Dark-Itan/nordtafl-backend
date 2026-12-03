package com.nordtafl.features.user.infrastructure.adapter.out.email

import com.nordtafl.features.user.domain.port.out.EmailValidationOutcome
import com.nordtafl.features.user.domain.port.out.EmailValidatorPort
import io.github.mbalatsko.emailverifier.EmailValidationResult
import io.github.mbalatsko.emailverifier.EmailVerifier
import io.github.mbalatsko.emailverifier.components.core.CheckResult
import io.github.mbalatsko.emailverifier.emailVerifier
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Component

/**
 * Adaptador de salida que valida correos con emailverifier-kt.
 *
 * El verificador se construye de forma perezosa y en modo offline para las
 * listas (PSL y dominios desechables vienen empaquetadas en la librería).
 * La única comprobación de red es el registro MX vía DNS-over-HTTPS de Google.
 */
@Component
class EmailValidatorAdapter : EmailValidatorPort {

    private val log = LoggerFactory.getLogger(EmailValidatorAdapter::class.java)

    @Volatile
    private var verifier: EmailVerifier? = null

    override fun validate(email: String): EmailValidationOutcome {
        val domain = email.substringAfter('@', missingDelimiterValue = "")

        val activeVerifier = try {
            buildVerifier()
        } catch (ex: Exception) {
            log.warn("No se pudo inicializar el verificador de correo: {}", ex.message)
            return EmailValidationOutcome.Unverifiable
        }

        return try {
            val result = runBlocking {
                withTimeout(TIMEOUT_MS) { activeVerifier.verify(email) }
            }
            classify(result, domain)
        } catch (ex: TimeoutCancellationException) {
            log.warn("La verificación del correo superó {} ms (dominio={})", TIMEOUT_MS, domain)
            EmailValidationOutcome.Unverifiable
        } catch (ex: Exception) {
            log.warn("Error verificando el correo (dominio={}): {}", domain, ex.message)
            EmailValidationOutcome.Unverifiable
        }
    }

    private fun classify(result: EmailValidationResult, domain: String): EmailValidationOutcome {
        val checks: List<CheckResult<*>> =
            listOf(result.syntax, result.registrability, result.disposable, result.mx)

        if (checks.any { it is CheckResult.Errored }) {
            log.warn("Verificación incompleta por error externo (dominio={})", domain)
            return EmailValidationOutcome.Unverifiable
        }
        if (checks.any { it is CheckResult.Failed }) {
            log.info("Correo rechazado por la verificación (dominio={})", domain)
            return EmailValidationOutcome.Invalid
        }
        if (checks.any { it is CheckResult.Skipped }) {
            return EmailValidationOutcome.Unverifiable
        }
        return EmailValidationOutcome.Valid
    }

    private fun buildVerifier(): EmailVerifier =
        verifier ?: synchronized(this) {
            verifier ?: runBlocking {
                emailVerifier {
                    registrability { offline = true }
                    disposability { offline = true }
                    free { enabled = false }
                    roleBasedUsername { enabled = false }
                    gravatar { enabled = false }
                    smtp { enabled = false }
                }
            }.also { verifier = it }
        }

    private companion object {
        const val TIMEOUT_MS = 3_000L
    }
}
