package com.example.coffeemood

import android.net.Uri
import android.widget.ImageView
import com.bumptech.glide.Glide
import android.content.Context
import com.example.coffeemood.data.ProductRepository

// Показывает картинку из Supabase Storage по имени файла
object ImageLoader {

    private const val BUCKET = "images"

    fun url(fileName: String): String =
        BuildConfig.SUPABASE_URL.trimEnd('/') +
                "/storage/v1/object/public/$BUCKET/" + Uri.encode(fileName)

    fun load(view: ImageView, fileName: String?) {
        if (fileName.isNullOrBlank()) {
            view.setImageDrawable(null)
            return
        }
        Glide.with(view).load(url(fileName)).centerCrop().into(view)
    }

    // Скачивает все картинки меню заранее (фоном)
    fun preloadMenu(context: Context) {
        val appContext = context.applicationContext
        for (product in ProductRepository.getAll()) {
            if (product.imageName.isNotBlank()) {
                Glide.with(appContext).load(url(product.imageName)).preload()
            }
        }
    }
}