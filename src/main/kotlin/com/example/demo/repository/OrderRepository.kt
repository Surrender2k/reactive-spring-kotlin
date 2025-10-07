package com.example.demo.repository

import com.example.demo.model.Order
import org.springframework.data.r2dbc.repository.Query
import org.springframework.data.repository.reactive.ReactiveCrudRepository
import org.springframework.stereotype.Repository
import reactor.core.publisher.Flux
import java.math.BigDecimal

@Repository
interface OrderRepository : ReactiveCrudRepository<Order, Long> {
    fun findByUserId(userId: String): Flux<Order>
    
    @Query("SELECT * FROM orders WHERE price > :minPrice ORDER BY created_at DESC")
    fun findExpensiveOrders(minPrice: BigDecimal): Flux<Order>
    
    @Query("SELECT * FROM orders WHERE user_id = :userId ORDER BY created_at DESC LIMIT :limit")
    fun findRecentOrdersByUser(userId: String, limit: Int): Flux<Order>
}

