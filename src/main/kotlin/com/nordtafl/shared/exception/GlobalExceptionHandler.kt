package com.nordtafl.shared.exception

import com.nordtafl.shared.config.AppProperties
import com.nordtafl.shared.domain.port.out.TelegramNotifierPort
import com.nordtafl.shared.dto.ErrorResponse
import jakarta.servlet.http.HttpServletRequest
import org.slf4j.LoggerFactory
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.http.converter.HttpMessageNotReadableException
import org.springframework.web.HttpMediaTypeNotSupportedException
import org.springframework.web.HttpRequestMethodNotSupportedException
import org.springframework.web.bind.MethodArgumentNotValidException
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException
import org.springframework.web.servlet.resource.NoResourceFoundException
import java.time.Duration
import java.time.Instant
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

@RestControllerAdvice
class GlobalExceptionHandler(
    private val appProperties: AppProperties,
    private val telegramNotifier: TelegramNotifierPort
) {

    private val log = LoggerFactory.getLogger(GlobalExceptionHandler::class.java)

    private val alertWindows = ConcurrentHashMap<String, AlertWindow>()

    @ExceptionHandler(ResourceNotFoundException::class)
    fun handleNotFound(
        ex: ResourceNotFoundException,
        request: HttpServletRequest
    ): ResponseEntity<ErrorResponse> {
        log.warn("Recurso no encontrado: ${ex.message}")
        return buildResponse(
            status = HttpStatus.NOT_FOUND,
            code = ex.code,
            title = "Recurso no encontrado",
            detail = ex.message,
            request = request
        )
    }

    @ExceptionHandler(ConflictException::class)
    fun handleConflict(
        ex: ConflictException,
        request: HttpServletRequest
    ): ResponseEntity<ErrorResponse> {
        log.warn("Conflicto: ${ex.message}")
        return buildResponse(
            status = HttpStatus.CONFLICT,
            code = ex.code,
            title = "Conflicto",
            detail = ex.message,
            request = request
        )
    }

    @ExceptionHandler(ValidationException::class)
    fun handleValidation(
        ex: ValidationException,
        request: HttpServletRequest
    ): ResponseEntity<ErrorResponse> {
        log.warn("Validación fallida: ${ex.message}")

        if (ex.code == "OTP_INVALID" || ex.code == "OTP_MAX_ATTEMPTS") {
            val ip = clientIp(request)
            val intentos = registerAlertHit("otp-invalido:$ip")
            if (intentos % ALERT_THRESHOLD == 0) {
                notifyTelegram(
                    "🚨 NordTafl [${appProperties.environment}] · $intentos códigos OTP incorrectos " +
                        "seguidos desde $ip. Posible ataque de fuerza bruta al código."
                )
            }
        }

        return buildResponse(
            status = HttpStatus.BAD_REQUEST,
            code = ex.code,
            title = "Parametros de entrada no validos",
            detail = ex.message,
            request = request
        )
    }

    @ExceptionHandler(UnauthorizedException::class)
    fun handleUnauthorized(
        ex: UnauthorizedException,
        request: HttpServletRequest
    ): ResponseEntity<ErrorResponse> {
        log.warn("No autorizado: ${ex.message}")

        if (ex.code == "INVALID_CREDENTIALS") {
            val ip = clientIp(request)
            val intentos = registerAlertHit("login-fallido:$ip")
            if (intentos % ALERT_THRESHOLD == 0) {
                notifyTelegram(
                    "🚨 NordTafl [${appProperties.environment}] · Posible login forzado: " +
                        "$intentos contraseñas incorrectas en 60 s desde $ip. Vigila esa IP."
                )
            }
        }

        return buildResponse(
            status = HttpStatus.UNAUTHORIZED,
            code = ex.code,
            title = "No autorizado",
            detail = ex.message,
            request = request
        )
    }

    @ExceptionHandler(ForbiddenException::class)
    fun handleForbidden(
        ex: ForbiddenException,
        request: HttpServletRequest
    ): ResponseEntity<ErrorResponse> {
        log.warn("Prohibido: ${ex.message}")
        return buildResponse(
            status = HttpStatus.FORBIDDEN,
            code = ex.code,
            title = "Prohibido",
            detail = ex.message,
            request = request
        )
    }

    @ExceptionHandler(DomainException::class)
    fun handleDomain(
        ex: DomainException,
        request: HttpServletRequest
    ): ResponseEntity<ErrorResponse> {
        log.warn("Error de dominio: ${ex.message}")
        return buildResponse(
            status = HttpStatus.BAD_REQUEST,
            code = ex.code,
            title = "Error de dominio",
            detail = ex.message,
            request = request
        )
    }

    @ExceptionHandler(MethodArgumentNotValidException::class)
    fun handleMethodArgumentNotValid(
        ex: MethodArgumentNotValidException,
        request: HttpServletRequest
    ): ResponseEntity<ErrorResponse> {
        val fieldError = ex.bindingResult.fieldErrors.firstOrNull()

        val detail = fieldError?.defaultMessage ?: "Parametros de entrada no validos"
        val code = when (fieldError?.field) {
            "correo" -> "INVALID_EMAIL"
            "password" -> "INVALID_PASSWORD_FORMAT"
            "nombre" -> "INVALID_NAME"
            else -> "VALIDATION_ERROR"
        }

        log.warn("Error de validacion en DTO: $detail")

        return buildResponse(
            status = HttpStatus.BAD_REQUEST,
            code = code,
            title = "Parametros de entrada no validos",
            detail = detail,
            request = request
        )
    }

    @ExceptionHandler(HttpMessageNotReadableException::class)
    fun handleMessageNotReadable(
        ex: HttpMessageNotReadableException,
        request: HttpServletRequest
    ): ResponseEntity<ErrorResponse> {
        log.warn("JSON/body no legible en ${request.requestURI}: ${ex.message}")
        return buildResponse(
            status = HttpStatus.BAD_REQUEST,
            code = "INVALID_JSON",
            title = "Cuerpo de petición no válido",
            detail = "El cuerpo de la petición no es un JSON válido o tiene un formato incorrecto.",
            request = request
        )
    }

    @ExceptionHandler(NoResourceFoundException::class)
    fun handleNoResourceFound(
        ex: NoResourceFoundException,
        request: HttpServletRequest
    ): ResponseEntity<ErrorResponse> {
        log.warn("Recurso estático/endpoint no encontrado: ${request.requestURI}")
        return buildResponse(
            status = HttpStatus.NOT_FOUND,
            code = "ENDPOINT_NOT_FOUND",
            title = "Recurso no encontrado",
            detail = "El endpoint ${request.requestURI} no existe.",
            request = request
        )
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException::class)
    fun handleMethodNotSupported(
        ex: HttpRequestMethodNotSupportedException,
        request: HttpServletRequest
    ): ResponseEntity<ErrorResponse> {
        log.warn("Método no permitido: ${request.method} ${request.requestURI}")
        return buildResponse(
            status = HttpStatus.METHOD_NOT_ALLOWED,
            code = "METHOD_NOT_ALLOWED",
            title = "Método no permitido",
            detail = "El método ${request.method} no está soportado para ${request.requestURI}.",
            request = request
        )
    }

    @ExceptionHandler(HttpMediaTypeNotSupportedException::class)
    fun handleMediaTypeNotSupported(
        ex: HttpMediaTypeNotSupportedException,
        request: HttpServletRequest
    ): ResponseEntity<ErrorResponse> {
        log.warn("Media type no soportado en ${request.requestURI}: ${ex.contentType}")
        return buildResponse(
            status = HttpStatus.UNSUPPORTED_MEDIA_TYPE,
            code = "UNSUPPORTED_MEDIA_TYPE",
            title = "Tipo de contenido no soportado",
            detail = "El Content-Type enviado no está soportado para este endpoint.",
            request = request
        )
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException::class)
    fun handleTypeMismatch(
        ex: MethodArgumentTypeMismatchException,
        request: HttpServletRequest
    ): ResponseEntity<ErrorResponse> {
        log.warn("Parámetro con tipo inválido en ${request.requestURI}: ${ex.name}")
        return buildResponse(
            status = HttpStatus.BAD_REQUEST,
            code = "INVALID_PARAMETER",
            title = "Parámetro no válido",
            detail = "El parámetro '${ex.name}' tiene un valor con formato incorrecto.",
            request = request
        )
    }

    @ExceptionHandler(RateLimitExceededException::class)
    fun handleRateLimitExceeded(
        ex: RateLimitExceededException,
        request: HttpServletRequest
    ): ResponseEntity<ErrorResponse> {
        log.warn("Rate limit excedido en ${request.requestURI}: ${ex.message}")

        val errorResponse = ErrorResponse(
            type = "https://api.nordtafl.app/errors/rate-limit-exceeded",
            title = "Demasiadas peticiones",
            status = HttpStatus.TOO_MANY_REQUESTS.value(),
            detail = ex.message,
            instance = request.requestURI,
            code = ex.code,
            timestamp = Instant.now(),
            correlationId = UUID.randomUUID().toString()
        )

        return ResponseEntity
            .status(HttpStatus.TOO_MANY_REQUESTS)
            .header("Retry-After", ex.retryAfterSeconds.toString())
            .body(errorResponse)
    }

    @ExceptionHandler(TooManyRequestsException::class)
    fun handleTooManyRequests(
        ex: TooManyRequestsException,
        request: HttpServletRequest
    ): ResponseEntity<ErrorResponse> {
        log.warn("Rate limit excedido: ${ex.message}")

        if (ex.code == "OTP_COOLDOWN") {
            val ip = clientIp(request)
            if (registerAlertHit("otp-spam:$ip") == 1) {
                notifyTelegram(
                    "🚨 NordTafl [${appProperties.environment}] · Spam de OTP: se solicitó otro " +
                        "código antes de 60 s desde $ip."
                )
            }
        }

        return buildResponse(
            status = HttpStatus.TOO_MANY_REQUESTS,
            code = ex.code,
            title = "Demasiadas peticiones",
            detail = ex.message ?: "Has excedido el limite de peticiones permitido.",
            request = request
        )
    }

    @ExceptionHandler(Exception::class)
    fun handleGeneric(
        ex: Exception,
        request: HttpServletRequest
    ): ResponseEntity<ErrorResponse> {
        log.error("Error no controlado en ${request.requestURI}", ex)

        val correlationId = UUID.randomUUID().toString()
        notifyTelegram(
            "🔴 NordTafl [${appProperties.environment}] · Fallo interno al atender " +
                "${request.method} ${request.requestURI}. La petición no se pudo completar. " +
                "Seguimiento: $correlationId. Revisa los logs."
        )

        return buildResponse(
            status = HttpStatus.INTERNAL_SERVER_ERROR,
            code = "INTERNAL_ERROR",
            title = "Error interno",
            detail = "Ocurrio un error inesperado. Intenta de nuevo mas tarde.",
            request = request,
            correlationId = correlationId
        )
    }

    private fun buildResponse(
        status: HttpStatus,
        code: String,
        title: String,
        detail: String,
        request: HttpServletRequest,
        correlationId: String = UUID.randomUUID().toString()
    ): ResponseEntity<ErrorResponse> {
        val errorResponse = ErrorResponse(
            type = "https://api.nordtafl.app/errors/${code.lowercase().replace("_", "-")}",
            title = title,
            status = status.value(),
            detail = detail,
            instance = request.requestURI,
            code = code,
            timestamp = Instant.now(),
            correlationId = correlationId
        )
        return ResponseEntity.status(status).body(errorResponse)
    }

    /**
     * Envía la notificación sin propagar fallos: si Telegram está caído o mal
     * configurado, el usuario debe recibir su respuesta original igualmente.
     */
    private fun notifyTelegram(message: String) {
        try {
            telegramNotifier.sendError(message)
        } catch (ex: Exception) {
            log.warn("No se pudo enviar la notificación a Telegram: {}", ex.message)
        }
    }

    /**
     * Cuenta eventos por clave dentro de una ventana de 60 s para evitar
     * inundar el chat con notificaciones repetidas.
     */
    private fun registerAlertHit(key: String): Int {
        val now = Instant.now()

        if (alertWindows.size > MAX_TRACKED_KEYS) {
            alertWindows.entries.removeIf {
                Duration.between(it.value.startedAt, now).seconds >= ALERT_WINDOW_SECONDS
            }
        }

        val counter = alertWindows.compute(key) { _, current ->
            if (current == null || Duration.between(current.startedAt, now).seconds >= ALERT_WINDOW_SECONDS) {
                AlertWindow(startedAt = now, count = 1)
            } else {
                current.copy(count = current.count + 1)
            }
        }

        return counter?.count ?: 1
    }

    private fun clientIp(request: HttpServletRequest): String {
        val forwarded = request.getHeader("X-Forwarded-For")
        return forwarded
            ?.split(",")
            ?.firstOrNull()
            ?.trim()
            ?.takeIf { it.isNotEmpty() }
            ?: request.remoteAddr
            ?: "IP desconocida"
    }

    private data class AlertWindow(val startedAt: Instant, val count: Int)

    private companion object {
        const val ALERT_WINDOW_SECONDS = 60L
        const val ALERT_THRESHOLD = 3
        const val MAX_TRACKED_KEYS = 5_000
    }
}