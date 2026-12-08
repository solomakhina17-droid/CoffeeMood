package com.example.coffeemood.data

// Акция с промокодом
data class Promo(
    val id: Int,
    val code: String,
    val discountPercent: Int,
    val title: String,
    val description: String,
    val imageName: String
)

object PromoRepository {

    private var promos: List<Promo> = emptyList()

    fun setAll(list: List<Promo>) {
        promos = list
    }

    fun getAll(): List<Promo> = promos

    // Поиск по коду без учёта регистра (sweet30 тоже подойдёт)
    fun find(code: String): Promo? = promos.find { it.code.equals(code, ignoreCase = true) }
}