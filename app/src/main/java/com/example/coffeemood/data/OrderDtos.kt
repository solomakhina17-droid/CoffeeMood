package com.example.coffeemood.data

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// Заказ, прочитанный из таблицы orders
@Serializable
data class OrderDto(
    val id: Int,
    val number: Int,
    @SerialName("user_id") val userId: String,
    @SerialName("shop_id") val shopId: Int? = null,
    @SerialName("promo_id") val promoId: Int? = null,
    @SerialName("status_id") val statusId: Int,
    val total: Int,
    @SerialName("created_at") val createdAt: String
)

// Позиция заказа, прочитанная из таблицы order_items
@Serializable
data class OrderItemDto(
    val id: Int,
    @SerialName("order_id") val orderId: Int,
    @SerialName("product_id") val productId: Int,
    @SerialName("size_id") val sizeId: Int? = null,
    @SerialName("milk_id") val milkId: Int? = null,
    val quantity: Int,
    val price: Int
)

// Новый заказ (номер, статус и время база проставит сама)
@Serializable
data class NewOrderDto(
    @SerialName("user_id") val userId: String,
    @SerialName("shop_id") val shopId: Int,
    @SerialName("promo_id") val promoId: Int? = null,
    val total: Int
)

// Новая позиция заказа
@Serializable
data class NewOrderItemDto(
    @SerialName("order_id") val orderId: Int,
    @SerialName("product_id") val productId: Int,
    @SerialName("size_id") val sizeId: Int? = null,
    @SerialName("milk_id") val milkId: Int? = null,
    val quantity: Int,
    val price: Int
)