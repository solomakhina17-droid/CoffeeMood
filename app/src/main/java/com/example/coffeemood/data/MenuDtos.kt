package com.example.coffeemood.data

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ProductDto(
    val id: Int,
    @SerialName("category_id") val categoryId: Int,
    val name: String,
    val description: String? = null,
    val image: String? = null,
    @SerialName("base_price") val basePrice: Int
)

@Serializable
data class SizeDto(
    val id: Int,
    val name: String,
    @SerialName("extra_price") val extraPrice: Int
)

@Serializable
data class ProductSizeDto(
    @SerialName("product_id") val productId: Int,
    @SerialName("size_id") val sizeId: Int
)

@Serializable
data class MilkDto(
    val id: Int,
    val name: String,
    @SerialName("extra_price") val extraPrice: Int
)

@Serializable
data class ProductMilkDto(
    @SerialName("product_id") val productId: Int,
    @SerialName("milk_id") val milkId: Int
)

@Serializable
data class ShopDto(
    val id: Int,
    val city: String,
    val address: String
)

@Serializable
data class PromoDto(
    val id: Int,
    val title: String,
    val description: String? = null,
    val image: String? = null,
    val code: String,
    @SerialName("discount_percent") val discountPercent: Int
)