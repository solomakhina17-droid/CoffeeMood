package com.example.coffeemood.data

data class CartItem(
    val product: Product,
    val size: Size?,
    val milk: Milk?,
    var quantity: Int
) {
    // Цена одной штуки: базовая цена + доплата за размер + доплата за молоко
    val unitPrice: Int
        get() = product.basePrice + (size?.extraPrice ?: 0) + (milk?.extraPrice ?: 0)
}