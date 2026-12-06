package com.example.coffeemood.data

object CartRepository {

    private val items = mutableListOf<CartItem>()

    fun getItems(): List<CartItem> = items

    // Если такой же товар с тем же размером и молоком уже есть, увеличиваем количество
    fun add(product: Product, size: Size?, milk: Milk?) {
        val existing = items.find {
            it.product.id == product.id && it.size?.id == size?.id && it.milk?.id == milk?.id
        }
        if (existing != null) {
            existing.quantity++
        } else {
            items.add(CartItem(product, size, milk, 1))
        }
    }

    fun totalCount(): Int = items.sumOf { it.quantity }

    fun clear() = items.clear()
}