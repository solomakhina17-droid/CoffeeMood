package com.example.coffeemood.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.recyclerview.widget.RecyclerView
import com.example.coffeemood.OrderUi
import com.example.coffeemood.R
import com.example.coffeemood.data.Order
import com.example.coffeemood.data.OrderRepository
import com.example.coffeemood.databinding.ItemCurrentOrderBinding

// Карточки текущих заказов для карусели на главной
class CurrentOrdersAdapter(
    private var orders: List<Order>,
    private val onOrderClick: (Order) -> Unit
) : RecyclerView.Adapter<CurrentOrdersAdapter.OrderViewHolder>() {

    class OrderViewHolder(val binding: ItemCurrentOrderBinding) : RecyclerView.ViewHolder(binding.root)

    fun setOrders(newOrders: List<Order>) {
        orders = newOrders
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): OrderViewHolder {
        val binding = ItemCurrentOrderBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return OrderViewHolder(binding)
    }

    override fun getItemCount(): Int = orders.size

    override fun onBindViewHolder(holder: OrderViewHolder, position: Int) {
        val order = orders[position]
        val b = holder.binding
        val context = b.root.context
        val first = order.items.first()

        b.tvCurrentOrderName.text = first.product.name

        val options = if (order.items.size == 1) {
            OrderUi.optionsText(context, first)
        } else {
            context.getString(R.string.order_more_format, order.items.size - 1)
        }
        b.tvCurrentOrderOptions.text = options
        b.tvCurrentOrderOptions.isVisible = options.isNotEmpty()

        b.tvCurrentOrderPrice.text = context.getString(R.string.price_format, order.total)
        b.tvCurrentOrderQty.text = context.getString(R.string.order_quantity_format, order.totalCount)
        OrderUi.setProductImage(b.ivCurrentOrder, first.product)
        OrderUi.bindProgress(b.includeProgress, OrderRepository.statusOf(order))

        b.root.setOnClickListener { onOrderClick(order) }
    }
}