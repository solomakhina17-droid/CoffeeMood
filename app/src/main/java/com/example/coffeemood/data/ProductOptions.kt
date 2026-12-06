package com.example.coffeemood.data

import androidx.annotation.StringRes

// Размер напитка
data class Size(val id: Int, val name: String, val extraPrice: Int)

// Вариант молока
data class Milk(val id: Int, @StringRes val nameRes: Int, val extraPrice: Int)