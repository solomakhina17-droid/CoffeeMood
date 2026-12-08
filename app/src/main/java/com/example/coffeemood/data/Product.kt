package com.example.coffeemood.data

import androidx.annotation.StringRes

// Один товар меню
data class Product(
    val id: Int,
    val categoryId: Int,
    val name: String,
    val description: String,
    val imageName: String,
    val basePrice: Int,
    val hasSizes: Boolean    // есть ли у товара размеры (у десертов нет)
)