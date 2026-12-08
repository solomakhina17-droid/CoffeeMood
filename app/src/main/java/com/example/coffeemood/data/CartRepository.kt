package com.example.coffeemood.data

import android.content.Context
import android.content.SharedPreferences
import kotlinx.serialization.Serializable
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

@Serializable
private data class SavedItem(
    val productId: Int,
    val sizeId: Int? = null,
    val milkId: Int? = null,
    val quantity: Int
)

@Serializable
private data class SavedCart(
    val items: List<SavedItem> = emptyList(),
    val shopIndex: Int = 0,
    val promoCode: String? = null
)

object CartRepository {

    private const val DESSERT_CATEGORY = 4
    private const val PREFS = "cart"
    private const val KEY = "cart_json"

    private val json = Json { ignoreUnknownKeys = true }
    private var prefs: SharedPreferences? = null

    private val items = mutableListOf<CartItem>()

    private val lastOptions = mutableMapOf<Int, Pair<Size?, Milk?>>()

    var appliedPromo: Promo? = null
        private set

    var selectedShopIndex = 0
        set(value) {
            field = value
            save()
        }

    fun init(context: Context) {
        prefs = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
    }

    fun restore() {
        val text = prefs?.getString(KEY, null) ?: return
        val saved = try {
            json.decodeFromString<SavedCart>(text)
        } catch (e: Exception) {
            return
        }

        items.clear()
        for (s in saved.items) {
            val product = ProductRepository.getById(s.productId) ?: continue
            items.add(
                CartItem(
                    product,
                    s.sizeId?.let { OptionsRepository.findSize(it) },
                    s.milkId?.let { OptionsRepository.findMilk(it) },
                    s.quantity
                )
            )
        }
        appliedPromo = saved.promoCode?.let { PromoRepository.find(it) }
        selectedShopIndex = saved.shopIndex.coerceIn(0, (ShopRepository.shops.size - 1).coerceAtLeast(0))
    }

    // Записывает корзину в память телефона
    private fun save() {
        val saved = SavedCart(
            items = items.map { SavedItem(it.product.id, it.size?.id, it.milk?.id, it.quantity) },
            shopIndex = selectedShopIndex,
            promoCode = appliedPromo?.code
        )
        prefs?.edit()?.putString(KEY, json.encodeToString(saved))?.apply()
    }

    fun getItems(): List<CartItem> = items

    fun add(product: Product, size: Size?, milk: Milk?) {
        lastOptions[product.id] = size to milk
        val existing = items.find {
            it.product.id == product.id && it.size?.id == size?.id && it.milk?.id == milk?.id
        }
        if (existing != null) {
            existing.quantity++
        } else {
            items.add(CartItem(product, size, milk, 1))
        }
        save()
    }

    fun addDefault(product: Product) {
        add(
            product,
            OptionsRepository.getSizes(product).firstOrNull(),
            OptionsRepository.getMilks(product).firstOrNull()
        )
    }

    fun addLast(product: Product) {
        val last = lastOptions[product.id]
        if (last != null) add(product, last.first, last.second) else addDefault(product)
    }

    fun changeQuantity(item: CartItem, delta: Int) {
        item.quantity += delta
        if (item.quantity <= 0) items.remove(item)
        save()
    }

    fun decrementProduct(productId: Int) {
        val last = lastOptions[productId]
        val item = items.find {
            it.product.id == productId && it.size?.id == last?.first?.id && it.milk?.id == last?.second?.id
        } ?: items.find { it.product.id == productId } ?: return
        changeQuantity(item, -1)
    }

    fun quantityOf(productId: Int): Int =
        items.filter { it.product.id == productId }.sumOf { it.quantity }

    fun totalCount(): Int = items.sumOf { it.quantity }

    fun subtotal(): Int = items.sumOf { it.unitPrice * it.quantity }

    fun applyPromo(code: String): Boolean {
        val promo = PromoRepository.find(code) ?: return false
        appliedPromo = promo
        save()
        return true
    }

    private fun hasLargeDrink(): Boolean =
        items.any { it.product.categoryId != DESSERT_CATEGORY && it.size?.name == "L" }

    fun discountPercentFor(product: Product): Int {
        val promo = appliedPromo ?: return 0
        if (product.categoryId != DESSERT_CATEGORY) return 0
        return if (hasLargeDrink()) promo.discountPercent else 0
    }

    fun discountedPrice(product: Product, price: Int): Int =
        price - price * discountPercentFor(product) / 100

    fun discount(): Int = items.sumOf {
        (it.unitPrice - discountedPrice(it.product, it.unitPrice)) * it.quantity
    }

    fun total(): Int = subtotal() - discount()

    fun clear() {
        items.clear()
        appliedPromo = null
        save()
    }
}