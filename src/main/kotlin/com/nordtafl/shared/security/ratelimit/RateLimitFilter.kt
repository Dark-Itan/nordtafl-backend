package com.nordtafl.shared.security.ratelimit

import com.fasterxml.jackson.databind.ObjectMapper
import com.nordtafl.shared.dto.ErrorResponse
import io.github.bucket4j.Bandwidth
import io.github.bucket4j.BucketConfiguration
import io.github.bucket4j.distributed.proxy.ProxyManager
import jakarta.servlet.FilterChain
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.slf4j.LoggerFactory
import org.springframework.http.HttpStatus
import org.springframework.http.MediaType
import org.springframework.stereotype.Component
import org.springframework.web.filter.OncePerRequestFilter
import java.time.Duration
import java.time.Instant
import java.util.UUID

@Component
class RateLimitFilter(
    private val proxyManager: ProxyManager<ByteArray>,
    private val properties: RateLimitProperties,
    private val objectMapper: ObjectMapper
) : OncePerRequestFilter() {

    private val log = LoggerFactory.getLogger(RateLimitFilter::class.java)

    override fun doFilterInternal(
        request: HttpServletRequest,
        response: HttpServletResponse,
        filterChain: FilterChain
    ) {
        if (!properties.enabled) {
            filterChain.doFilter(request, response)
            return
        }

        val path = request.requestURI
        val config = properties.findConfigForPath(path)
        val key = "rate:${request.remoteAddr}:$path"

        val bucketConfig = BucketConfiguration.builder()
            .addLimit(
                Bandwidth.builder()
                    .capacity(config.capacity)
                    .refillGreedy(config.refillTokens, Duration.ofSeconds(config.refillDuration))
                    .build()
            )
            .build()

        val bucket = proxyManager.builder().build(key.toByteArray(), bucketConfig)

        if (!bucket.tryConsume(1)) {
            log.warn("Rate limit excedido para path: $path, IP: ${request.remoteAddr}")
            writeRateLimitResponse(request, response, config.refillDuration)
            return
        }
        filterChain.doFilter(request, response)
    }

    private fun writeRateLimitResponse(request: HttpServletRequest, response: HttpServletResponse, retryAfterSeconds: Long) {
        if (response.isCommitted) return
        val error = ErrorResponse(
            type = "https://api.nordtafl.app/errors/rate-limit-exceeded",
            title = "Demasiadas peticiones",
            status = HttpStatus.TOO_MANY_REQUESTS.value(),
            detail = "Has excedido el límite de peticiones para este endpoint. Intenta de nuevo en $retryAfterSeconds segundos.",
            instance = request.requestURI,
            code = "RATE_LIMIT_EXCEEDED",
            timestamp = Instant.now(),
            correlationId = UUID.randomUUID().toString()
        )
        response.status = HttpStatus.TOO_MANY_REQUESTS.value()
        response.setHeader("Retry-After", retryAfterSeconds.toString())
        response.contentType = MediaType.APPLICATION_JSON_VALUE
        response.characterEncoding = "UTF-8"
        response.writer.write(objectMapper.writeValueAsString(error))
    }
}