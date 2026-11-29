package com.nordtafl.features.game.infrastructure.config

import com.nordtafl.features.game.domain.model.BoardStateManager
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration
class GameConfig {

    @Bean
    fun boardStateManager(): BoardStateManager {
        return BoardStateManager()
    }
}