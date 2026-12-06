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

        // Цена: «от 250 ₽» у напитков, просто «260 ₽» у десертов
        val priceFormat = if (product.hasSizes) R.string.price_from_format else R.string.price_format
        b.tvProductPrice.text = context.getString(priceFormat, product.basePrice)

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

    // Если количество 0: видна кнопка «+» и цена крупнее (16).
    // Если больше 0: виден счётчик «- 1 +» и цена мельче (13).
    private fun showQuantity(holder: ProductViewHolder, quantity: Int) {
        val b = holder.binding
        b.btnAdd.isVisible = quantity == 0
        b.layoutStepper.isVisible = quantity > 0
        b.tvQuantity.text = quantity.toString()
        b.tvProductPrice.textSize = if (quantity == 0) 16f else 13f
    }
}