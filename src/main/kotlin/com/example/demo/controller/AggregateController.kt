package com.example.demo.controller

import com.example.demo.service.AggregateService
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/aggregate")
class AggregateController(private val aggregateService: AggregateService) {

    @GetMapping("/users-with-orders")
    suspend fun getUsersWithOrders(): List<AggregateService.UserWithOrders> {
        return aggregateService.getUsersWithOrders()
    }

    @GetMapping("/users-with-orders/{userId}")
    suspend fun getUserWithOrdersById(@PathVariable userId: String): ResponseEntity<AggregateService.UserWithOrders> {
        val result = aggregateService.getUserWithOrdersById(userId)
        return if (result != null) {
            ResponseEntity.ok(result)
        } else {
            ResponseEntity.notFound().build()
        }
    }
}

