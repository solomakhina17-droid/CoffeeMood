package com.example.coffeemood.data

import com.example.coffeemood.R

object OptionsRepository {

    // Размеры и доплата к цене
    private val xs = Size(1, "XS", 0)
    private val s = Size(2, "S", 0)
    private val m = Size(3, "M", 40)
    private val l = Size(4, "L", 80)

    // Молоко и доплата к цене
    private val classicMilk = Milk(1, R.string.menu_milk_classic, 0)
    private val lactoseFreeMilk = Milk(2, R.string.menu_milk_lactose_free, 40)

    private val milkProductIds = setOf(3, 4, 5, 6, 11, 12)

    fun getSizes(product: Product): List<Size> = when {
        !product.hasSizes -> emptyList()     // десерты
        product.id == 1 -> listOf(xs)        // эспрессо: только XS
        product.id == 5 -> listOf(s, m)      // флэт уайт: S и M
        else -> listOf(s, m, l)
    }

    fun getMilks(product: Product): List<Milk> =
        if (product.id in milkProductIds) listOf(classicMilk, lactoseFreeMilk) else emptyList()
}