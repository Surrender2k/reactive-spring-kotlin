package com.example.demo.service

import com.example.demo.dto.CreateOrderRequest
import com.example.demo.dto.OrderDto
import com.example.demo.model.Order
import com.example.demo.repository.OrderRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.reactive.asFlow
import kotlinx.coroutines.reactive.awaitFirst
import kotlinx.coroutines.reactive.awaitFirstOrNull
import org.springframework.stereotype.Service
import reactor.core.publisher.Flux
import reactor.core.publisher.Mono
import reactor.kotlin.core.publisher.switchIfEmpty
import java.math.BigDecimal

@Service
class OrderService(private val orderRepository: OrderRepository) {

    suspend fun createOrder(request: CreateOrderRequest): OrderDto {
        val order = Order(
            userId = request.userId,
            productName = request.productName,
            quantity = request.quantity,
            price = request.price
        )
        return orderRepository.save(order).awaitFirst().toDto()
    }

    fun getOrdersByUserId(userId: String): Flux<OrderDto> {
        return orderRepository.findByUserId(userId)
            .map { it.toDto() }
    }

    fun getExpensiveOrders(minPrice: BigDecimal): Flow<OrderDto> {
        return orderRepository.findExpensiveOrders(minPrice)
            .asFlow()
            .map { it.toDto() }
    }

    fun getRecentOrdersByUser(userId: String, limit: Int): Mono<List<OrderDto>> {
        return orderRepository.findRecentOrdersByUser(userId, limit)
            .map { it.toDto() }
            .collectList()
    }

    suspend fun getOrderById(id: Long): OrderDto? {
        return orderRepository.findById(id).awaitFirstOrNull()?.toDto()
    }

    suspend fun deleteOrder(id: Long): Boolean {
        return try {
            orderRepository.deleteById(id).awaitFirstOrNull()
            true
        } catch (e: Exception) {
            false
        }
    }

    private fun Order.toDto() = OrderDto(
        id = id,
        userId = userId,
        productName = productName,
        quantity = quantity,
        price = price
    )
}

