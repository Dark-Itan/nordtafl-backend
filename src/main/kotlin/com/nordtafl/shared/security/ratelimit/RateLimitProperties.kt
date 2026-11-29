package com.nordtafl.shared.security.ratelimit

import org.springframework.boot.context.properties.ConfigurationProperties

@ConfigurationProperties(prefix = "app.rate-limit")
data class RateLimitProperties(
    val enabled: Boolean = true,
    val default: LimitConfig = LimitConfig(),
    val endpoints: Map<String, EndpointLimitConfig> = emptyMap()
) {
    data class LimitConfig(
        val capacity: Long = 100,
        val refillTokens: Long = 100,
        val refillDuration: Long = 60
    )

    data class EndpointLimitConfig(
        val path: String = "",
        val capacity: Long = 100,
        val refillTokens: Long = 100,
        val refillDuration: Long = 60
    )

    fun findConfigForPath(path: String): LimitConfig {
        val endpoint = endpoints.values.firstOrNull { config ->
            path == config.path || path.startsWith("${config.path}/")
        }
        return if (endpoint != null) {
            LimitConfig(endpoint.capacity, endpoint.refillTokens, endpoint.refillDuration)
        } else {
            default
        }
    }
}