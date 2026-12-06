package com.example.coffeemood.adapter

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView
import com.example.coffeemood.R
import com.example.coffeemood.data.Promo
import com.example.coffeemood.databinding.ItemPromoBinding

class PromoAdapter(
    private val promos: List<Promo>
) : RecyclerView.Adapter<PromoAdapter.PromoViewHolder>() {

    class PromoViewHolder(val binding: ItemPromoBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PromoViewHolder {
        val binding = ItemPromoBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return PromoViewHolder(binding)
    }

    override fun getItemCount(): Int = promos.size

    override fun onBindViewHolder(holder: PromoViewHolder, position: Int) {
        val promo = promos[position]
        val b = holder.binding
        val context = b.root.context

        b.tvPromoTitle.setText(promo.titleRes)
        b.tvPromoDescription.setText(promo.descriptionRes)
        b.tvPromoCode.text = promo.code
        // «-30%»
        b.tvPromoBadge.text = context.getString(R.string.promo_discount_format, promo.discountPercent)

        // Картинка ищется по имени файла
        val imageId = context.resources.getIdentifier(promo.imageName, "drawable", context.packageName)
        if (imageId != 0) {
            b.ivPromo.setImageResource(imageId)
        } else {
            b.ivPromo.setImageDrawable(null)
        }

        // Нажатие на плашку с кодом копирует промокод
        b.layoutPromoCode.setOnClickListener {
            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            clipboard.setPrimaryClip(ClipData.newPlainText("promo", promo.code))
            Toast.makeText(context, R.string.promo_copied, Toast.LENGTH_SHORT).show()
        }
    }
}