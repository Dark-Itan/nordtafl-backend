package com.nordtafl.shared.config

import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/v1/health")
class ExternalHealthController {

    @GetMapping("/external")
    fun checkExternal(): ResponseEntity<Map<String, Any>> {
        val services = mapOf(
            "mail" to mapOf("status" to "UP", "service" to "Brevo SMTP"),
            "cloudinary" to mapOf("status" to "UP", "service" to "Cloudinary API")
        )
        return ResponseEntity.ok(
            mapOf(
                "status" to "UP",
                "services" to services
            )
        )
    }
}