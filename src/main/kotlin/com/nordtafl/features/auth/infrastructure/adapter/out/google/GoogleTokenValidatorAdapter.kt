package com.nordtafl.features.auth.infrastructure.adapter.out.google

import com.google.api.client.googleapis.auth.oauth2.GoogleIdTokenVerifier
import com.google.api.client.http.javanet.NetHttpTransport
import com.google.api.client.json.gson.GsonFactory
import com.nordtafl.features.auth.domain.port.out.GoogleTokenValidatorPort
import com.nordtafl.features.auth.domain.port.out.GoogleUserInfo
import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Component
import java.util.Collections

@Component
class GoogleTokenValidatorAdapter(
    @Value("\${app.google.client-id}") private val clientId: String
) : GoogleTokenValidatorPort {

    private val log = LoggerFactory.getLogger(GoogleTokenValidatorAdapter::class.java)

    override fun validate(idToken: String): GoogleUserInfo? {
        return try {
            val verifier = GoogleIdTokenVerifier.Builder(NetHttpTransport(), GsonFactory.getDefaultInstance())
                .setAudience(Collections.singletonList(clientId))
                .build()

            val idTokenParsed = verifier.verify(idToken)
            if (idTokenParsed != null) {
                val payload = idTokenParsed.payload
                GoogleUserInfo(
                    email = payload.email,
                    name = payload["name"] as String? ?: "Usuario Google",
                    googleId = payload.subject
                )
            } else {
                log.warn("Token de Google invalido")
                null
            }
        } catch (e: Exception) {
            log.error("Error validando token de Google: ${e.message}", e)
            null
        }
    }
}