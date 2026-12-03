package com.nordtafl.features.user.domain.port.out

/**
 * Resultado de validar un correo.
 *
 * - [Valid]: pasó sintaxis, registrabilidad, MX y no es desechable.
 * - [Invalid]: el correo no puede recibir mensajes o es de un dominio temporal.
 * - [Unverifiable]: no se pudo comprobar por un fallo externo (DNS/DoH).
 */
sealed interface EmailValidationOutcome {
    data object Valid : EmailValidationOutcome
    data object Invalid : EmailValidationOutcome
    data object Unverifiable : EmailValidationOutcome
}

/**
 * Puerto de salida para validar correos antes de registrar un usuario.
 * Sin dependencias de Spring, HTTP ni Jackson: dominio puro.
 */
interface EmailValidatorPort {
    fun validate(email: String): EmailValidationOutcome
}
