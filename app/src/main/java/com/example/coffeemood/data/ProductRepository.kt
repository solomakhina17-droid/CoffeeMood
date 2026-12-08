package com.example.coffeemood.data

// Список товаров
object ProductRepository {

    private var products: List<Product> = emptyList()

    fun setAll(list: List<Product>) {
        products = list
    }

    // Все товары одной категории
    fun getByCategory(categoryId: Int): List<Product> =
        products.filter { it.categoryId == categoryId }

    fun getById(id: Int): Product? = products.find { it.id == id }
    fun getAll(): List<Product> = products
}