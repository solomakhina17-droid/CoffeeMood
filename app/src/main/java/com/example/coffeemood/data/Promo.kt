package com.example.coffeemood.data

import androidx.annotation.StringRes
import com.example.coffeemood.R

// Акция с промокодом
data class Promo(
    val code: String,
    val discountPercent: Int,
    @StringRes val titleRes: Int,
    @StringRes val descriptionRes: Int,
    val imageName: String

)
// Список акций
object PromoRepository {

    private val promos = listOf(
        Promo(
            "SWEET30",
            30,
            R.string.promo_sweet_friday_title,
            R.string.promo_sweet_friday_desc,
            "promo_sweet_friday"
        )
    )

    fun getAll(): List<Promo> = promos

    // Поиск по коду без учёта регистра
    fun find(code: String): Promo? = promos.find { it.code.equals(code, ignoreCase = true) }
}