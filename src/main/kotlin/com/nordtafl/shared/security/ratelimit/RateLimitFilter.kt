package com.nordtafl.shared.security.ratelimit

import io.github.bucket4j.Bandwidth
import io.github.bucket4j.Bucket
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
import com.nordtafl.shared.exception.RateLimitExceededException
@Component
class RateLimitFilter(
    private val proxyManager: ProxyManager<ByteArray>,
    private val properties: RateLimitProperties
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
            throw RateLimitExceededException(
                message = "Has excedido el límite de peticiones para este endpoint. Intenta de nuevo en ${config.refillDuration} segundos.",
                retryAfterSeconds = config.refillDuration
            )
        }
        filterChain.doFilter(request, response)
    }
}