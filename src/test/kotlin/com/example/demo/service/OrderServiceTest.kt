package com.example.demo.service

import com.example.demo.dto.CreateOrderRequest
import com.example.demo.model.Order
import com.example.demo.repository.OrderRepository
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
import java.math.BigDecimal
import kotlin.test.assertEquals
import kotlin.test.assertNotNull

@ExtendWith(MockitoExtension::class)
class OrderServiceTest {

    @Mock
    private lateinit var orderRepository: OrderRepository

    @InjectMocks
    private lateinit var orderService: OrderService

    @Test
    fun `createOrder should save and return order`() = runTest {
        val request = CreateOrderRequest(
            userId = "user123",
            productName = "Laptop",
            quantity = 1,
            price = BigDecimal("999.99")
        )

        val savedOrder = Order(
            id = 1L,
            userId = request.userId,
            productName = request.productName,
            quantity = request.quantity,
            price = request.price
        )

        whenever(orderRepository.save(any())).thenReturn(Mono.just(savedOrder))

        val result = orderService.createOrder(request)

        assertNotNull(result)
        assertEquals(1L, result.id)
        assertEquals("user123", result.userId)
        assertEquals("Laptop", result.productName)
    }

    @Test
    fun `getOrdersByUserId should return all user orders`() {
        val orders = listOf(
            Order(id = 1L, userId = "user123", productName = "Product1", quantity = 1, price = BigDecimal("10.00")),
            Order(id = 2L, userId = "user123", productName = "Product2", quantity = 2, price = BigDecimal("20.00"))
        )

        whenever(orderRepository.findByUserId("user123"))
            .thenReturn(Flux.fromIterable(orders))

        val result = orderService.getOrdersByUserId("user123")

        StepVerifier.create(result)
            .expectNextMatches { it.productName == "Product1" }
            .expectNextMatches { it.productName == "Product2" }
            .verifyComplete()
    }

    @Test
    fun `getRecentOrdersByUser should return limited orders`() {
        val orders = listOf(
            Order(id = 1L, userId = "user123", productName = "Product1", quantity = 1, price = BigDecimal("10.00"))
        )

        whenever(orderRepository.findRecentOrdersByUser("user123", 5))
            .thenReturn(Flux.fromIterable(orders))

        val result = orderService.getRecentOrdersByUser("user123", 5)

        StepVerifier.create(result)
            .expectNextMatches { it.size == 1 && it[0].productName == "Product1" }
            .verifyComplete()
    }
}

