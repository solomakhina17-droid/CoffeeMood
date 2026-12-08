package com.example.coffeemood

import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import com.example.coffeemood.databinding.ActivityMainBinding
import androidx.fragment.app.FragmentManager
import com.example.coffeemood.data.MenuRepository

class MainActivity : AppCompatActivity() {

    private var _binding: ActivityMainBinding? = null
    private val binding get() = _binding!!
    private var keyboardWatcher: KeyboardWatcher? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Если меню не загружено (например, система перезапустила приложение), идём на вход
        if (!MenuRepository.isLoaded) {
            AuthActivity.open(this)
            finish()
            return
        }
        _binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        // Пока открыта клавиатура, нижняя панель скрыта
        keyboardWatcher = KeyboardWatcher(binding.root) { isOpen ->
            binding.bottomNav.isVisible = !isOpen
        }
        keyboardWatcher?.start()

        // Нажатия на вкладки нижней панели
        binding.navHome.setOnClickListener { openTab(binding.navHome, HomeFragment()) }
        binding.navPromo.setOnClickListener { openTab(binding.navPromo, PromoFragment()) }
        binding.navCart.setOnClickListener { openTab(binding.navCart, CartFragment()) }
        binding.navProfile.setOnClickListener { openTab(binding.navProfile, ProfileFragment()) }

        // При первом запуске открываем «Главную»
        if (savedInstanceState == null) {
            openTab(binding.navHome, HomeFragment())
        }
    }

    // Подсвечивает выбранную вкладку и показывает нужный экран
    private fun openTab(selectedTab: View, fragment: Fragment) {
        val tabs = listOf(binding.navHome, binding.navPromo, binding.navCart, binding.navProfile)
        tabs.forEach { it.isSelected = false }
        selectedTab.isSelected = true

        // Сбрасываем экраны, открытые поверх вкладки (например, список товаров)
        supportFragmentManager.popBackStack(null, FragmentManager.POP_BACK_STACK_INCLUSIVE)

        supportFragmentManager.beginTransaction()
            .replace(R.id.fragmentContainer, fragment)
            .commit()
    }

    // Открывает вкладку «Корзина»
    fun openCartTab() {
        openTab(binding.navCart, CartFragment())
    }

    override fun onDestroy() {
        super.onDestroy()
        keyboardWatcher?.stop()
        _binding = null
    }
}