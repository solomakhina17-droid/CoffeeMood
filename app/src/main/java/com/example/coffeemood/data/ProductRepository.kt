package com.example.coffeemood.data

import com.example.coffeemood.R

// Хранилище меню. Пока данные лежат прямо в коде,
// позже этот класс начнёт брать их из Supabase.
object ProductRepository {

    private val products = listOf(
        // Кофе (категория 1)
        Product(1, 1, R.string.menu_espresso_name, R.string.menu_espresso_desc, "product_espresso", 120, true),
        Product(2, 1, R.string.menu_americano_name, R.string.menu_americano_desc, "product_americano", 150, true),
        Product(3, 1, R.string.menu_cappuccino_name, R.string.menu_cappuccino_desc, "product_cappuccino", 200, true),
        Product(4, 1, R.string.menu_latte_name, R.string.menu_latte_desc, "product_latte", 210, true),
        Product(5, 1, R.string.menu_flat_white_name, R.string.menu_flat_white_desc, "product_flat_white", 230, true),
        Product(6, 1, R.string.menu_raf_name, R.string.menu_raf_desc, "product_raf", 260, true),

        // Чай (категория 2)
        Product(7, 2, R.string.menu_green_tea_name, R.string.menu_green_tea_desc, "product_green_tea", 150, true),
        Product(8, 2, R.string.menu_black_tea_name, R.string.menu_black_tea_desc, "product_black_tea", 150, true),
        Product(9, 2, R.string.menu_jasmine_tea_name, R.string.menu_jasmine_tea_desc, "product_jasmine_tea", 160, true),
        Product(10, 2, R.string.menu_sea_buckthorn_name, R.string.menu_sea_buckthorn_desc, "product_sea_buckthorn", 180, true),

        // Матча (категория 3)
        Product(11, 3, R.string.menu_matcha_latte_name, R.string.menu_matcha_latte_desc, "product_matcha_latte", 250, true),
        Product(12, 3, R.string.menu_matcha_pistachio_name, R.string.menu_matcha_pistachio_desc, "product_matcha_pistachio", 280, true),

        // Десерты (категория 4), размеров нет
        Product(13, 4, R.string.menu_cheesecake_name, R.string.menu_cheesecake_desc, "product_cheesecake", 260, false),
        Product(14, 4, R.string.menu_brownie_name, R.string.menu_brownie_desc, "product_brownie", 190, false),
        Product(15, 4, R.string.menu_croissant_name, R.string.menu_croissant_desc, "product_croissant", 150, false),
        Product(16, 4, R.string.menu_muffin_name, R.string.menu_muffin_desc, "product_muffin", 140, false)
    )

    // Все товары одной категории
    fun getByCategory(categoryId: Int): List<Product> =
        products.filter { it.categoryId == categoryId }

    // Один товар по номеру (понадобится на шаге 5)
    fun getById(id: Int): Product? =
        products.find { it.id == id }
}