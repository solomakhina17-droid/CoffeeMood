package com.example.coffeemood.data

import androidx.annotation.StringRes

// Один товар меню
data class Product(
    val id: Int,
    val categoryId: Int,
    @StringRes val nameRes: Int,
    @StringRes val descriptionRes: Int,
    val imageName: String,
    val basePrice: Int,
    val hasSizes: Boolean       // есть ли выбор размера (у десертов нет)
)