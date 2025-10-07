package com.example.demo.controller

import com.example.demo.dto.CreateUserRequest
import com.example.demo.dto.UserDto
import com.example.demo.service.UserService
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import org.junit.jupiter.api.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.whenever
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.reactive.WebFluxTest
import org.springframework.boot.test.mock.mockito.MockBean
import org.springframework.http.MediaType
import org.springframework.test.web.reactive.server.WebTestClient
import reactor.core.publisher.Flux
import reactor.core.publisher.Mono

@WebFluxTest(UserController::class)
class UserControllerTest {

    @Autowired
    private lateinit var webTestClient: WebTestClient

    @MockBean
    private lateinit var userService: UserService

    @Test
    fun `POST create user should return created user`() {
        val request = CreateUserRequest(
            username = "testuser",
            email = "test@example.com",
            age = 25,
            tags = listOf("kotlin")
        )

        val userDto = UserDto(
            id = "123",
            username = "testuser",
            email = "test@example.com",
            age = 25,
            tags = listOf("kotlin")
        )

        runBlocking {
            whenever(userService.createUser(any())).thenReturn(userDto)
        }

        webTestClient.post()
            .uri("/api/users")
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(request)
            .exchange()
            .expectStatus().isCreated
            .expectBody()
            .jsonPath("$.id").isEqualTo("123")
            .jsonPath("$.username").isEqualTo("testuser")
    }

    @Test
    fun `GET all users should return user list`() {
        val users = listOf(
            UserDto(id = "1", username = "user1", email = "user1@test.com", age = 20, tags = emptyList()),
            UserDto(id = "2", username = "user2", email = "user2@test.com", age = 30, tags = emptyList())
        )

        whenever(userService.getAllUsers()).thenReturn(flowOf(*users.toTypedArray()))

        webTestClient.get()
            .uri("/api/users")
            .exchange()
            .expectStatus().isOk
            .expectBodyList(UserDto::class.java)
            .hasSize(2)
    }

    @Test
    fun `GET users by tag should return filtered users`() {
        val users = listOf(
            UserDto(id = "1", username = "user1", email = "user1@test.com", age = 20, tags = listOf("kotlin"))
        )

        whenever(userService.getUsersByTag("kotlin"))
            .thenReturn(Flux.fromIterable(users))

        webTestClient.get()
            .uri("/api/users/by-tag/kotlin")
            .exchange()
            .expectStatus().isOk
            .expectBodyList(UserDto::class.java)
            .hasSize(1)
    }

    @Test
    fun `GET users older than should return filtered users`() {
        val users = listOf(
            UserDto(id = "1", username = "user1", email = "user1@test.com", age = 30, tags = emptyList())
        )

        whenever(userService.getUsersOlderThan(25))
            .thenReturn(Mono.just(users))

        webTestClient.get()
            .uri("/api/users/older-than/25")
            .exchange()
            .expectStatus().isOk
            .expectBodyList(UserDto::class.java)
            .hasSize(1)
    }
}

