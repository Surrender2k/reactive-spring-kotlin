package com.example.demo.controller

import com.example.demo.dto.CreateUserRequest
import com.example.demo.dto.UserDto
import com.example.demo.service.UserService
import kotlinx.coroutines.flow.Flow
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
import reactor.core.publisher.Flux
import reactor.core.publisher.Mono

@RestController
@RequestMapping("/api/users")
class UserController(private val userService: UserService) {

    @PostMapping
    suspend fun createUser(@RequestBody request: CreateUserRequest): ResponseEntity<UserDto> {
        val user = userService.createUser(request)
        return ResponseEntity.status(HttpStatus.CREATED).body(user)
    }

    @GetMapping("/{id}")
    suspend fun getUserById(@PathVariable id: String): ResponseEntity<UserDto> {
        val user = userService.getUserById(id)
        return if (user != null) {
            ResponseEntity.ok(user)
        } else {
            ResponseEntity.notFound().build()
        }
    }

    @GetMapping
    fun getAllUsers(): Flow<UserDto> {
        return userService.getAllUsers()
    }

    @GetMapping("/by-tag/{tag}")
    fun getUsersByTag(@PathVariable tag: String): Flux<UserDto> {
        return userService.getUsersByTag(tag)
    }

    @GetMapping("/older-than/{age}")
    fun getUsersOlderThan(@PathVariable age: Int): Mono<List<UserDto>> {
        return userService.getUsersOlderThan(age)
    }

    @DeleteMapping("/{id}")
    suspend fun deleteUser(@PathVariable id: String): ResponseEntity<Void> {
        val deleted = userService.deleteUser(id)
        return if (deleted) {
            ResponseEntity.noContent().build()
        } else {
            ResponseEntity.notFound().build()
        }
    }
}

