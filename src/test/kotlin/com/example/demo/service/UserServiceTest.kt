package com.example.demo.service

import com.example.demo.dto.CreateUserRequest
import com.example.demo.model.User
import com.example.demo.repository.UserRepository
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.InjectMocks
import org.mockito.Mock
import org.mockito.junit.jupiter.MockitoExtension
import org.mockito.kotlin.any
import org.mockito.kotlin.whenever
import reactor.core.publisher.Flux
import reactor.core.publisher.Mono
import reactor.test.StepVerifier
import kotlin.test.assertEquals
import kotlin.test.assertNotNull

@ExtendWith(MockitoExtension::class)
class UserServiceTest {

    @Mock
    private lateinit var userRepository: UserRepository

    @InjectMocks
    private lateinit var userService: UserService

    @Test
    fun `createUser should save and return user`() = runTest {
        val request = CreateUserRequest(
            username = "testuser",
            email = "test@example.com",
            age = 25,
            tags = listOf("kotlin", "reactive")
        )
        
        val savedUser = User(
            id = "123",
            username = request.username,
            email = request.email,
            age = request.age,
            tags = request.tags
        )

        whenever(userRepository.save(any())).thenReturn(Mono.just(savedUser))

        val result = userService.createUser(request)

        assertNotNull(result)
        assertEquals("123", result.id)
        assertEquals("testuser", result.username)
        assertEquals("test@example.com", result.email)
        assertEquals(25, result.age)
    }

    @Test
    fun `getUsersByTag should return users with tag using StepVerifier`() {
        val users = listOf(
            User(id = "1", username = "user1", email = "user1@test.com", age = 20, tags = listOf("kotlin")),
            User(id = "2", username = "user2", email = "user2@test.com", age = 30, tags = listOf("kotlin"))
        )

        whenever(userRepository.findByTagsContaining("kotlin"))
            .thenReturn(Flux.fromIterable(users))

        val result = userService.getUsersByTag("kotlin")

        StepVerifier.create(result)
            .expectNextMatches { it.username == "user1" }
            .expectNextMatches { it.username == "user2" }
            .verifyComplete()
    }

    @Test
    fun `getUsersOlderThan should return list of users`() {
        val users = listOf(
            User(id = "1", username = "user1", email = "user1@test.com", age = 30, tags = emptyList()),
            User(id = "2", username = "user2", email = "user2@test.com", age = 35, tags = emptyList())
        )

        whenever(userRepository.findByAgeGreaterThan(25))
            .thenReturn(Flux.fromIterable(users))

        val result = userService.getUsersOlderThan(25)

        StepVerifier.create(result)
            .expectNextMatches { it.size == 2 }
            .verifyComplete()
    }
}

