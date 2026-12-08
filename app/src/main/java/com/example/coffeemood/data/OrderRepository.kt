package com.example.coffeemood.data

import io.github.jan.supabase.postgrest.from
import java.time.OffsetDateTime

// Заказы текущего пользователя
object OrderRepository {

    private val db get() = SupabaseProvider.client

    // Заказы в памяти
    private val orders = mutableListOf<Order>()

    fun getAll(): List<Order> = orders.toList()

    fun getByNumber(number: Int): Order? = orders.find { it.number == number }

    fun statusOf(order: Order): OrderStatus = order.status

    // Последний заказ
    fun currentOrder(): Order? = orders.firstOrNull { it.status != OrderStatus.ISSUED }

    fun currentOrders(): List<Order> = orders.filter { it.status != OrderStatus.ISSUED }

    // Стирает заказы из памяти (при выходе из аккаунта)
    fun clearLocal() = orders.clear()

    // Загружает заказы текущего пользователя и обновляет статусы
    suspend fun refresh() {
        val userId = UserRepository.currentUserId
        if (userId == null) {
            orders.clear()
            return
        }

        val orderDtos = db.from("orders").select {
            filter { eq("user_id", userId) }
        }.decodeList<OrderDto>()
        // Позиции возвращаются только от своих заказов (защита RLS в базе)
        val itemsByOrder = db.from("order_items").select()
            .decodeList<OrderItemDto>()
            .groupBy { it.orderId }

        val updated = orderDtos.sortedByDescending { it.number }.mapNotNull { dto ->
            val existing = orders.find { it.number == dto.number }
            if (existing != null) {
                existing.status = statusFrom(dto.statusId)
                existing
            } else {
                buildOrder(dto, itemsByOrder[dto.id].orEmpty(), userId)
            }
        }
        orders.clear()
        orders.addAll(updated)
    }

    // Создаёт заказ из корзины
    suspend fun create(): Boolean {
        val userId = UserRepository.currentUserId ?: return false
        val cartItems = CartRepository.getItems().toList()
        if (cartItems.isEmpty()) return false
        val shopId = ShopRepository.ids.getOrNull(CartRepository.selectedShopIndex) ?: return false

        // 1. Сам заказ
        val created = db.from("orders").insert(
            NewOrderDto(
                userId = userId,
                shopId = shopId,
                promoId = CartRepository.appliedPromo?.id,
                total = CartRepository.total()
            )
        ) { select() }.decodeSingle<OrderDto>()

        // 2. Позиции заказа
        val rows = cartItems.map {
            NewOrderItemDto(
                orderId = created.id,
                productId = it.product.id,
                sizeId = it.size?.id,
                milkId = it.milk?.id,
                quantity = it.quantity,
                price = CartRepository.discountedPrice(it.product, it.unitPrice)
            )
        }
        db.from("order_items").insert(rows)

        refresh()
        return true
    }

    private fun buildOrder(dto: OrderDto, itemDtos: List<OrderItemDto>, userId: String): Order? {
        val items = itemDtos.mapNotNull { i ->
            val product = ProductRepository.getById(i.productId) ?: return@mapNotNull null
            OrderItem(
                product = product,
                size = i.sizeId?.let { OptionsRepository.findSize(it) },
                milk = i.milkId?.let { OptionsRepository.findMilk(it) },
                quantity = i.quantity,
                unitPrice = i.price
            )
        }
        if (items.isEmpty()) return null

        val shopIndex = ShopRepository.ids.indexOf(dto.shopId)
        return Order(
            number = dto.number,
            createdAt = OffsetDateTime.parse(dto.createdAt).toInstant().toEpochMilli(),
            shopAddress = if (shopIndex >= 0) ShopRepository.shops[shopIndex] else "",
            items = items,
            total = dto.total,
            userId = userId,
            status = statusFrom(dto.statusId)
        )
    }

    // Номера статусов
    private fun statusFrom(statusId: Int): OrderStatus = when (statusId) {
        1 -> OrderStatus.ACCEPTED
        2 -> OrderStatus.COOKING
        3 -> OrderStatus.READY
        else -> OrderStatus.ISSUED
    }
}