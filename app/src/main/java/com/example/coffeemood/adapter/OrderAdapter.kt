package com.example.coffeemood.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.coffeemood.OrderUi
import com.example.coffeemood.R
import com.example.coffeemood.data.Order
import com.example.coffeemood.data.OrderRepository
import com.example.coffeemood.databinding.ItemOrderBinding

class OrdersAdapter(
    private var orders: List<Order>,
    private val onOrderClick: (Order) -> Unit
) : RecyclerView.Adapter<OrdersAdapter.OrderViewHolder>() {

    class OrderViewHolder(val binding: ItemOrderBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): OrderViewHolder {
        val binding = ItemOrderBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return OrderViewHolder(binding)
    }

    override fun getItemCount(): Int = orders.size

    fun setOrders(newOrders: List<Order>) {
        orders = newOrders
        notifyDataSetChanged()
    }

    override fun onBindViewHolder(holder: OrderViewHolder, position: Int) {
        val order = orders[position]
        val b = holder.binding
        val context = b.root.context

        b.tvOrderNumber.text = context.getString(R.string.order_list_number_format, order.number)
        b.tvOrderDate.text = OrderUi.formatDate(order.createdAt)
        b.tvOrderItems.text = OrderUi.title(context, order)
        b.tvOrderTotal.text = context.getString(R.string.price_format, order.total)
        OrderUi.bindBadge(b.tvOrderStatus, OrderRepository.statusOf(order))
        OrderUi.setProductImage(b.ivOrder, order.items.first().product)

        b.root.setOnClickListener { onOrderClick(order) }
    }
}