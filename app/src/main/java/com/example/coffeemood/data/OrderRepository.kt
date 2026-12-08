package com.example.coffeemood.data

// Хранилище заказов
object OrderRepository {

    // Для демонстрации статус меняется сам
    const val STEP_SECONDS = 60L

    private val orders = mutableListOf<Order>() // новые заказы сверху
    private var nextNumber = 1045


    // Заказы только текущего пользователя
    fun getAll(): List<Order> = orders.filter { it.userId == UserRepository.currentUserId }

    fun getByNumber(number: Int): Order? = orders.find { it.number == number }

    // Создаёт заказ из текущей корзины
    fun create(): Order? {
        val userId = UserRepository.currentUserId ?: return null
        val cartItems = CartRepository.getItems()
        if (cartItems.isEmpty()) return null

        val items = cartItems.map {
            OrderItem(
                it.product,
                it.size,
                it.milk,
                it.quantity,
                CartRepository.discountedPrice(it.product, it.unitPrice)
            )
        }
        val order = Order(
            nextNumber++,
            System.currentTimeMillis(),
            ShopRepository.shops[CartRepository.selectedShopIndex],
            items,
            CartRepository.total(),
            userId
        )
        orders.add(0, order)
        return order
    }

    // Статус считается по времени, прошедшему с оформления
    fun statusOf(order: Order): OrderStatus {
        val seconds = (System.currentTimeMillis() - order.createdAt) / 1000
        return when {
            seconds < STEP_SECONDS -> OrderStatus.ACCEPTED
            seconds < STEP_SECONDS * 2 -> OrderStatus.COOKING
            seconds < STEP_SECONDS * 3 -> OrderStatus.READY
            else -> OrderStatus.ISSUED
        }
    }

    // Последний заказ текущего пользователя, который ещё не выдан
    fun currentOrder(): Order? = getAll().firstOrNull { statusOf(it) != OrderStatus.ISSUED }
}