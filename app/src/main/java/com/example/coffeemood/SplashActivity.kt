package com.example.coffeemood

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import androidx.lifecycle.lifecycleScope
import com.example.coffeemood.data.CartRepository
import com.example.coffeemood.data.MenuRepository
import com.example.coffeemood.data.SupabaseProvider
import com.example.coffeemood.data.UserRepository
import com.example.coffeemood.databinding.ActivitySplashBinding
import io.github.jan.supabase.auth.auth
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

// Заставка
class SplashActivity : AppCompatActivity() {

    private var _binding: ActivitySplashBinding? = null
    private val binding get() = _binding!!

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        _binding = ActivitySplashBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnSplashRetry.setOnClickListener { startLoading() }
        startLoading()
    }

    private fun startLoading() {
        binding.groupError.isVisible = false
        binding.progressSplash.isVisible = true

        lifecycleScope.launch {
            try {
                SupabaseProvider.client.auth.awaitInitialization()
                MenuRepository.load()
                ImageLoader.preloadMenu(applicationContext)

                val loggedIn = UserRepository.restoreSession()

                CartRepository.init(applicationContext)
                CartRepository.restore()

                val next = if (loggedIn) MainActivity::class.java else AuthActivity::class.java
                startActivity(Intent(this@SplashActivity, next))
                finish()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("Splash", "Не удалось загрузить данные", e)
                val b = _binding ?: return@launch
                b.progressSplash.isVisible = false
                b.groupError.isVisible = true
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        _binding = null
    }

    companion object {
        fun open(context: Context) {
            val intent = Intent(context, SplashActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            context.startActivity(intent)
        }
    }
}