package com.example.demo.model

import org.springframework.data.annotation.Id
import org.springframework.data.relational.core.mapping.Table
import java.math.BigDecimal
import java.time.LocalDateTime

@Table("orders")
data class Order(
    @Id
    val id: Long? = null,
    val userId: String,
    val productName: String,
    val quantity: Int,
    val price: BigDecimal,
    val createdAt: LocalDateTime = LocalDateTime.now()
)

