package com.example.demo.dto

data class UserDto(
    val id: String?,
    val username: String,
    val email: String,
    val age: Int,
    val tags: List<String> = emptyList()
)

data class CreateUserRequest(
    val username: String,
    val email: String,
    val age: Int,
    val tags: List<String> = emptyList()
)

