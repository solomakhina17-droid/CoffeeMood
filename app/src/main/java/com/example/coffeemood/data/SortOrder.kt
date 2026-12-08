package com.example.coffeemood.data

import androidx.annotation.StringRes
import com.example.coffeemood.R

// Варианты сортировки списка товаров
enum class SortOrder(@StringRes val labelRes: Int) {
    DEFAULT(R.string.sort_default),
    PRICE_ASC(R.string.sort_price_asc),
    PRICE_DESC(R.string.sort_price_desc),
    NAME(R.string.sort_name)
}