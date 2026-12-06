package com.example.coffeemood.data

// Корзина. Живёт в памяти, пока приложение открыто.
object CartRepository {

    private const val DESSERT_CATEGORY = 4

    private val items = mutableListOf<CartItem>()

    // Последний выбранный размер и молоко для каждого товара: номер товара -> (размер, молоко)
    private val lastOptions = mutableMapOf<Int, Pair<Size?, Milk?>>()

    // Применённый промокод (null, если не применяли)
    var appliedPromo: Promo? = null
        private set

    // Номер выбранной кофейни в списке ShopRepository.shops
    var selectedShopIndex = 0

    fun getItems(): List<CartItem> = items

    // Если такой же товар с тем же размером и молоком уже есть, увеличиваем количество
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
    }

    // Добавление с вариантами по умолчанию (первый размер, первое молоко)
    fun addDefault(product: Product) {
        add(
            product,
            OptionsRepository.getSizes(product).firstOrNull(),
            OptionsRepository.getMilks(product).firstOrNull()
        )
    }

    // Добавление ещё одной штуки с тем же выбором, что был в прошлый раз
    fun addLast(product: Product) {
        val last = lastOptions[product.id]
        if (last != null) add(product, last.first, last.second) else addDefault(product)
    }

    // Изменить количество позиции. Если стало 0, позиция удаляется.
    fun changeQuantity(item: CartItem, delta: Int) {
        item.quantity += delta
        if (item.quantity <= 0) items.remove(item)
    }

    // Убавить одну штуку товара (для «−» в списке товаров): сначала ту позицию, что добавляли последней
    fun decrementProduct(productId: Int) {
        val last = lastOptions[productId]
        val item = items.find {
            it.product.id == productId && it.size?.id == last?.first?.id && it.milk?.id == last?.second?.id
        } ?: items.find { it.product.id == productId } ?: return
        changeQuantity(item, -1)
    }

    // Сколько штук товара в корзине (со всеми размерами)
    fun quantityOf(productId: Int): Int =
        items.filter { it.product.id == productId }.sumOf { it.quantity }

    fun totalCount(): Int = items.sumOf { it.quantity }

    fun subtotal(): Int = items.sumOf { it.unitPrice * it.quantity }

    // Возвращает true, если такой промокод существует
    fun applyPromo(code: String): Boolean {
        val promo = PromoRepository.find(code) ?: return false
        appliedPromo = promo
        return true
    }

    // Есть ли в корзине большой напиток (размер L): он нужен для скидки на десерт
    private fun hasLargeDrink(): Boolean =
        items.any { it.product.categoryId != DESSERT_CATEGORY && it.size?.name == "L" }

    // Процент скидки для товара (0, если промокод не применён или условие не выполнено)
    fun discountPercentFor(product: Product): Int {
        val promo = appliedPromo ?: return 0
        if (product.categoryId != DESSERT_CATEGORY) return 0
        return if (hasLargeDrink()) promo.discountPercent else 0
    }

    // Цена со скидкой (скидка есть только у десертов, когда условие выполнено)
    fun discountedPrice(product: Product, price: Int): Int =
        price - price * discountPercentFor(product) / 100

    // Общая сумма скидки по корзине
    fun discount(): Int = items.sumOf {
        (it.unitPrice - discountedPrice(it.product, it.unitPrice)) * it.quantity
    }

    // Итого к оплате
    fun total(): Int = subtotal() - discount()

    fun clear() {
        items.clear()
        appliedPromo = null
    }
}