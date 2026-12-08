package com.example.coffeemood.adapter

import android.graphics.Paint
import android.util.Log
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.recyclerview.widget.RecyclerView
import com.example.coffeemood.ImageLoader
import com.example.coffeemood.R
import com.example.coffeemood.data.CartRepository
import com.example.coffeemood.data.Product
import com.example.coffeemood.databinding.ItemProductBinding

class ProductAdapter(
    private var products: List<Product>,
    private val onAddClick: (Product) -> Unit,
    private val onProductClick: (Product) -> Unit
) : RecyclerView.Adapter<ProductAdapter.ProductViewHolder>() {

    // Номер категории, в которой идёт поиск
    private var baseCategoryId: Int? = null

    class ProductViewHolder(val binding: ItemProductBinding) : RecyclerView.ViewHolder(binding.root)

    // Подставляет новый список (после поиска или сортировки)
    fun setProducts(newProducts: List<Product>, baseCategoryId: Int?) {
        products = newProducts
        this.baseCategoryId = baseCategoryId
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ProductViewHolder {
        val binding = ItemProductBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ProductViewHolder(binding)
    }

    override fun getItemCount(): Int = products.size

    override fun onBindViewHolder(holder: ProductViewHolder, position: Int) {
        val product = products[position]
        val b = holder.binding
        val context = b.root.context

        b.tvProductName.text = product.name

        val foreign = baseCategoryId != null && product.categoryId != baseCategoryId
        val categoryRes = categoryNameRes(product.categoryId)
        b.tvProductCategory.isVisible = foreign && categoryRes != 0
        if (foreign && categoryRes != 0) {
            b.tvProductCategory.text = context.getString(
                R.string.search_in_category_format,
                context.getString(categoryRes)
            )
        }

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

        // Картинка из Storage
        ImageLoader.load(b.ivProduct, product.imageName)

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

    // Название категории по её номеру в базе
    private fun categoryNameRes(categoryId: Int): Int = when (categoryId) {
        1 -> R.string.category_coffee
        2 -> R.string.category_tea
        3 -> R.string.category_matcha
        4 -> R.string.category_dessert
        else -> 0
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
        b.tvProductPrice.textSize = if (quantity == 0) 13f else 11f
    }
}