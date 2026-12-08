package com.example.coffeemood.data

// Кофейни для самовывоза
object ShopRepository {

    // Адреса для показа на экране
    var shops: List<String> = emptyList()
        private set

    var ids: List<Int> = emptyList()
        private set

    fun setAll(list: List<ShopDto>) {
        val sorted = list.sortedBy { it.id }
        shops = sorted.map { "${it.city}, ${it.address}" }
        ids = sorted.map { it.id }
    }
}