package com.example.demo.service

import com.example.demo.dto.CreateUserRequest
import com.example.demo.dto.UserDto
import com.example.demo.model.User
import com.example.demo.repository.UserRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.reactive.asFlow
import kotlinx.coroutines.reactive.awaitFirst
import kotlinx.coroutines.reactive.awaitFirstOrNull
import org.springframework.stereotype.Service
import reactor.core.publisher.Flux
import reactor.core.publisher.Mono
import reactor.kotlin.core.publisher.toFlux

@Service
class UserService(private val userRepository: UserRepository) {

    suspend fun createUser(request: CreateUserRequest): UserDto {
        val user = User(
            username = request.username,
            email = request.email,
            age = request.age,
            tags = request.tags
        )
        return userRepository.save(user).awaitFirst().toDto()
    }

    suspend fun getUserById(id: String): UserDto? {
        return userRepository.findById(id).awaitFirstOrNull()?.toDto()
    }

    fun getAllUsers(): Flow<UserDto> {
        return userRepository.findAll()
            .asFlow()
            .map { it.toDto() }
    }

    fun getUsersByTag(tag: String): Flux<UserDto> {
        return userRepository.findByTagsContaining(tag)
            .map { it.toDto() }
    }

    fun getUsersOlderThan(age: Int): Mono<List<UserDto>> {
        return userRepository.findByAgeGreaterThan(age)
            .map { it.toDto() }
            .collectList()
    }

    suspend fun deleteUser(id: String): Boolean {
        return try {
            userRepository.deleteById(id).awaitFirstOrNull()
            true
        } catch (e: Exception) {
            false
        }
    }

    private fun User.toDto() = UserDto(
        id = id,
        username = username,
        email = email,
        age = age,
        tags = tags
    )
}

