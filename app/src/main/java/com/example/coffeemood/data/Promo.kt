package com.example.coffeemood.data

// Промокод и скидка в процентах
data class Promo(val code: String, val discountPercent: Int)

// Список промокодов.
object PromoRepository {

    private val promos = listOf(
        Promo("SWEET30", 30)
    )

    // Поиск по коду без учёта регистра (sweet30 тоже подойдёт)
    fun find(code: String): Promo? = promos.find { it.code.equals(code, ignoreCase = true) }
}