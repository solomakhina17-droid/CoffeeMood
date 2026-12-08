package com.example.coffeemood.data

// Какие размеры и какое молоко доступны каждому товару
object OptionsRepository {

    private var sizesByProduct: Map<Int, List<Size>> = emptyMap()
    private var milksByProduct: Map<Int, List<Milk>> = emptyMap()

    fun setAll(sizes: Map<Int, List<Size>>, milks: Map<Int, List<Milk>>) {
        sizesByProduct = sizes
        milksByProduct = milks
    }

    fun getSizes(product: Product): List<Size> = sizesByProduct[product.id] ?: emptyList()

    fun getMilks(product: Product): List<Milk> = milksByProduct[product.id] ?: emptyList()

    fun findSize(id: Int): Size? = sizesByProduct.values.flatten().find { it.id == id }

    fun findMilk(id: Int): Milk? = milksByProduct.values.flatten().find { it.id == id }
}