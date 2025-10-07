package com.example.demo.service

import com.example.demo.dto.OrderDto
import com.example.demo.dto.UserDto
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.reactive.awaitFirstOrNull
import org.springframework.stereotype.Service
import reactor.core.publisher.Flux

@Service
class AggregateService(
    private val userService: UserService,
    private val orderService: OrderService
) {

    data class UserWithOrders(
        val user: UserDto,
        val orders: List<OrderDto>
    )

    suspend fun getUsersWithOrders(): List<UserWithOrders> {
        val users = userService.getAllUsers().toList()
        return users.map { user ->
            val orders = orderService.getOrdersByUserId(user.id!!)
                .collectList()
                .awaitFirstOrNull() ?: emptyList()
            UserWithOrders(user, orders)
        }
    }

    suspend fun getUserWithOrdersById(userId: String): UserWithOrders? {
        val user = userService.getUserById(userId) ?: return null
        val orders = orderService.getOrdersByUserId(userId)
            .collectList()
            .awaitFirstOrNull() ?: emptyList()
        return UserWithOrders(user, orders)
    }
}

