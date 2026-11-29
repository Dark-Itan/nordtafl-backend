package com.nordtafl.shared.security

import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.http.HttpMethod
import org.springframework.security.config.annotation.web.builders.HttpSecurity
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity
import org.springframework.security.config.http.SessionCreationPolicy
import org.springframework.security.web.SecurityFilterChain
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter
import com.nordtafl.shared.security.ratelimit.RateLimitFilter

@Configuration
@EnableWebSecurity
class SecurityConfig(
    private val jwtAuthenticationFilter: JwtAuthenticationFilter,
    private val unauthorizedEntryPoint: UnauthorizedEntryPoint,
    private val rateLimitFilter: RateLimitFilter

) {

    @Bean
    fun securityFilterChain(http: HttpSecurity): SecurityFilterChain {
        http
            .csrf { it.disable() }
            .cors { }
            .sessionManagement { it.sessionCreationPolicy(SessionCreationPolicy.STATELESS) }
            .exceptionHandling { it.authenticationEntryPoint(unauthorizedEntryPoint) }
            .authorizeHttpRequests { auth ->

                // Endpoints públicos
                auth.requestMatchers("/", "/actuator/**").permitAll()

                auth.requestMatchers(
                    "/swagger-ui/**",
                    "/swagger-ui.html",
                    "/v3/api-docs/**",
                    "/swagger-resources/**",
                    "/webjars/**"
                ).permitAll()

                auth.requestMatchers(HttpMethod.GET, "/api/v1/health/**").permitAll()

                // Auth públicos
                auth.requestMatchers(HttpMethod.POST, "/api/v1/auth/register").permitAll()
                auth.requestMatchers(HttpMethod.POST, "/api/v1/auth/login").permitAll()
                auth.requestMatchers(HttpMethod.POST, "/api/v1/auth/logout").permitAll()
                auth.requestMatchers(HttpMethod.POST, "/api/v1/auth/otp/request").permitAll()
                auth.requestMatchers(HttpMethod.POST, "/api/v1/auth/otp/verify").permitAll()
                auth.requestMatchers(HttpMethod.POST, "/api/v1/auth/token/refresh").permitAll()
                auth.requestMatchers(HttpMethod.POST, "/api/v1/auth/password/forgot").permitAll()
                auth.requestMatchers(HttpMethod.POST, "/api/v1/auth/password/reset").permitAll()
                auth.requestMatchers(HttpMethod.POST, "/api/v1/auth/google").permitAll()
                auth.requestMatchers(HttpMethod.POST, "/api/v1/auth/webauthn/login/challenge").permitAll()
                auth.requestMatchers(HttpMethod.POST, "/api/v1/auth/webauthn/login/verify").permitAll()
                auth.requestMatchers(HttpMethod.GET, "/api/v1/leaderboard").permitAll()
                auth.requestMatchers(HttpMethod.GET, "/api/v1/health").permitAll()
                auth.anyRequest().authenticated()
            }

            .httpBasic { it.disable() }
            .formLogin { it.disable() }
            .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter::class.java)
            .addFilterBefore(rateLimitFilter, JwtAuthenticationFilter::class.java)

        return http.build()
    }
}