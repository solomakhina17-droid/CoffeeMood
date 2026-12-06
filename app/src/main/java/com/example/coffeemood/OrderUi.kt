package com.example.coffeemood

import android.content.Context
import android.widget.ImageView
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.core.content.res.ResourcesCompat
import com.example.coffeemood.data.Order
import com.example.coffeemood.data.OrderItem
import com.example.coffeemood.data.OrderStatus
import com.example.coffeemood.data.Product
import com.example.coffeemood.databinding.ViewOrderProgressBinding
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object OrderUi {

    private val dateFormat = SimpleDateFormat("d MMMM, HH:mm", Locale("ru"))

    fun formatDate(time: Long): String = dateFormat.format(Date(time))

    // Строки «Размер: S» и название молока для позиции заказа
    fun optionsText(context: Context, item: OrderItem): String {
        val lines = mutableListOf<String>()
        item.size?.let { lines.add(context.getString(R.string.cart_size_format, it.name)) }
        item.milk?.let { lines.add(context.getString(it.nameRes)) }
        return lines.joinToString("\n")
    }

    // Название заказа
    fun title(context: Context, order: Order): String {
        val name = context.getString(order.items.first().product.nameRes)
        return if (order.items.size > 1) {
            name + " " + context.getString(R.string.order_more_format, order.items.size - 1)
        } else {
            name
        }
    }

    // Картинка товара по имени файла
    fun setProductImage(imageView: ImageView, product: Product) {
        val context = imageView.context
        val id = context.resources.getIdentifier(product.imageName, "drawable", context.packageName)
        if (id != 0) imageView.setImageResource(id) else imageView.setImageDrawable(null)
    }

    // Цветная плашка статуса в списке заказов
    fun bindBadge(badge: TextView, status: OrderStatus) {
        val context = badge.context
        badge.setText(status.nameRes)
        when (status) {
            OrderStatus.ACCEPTED, OrderStatus.COOKING -> {
                badge.setBackgroundResource(R.drawable.bg_status_cooking)
                badge.setTextColor(ContextCompat.getColor(context, R.color.status_cooking_text))
            }
            OrderStatus.READY -> {
                badge.setBackgroundResource(R.drawable.bg_badge_discount)
                badge.setTextColor(ContextCompat.getColor(context, R.color.badge_green_text))
            }
            OrderStatus.ISSUED -> {
                badge.setBackgroundResource(R.drawable.bg_status_issued)
                badge.setTextColor(ContextCompat.getColor(context, R.color.primary))
            }
        }
    }

    fun bindProgress(p: ViewOrderProgressBinding, status: OrderStatus) {
        val context = p.root.context

        val current = when (status) {
            OrderStatus.ACCEPTED -> 0
            OrderStatus.COOKING -> 1
            else -> 3
        }

        val dots = listOf(p.dot1, p.dot2, p.dot3)
        val labels = listOf(p.tvStep1, p.tvStep2, p.tvStep3)
        val regular = ResourcesCompat.getFont(context, R.font.inter_regular)
        val strong = ResourcesCompat.getFont(context, R.font.inter_semibold)
        val pad = (6 * context.resources.displayMetrics.density).toInt()

        for (i in 0..2) {
            val dot = dots[i]
            val label = labels[i]
            when {
                i < current -> { // шаг выполнен
                    dot.setBackgroundResource(R.drawable.bg_dot_done)
                    dot.setImageResource(R.drawable.ic_check)
                    dot.setPadding(pad, pad, pad, pad)
                    label.typeface = regular
                    label.setTextColor(ContextCompat.getColor(context, R.color.primary))
                }
                i == current -> { // идёт сейчас
                    dot.setBackgroundResource(R.drawable.bg_dot_active)
                    dot.setImageDrawable(null)
                    dot.setPadding(0, 0, 0, 0)
                    label.typeface = strong
                    label.setTextColor(ContextCompat.getColor(context, R.color.primary))
                }
                else -> { // ещё впереди
                    dot.setBackgroundResource(R.drawable.bg_dot_inactive)
                    dot.setImageDrawable(null)
                    dot.setPadding(0, 0, 0, 0)
                    label.typeface = regular
                    label.setTextColor(ContextCompat.getColor(context, R.color.accent_soft))
                }
            }
        }

        p.line1.setBackgroundColor(
            ContextCompat.getColor(context, if (current >= 1) R.color.primary else R.color.accent_soft)
        )
        p.line2.setBackgroundColor(
            ContextCompat.getColor(context, if (current >= 2) R.color.primary else R.color.accent_soft)
        )
    }
}