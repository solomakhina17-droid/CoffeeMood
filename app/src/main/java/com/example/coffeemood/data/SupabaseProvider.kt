package com.example.coffeemood.data

import com.example.coffeemood.BuildConfig
import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.postgrest.Postgrest

// Единый клиент Supabase для всего приложения
object SupabaseProvider {

    val client = createSupabaseClient(
        supabaseUrl = BuildConfig.SUPABASE_URL,
        supabaseKey = BuildConfig.SUPABASE_KEY
    ) {
        install(Postgrest)  // чтение и запись таблиц
        install(Auth)       // вход, регистрация, сброс пароля
    }
}