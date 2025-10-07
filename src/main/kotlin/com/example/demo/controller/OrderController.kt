package com.example.demo.controller

import com.example.demo.dto.CreateOrderRequest
import com.example.demo.dto.OrderDto
import com.example.demo.service.OrderService
import kotlinx.coroutines.flow.Flow
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
import reactor.core.publisher.Flux
import reactor.core.publisher.Mono
import java.math.BigDecimal

@RestController
@RequestMapping("/api/orders")
class OrderController(private val orderService: OrderService) {

    @PostMapping
    suspend fun createOrder(@RequestBody request: CreateOrderRequest): ResponseEntity<OrderDto> {
        val order = orderService.createOrder(request)
        return ResponseEntity.status(HttpStatus.CREATED).body(order)
    }

    @GetMapping("/{id}")
    suspend fun getOrderById(@PathVariable id: Long): ResponseEntity<OrderDto> {
        val order = orderService.getOrderById(id)
        return if (order != null) {
            ResponseEntity.ok(order)
        } else {
            ResponseEntity.notFound().build()
        }
    }

    @GetMapping("/user/{userId}")
    fun getOrdersByUserId(@PathVariable userId: String): Flux<OrderDto> {
        return orderService.getOrdersByUserId(userId)
    }

    @GetMapping("/expensive")
    fun getExpensiveOrders(@RequestParam minPrice: BigDecimal): Flow<OrderDto> {
        return orderService.getExpensiveOrders(minPrice)
    }

    @GetMapping("/recent/{userId}")
    fun getRecentOrdersByUser(
        @PathVariable userId: String,
        @RequestParam(defaultValue = "10") limit: Int
    ): Mono<List<OrderDto>> {
        return orderService.getRecentOrdersByUser(userId, limit)
    }

    @DeleteMapping("/{id}")
    suspend fun deleteOrder(@PathVariable id: Long): ResponseEntity<Void> {
        val deleted = orderService.deleteOrder(id)
        return if (deleted) {
            ResponseEntity.noContent().build()
        } else {
            ResponseEntity.notFound().build()
        }
    }
}

