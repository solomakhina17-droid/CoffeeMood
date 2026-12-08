package com.example.coffeemood.data

import io.github.jan.supabase.postgrest.from

// Загружает всё меню из Supabase и раскладывает по хранилищам
object MenuRepository {

    var isLoaded: Boolean = false
        private set

    // Бросает исключение, если нет интернета или база ответила ошибкой
    suspend fun load() {
        val db = SupabaseProvider.client

        val productDtos = db.from("products").select().decodeList<ProductDto>()
        val sizeDtos = db.from("sizes").select().decodeList<SizeDto>()
        val productSizeDtos = db.from("product_sizes").select().decodeList<ProductSizeDto>()
        val milkDtos = db.from("milk_types").select().decodeList<MilkDto>()
        val productMilkDtos = db.from("product_milk").select().decodeList<ProductMilkDto>()
        val shopDtos = db.from("coffee_shops").select {
            filter { eq("is_active", true) }
        }.decodeList<ShopDto>()
        val promoDtos = db.from("promotions").select {
            filter { eq("is_active", true) }
        }.decodeList<PromoDto>()

        // Размеры каждого товара
        val sizeById = sizeDtos.associateBy { it.id }
        val sizesByProduct = productSizeDtos
            .groupBy({ it.productId }, { it.sizeId })
            .mapValues { (_, ids) ->
                ids.mapNotNull { sizeById[it] }
                    .sortedBy { it.id }
                    .map { Size(it.id, it.name, it.extraPrice) }
            }

        // Молоко каждого товара
        val milkById = milkDtos.associateBy { it.id }
        val milksByProduct = productMilkDtos
            .groupBy({ it.productId }, { it.milkId })
            .mapValues { (_, ids) ->
                ids.mapNotNull { milkById[it] }
                    .sortedBy { it.id }
                    .map { Milk(it.id, it.name, it.extraPrice) }
            }

        val products = productDtos.sortedBy { it.id }.map {
            Product(
                id = it.id,
                categoryId = it.categoryId,
                name = it.name,
                description = it.description ?: "",
                imageName = it.image ?: "",
                basePrice = it.basePrice,
                hasSizes = !sizesByProduct[it.id].isNullOrEmpty()
            )
        }

        val promos = promoDtos.map {
            Promo(
                id = it.id,
                code = it.code,
                discountPercent = it.discountPercent,
                title = it.title,
                description = it.description ?: "",
                imageName = it.image ?: ""
            )
        }

        ProductRepository.setAll(products)
        OptionsRepository.setAll(sizesByProduct, milksByProduct)
        ShopRepository.setAll(shopDtos)
        PromoRepository.setAll(promos)
        isLoaded = true
    }
}