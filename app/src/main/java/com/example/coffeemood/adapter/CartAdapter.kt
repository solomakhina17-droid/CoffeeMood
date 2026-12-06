package com.example.coffeemood.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.recyclerview.widget.RecyclerView
import com.example.coffeemood.R
import com.example.coffeemood.data.CartItem
import com.example.coffeemood.data.CartRepository
import com.example.coffeemood.databinding.ItemCartBinding

class CartAdapter(
    private val items: List<CartItem>,
    private val onChanged: () -> Unit
) : RecyclerView.Adapter<CartAdapter.CartViewHolder>() {

    class CartViewHolder(val binding: ItemCartBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CartViewHolder {
        val binding = ItemCartBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return CartViewHolder(binding)
    }

    override fun getItemCount(): Int = items.size

    override fun onBindViewHolder(holder: CartViewHolder, position: Int) {
        val item = items[position]
        val b = holder.binding
        val context = b.root.context

        b.tvCartItemName.setText(item.product.nameRes)

        // Строки «Размер: S» и название молока (у десертов их нет, тогда блок скрыт)
        val lines = mutableListOf<String>()
        item.size?.let { lines.add(context.getString(R.string.cart_size_format, it.name)) }
        item.milk?.let { lines.add(context.getString(it.nameRes)) }
        b.tvCartItemOptions.text = lines.joinToString("\n")
        b.tvCartItemOptions.isVisible = lines.isNotEmpty()

        // Цена позиции = цена одной штуки * количество
        b.tvCartItemPrice.text = context.getString(R.string.price_format, item.unitPrice * item.quantity)
        b.tvQuantity.text = item.quantity.toString()

        // Картинка ищется по имени файла
        val imageId = context.resources.getIdentifier(item.product.imageName, "drawable", context.packageName)
        if (imageId != 0) {
            b.ivCartItem.setImageResource(imageId)
        } else {
            b.ivCartItem.setImageDrawable(null)
        }

        b.btnPlus.setOnClickListener {
            CartRepository.changeQuantity(item, +1)
            onChanged()
        }
        b.btnMinus.setOnClickListener {
            CartRepository.changeQuantity(item, -1)
            onChanged()
        }
    }
}