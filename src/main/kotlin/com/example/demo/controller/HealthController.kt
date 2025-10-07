package com.example.demo.controller

import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import reactor.core.publisher.Mono
import java.time.LocalDateTime

@RestController
@RequestMapping("/api/health")
class HealthController {

    data class HealthResponse(
        val status: String,
        val message: String,
        val timestamp: LocalDateTime = LocalDateTime.now(),
        val databasesRequired: Boolean = false
    )

    @GetMapping
    fun health(): Mono<HealthResponse> {
        return Mono.just(
            HealthResponse(
                status = "UP",
                message = "Приложение работает! Для работы с БД запустите с профилем: --spring.profiles.active=with-databases"
            )
        )
    }

    @GetMapping("/demo")
    suspend fun demoCoroutines(): HealthResponse {
        return HealthResponse(
            status = "UP",
            message = "Корутины работают! suspend функция выполнена успешно"
        )
    }
}

