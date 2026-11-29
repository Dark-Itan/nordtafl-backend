package com.nordtafl.shared.exception

class RateLimitExceededException(
    message: String = "Has excedido el límite de peticiones. Intenta de nuevo más tarde.",
    val retryAfterSeconds: Long = 60
) : DomainException(
    code = "RATE_LIMIT_EXCEEDED",
    message = message
)