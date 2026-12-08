package com.example.coffeemood.data

import androidx.annotation.StringRes
import com.example.coffeemood.R

// Статусы заказа
enum class OrderStatus(@StringRes val nameRes: Int) {
    ACCEPTED(R.string.status_accepted),
    COOKING(R.string.status_cooking),
    READY(R.string.status_ready),
    ISSUED(R.string.status_issued)
}

data class OrderItem(
    val product: Product,
    val size: Size?,
    val milk: Milk?,
    val quantity: Int,
    val unitPrice: Int
)

data class Order(
    val number: Int,
    val createdAt: Long,
    val shopAddress: String,
    val items: List<OrderItem>,
    val total: Int,
    val userId: String,
    var status: OrderStatus
) {
    val totalCount: Int get() = items.sumOf { it.quantity }
}