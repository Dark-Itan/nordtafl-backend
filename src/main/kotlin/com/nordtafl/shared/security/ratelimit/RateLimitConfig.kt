package com.nordtafl.shared.security.ratelimit

import io.github.bucket4j.distributed.proxy.ProxyManager
import io.github.bucket4j.redis.lettuce.cas.LettuceBasedProxyManager
import io.lettuce.core.RedisClient
import io.lettuce.core.RedisURI
import org.springframework.beans.factory.annotation.Value
import org.springframework.boot.context.properties.EnableConfigurationProperties
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration
@EnableConfigurationProperties(RateLimitProperties::class)
class RateLimitConfig(
    @Value("\${spring.data.redis.url:redis://localhost:6379}") private val redisUrl: String,
    @Value("\${spring.data.redis.ssl.enabled:false}") private val sslEnabled: Boolean
) {

    @Bean
    fun rateLimitProxyManager(): ProxyManager<ByteArray> {

        val redisUri = RedisURI.create(redisUrl)

        if (sslEnabled) {
            redisUri.isSsl = true
        }

        val redisClient = RedisClient.create(redisUri)
        return LettuceBasedProxyManager.builderFor(redisClient).build()
    }
}