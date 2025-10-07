package com.example.demo.repository

import com.example.demo.model.User
import org.springframework.data.mongodb.repository.ReactiveMongoRepository
import org.springframework.stereotype.Repository
import reactor.core.publisher.Flux

@Repository
interface UserRepository : ReactiveMongoRepository<User, String> {
    fun findByUsername(username: String): Flux<User>
    fun findByAgeGreaterThan(age: Int): Flux<User>
    fun findByTagsContaining(tag: String): Flux<User>
}

