package com.example.demo.dto

import java.math.BigDecimal

data class OrderDto(
    val id: Long?,
    val userId: String,
    val productName: String,
    val quantity: Int,
    val price: BigDecimal
)

data class CreateOrderRequest(
    val userId: String,
    val productName: String,
    val quantity: Int,
    val price: BigDecimal
)

