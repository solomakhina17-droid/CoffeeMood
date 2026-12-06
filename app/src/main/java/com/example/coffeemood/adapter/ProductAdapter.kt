package com.example.coffeemood.adapter

import android.util.Log
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.recyclerview.widget.RecyclerView
import com.example.coffeemood.R
import com.example.coffeemood.data.CartRepository
import com.example.coffeemood.data.Product
import com.example.coffeemood.databinding.ItemProductBinding
import android.graphics.Paint

class ProductAdapter(
    private val products: List<Product>,
    private val onAddClick: (Product) -> Unit,
    private val onProductClick: (Product) -> Unit
) : RecyclerView.Adapter<ProductAdapter.ProductViewHolder>() {

    class ProductViewHolder(val binding: ItemProductBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ProductViewHolder {
        val binding = ItemProductBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ProductViewHolder(binding)
    }

    override fun getItemCount(): Int = products.size

    override fun onBindViewHolder(holder: ProductViewHolder, position: Int) {
        val product = products[position]
        val b = holder.binding
        val context = b.root.context

        b.tvProductName.setText(product.nameRes)

        // Цена
        val nowPrice = CartRepository.discountedPrice(product, product.basePrice)
        val priceFormat = if (product.hasSizes) R.string.price_from_format else R.string.price_format
        b.tvProductPrice.text = context.getString(priceFormat, nowPrice)

        val hasDiscount = nowPrice != product.basePrice
        b.tvProductOldPrice.isVisible = hasDiscount
        if (hasDiscount) {
            b.tvProductOldPrice.text = context.getString(R.string.price_format, product.basePrice)
            b.tvProductOldPrice.paintFlags =
                b.tvProductOldPrice.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
        }

        // Картинка ищется по имени файла
        val imageId = context.resources.getIdentifier(product.imageName, "drawable", context.packageName)
        if (imageId != 0) {
            b.ivProduct.setImageResource(imageId)
        } else {
            b.ivProduct.setImageDrawable(null)
        }

        // Количество берём из корзины
        showQuantity(holder, CartRepository.quantityOf(product.id))

        // Нажатие на любое место карточки открывает карточку товара
        b.root.setOnClickListener {
            Log.d("Click", "Нажали на товар: ${product.id}")
            onProductClick(product)
        }

        // Кнопки «+» и «-»
        b.btnAdd.setOnClickListener { onAddClick(product) }
        b.btnPlus.setOnClickListener { changeQuantity(holder, product, +1) }
        b.btnMinus.setOnClickListener { changeQuantity(holder, product, -1) }
    }

    private fun changeQuantity(holder: ProductViewHolder, product: Product, delta: Int) {
        if (delta > 0) {
            CartRepository.addLast(product)
        } else {
            CartRepository.decrementProduct(product.id)
        }
        showQuantity(holder, CartRepository.quantityOf(product.id))
    }

    private fun showQuantity(holder: ProductViewHolder, quantity: Int) {
        val b = holder.binding
        b.btnAdd.isVisible = quantity == 0
        b.layoutStepper.isVisible = quantity > 0
        b.tvQuantity.text = quantity.toString()
        b.tvProductPrice.textSize = if (quantity == 0) 16f else 13f
    }
}