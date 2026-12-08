package com.example.coffeemood

import android.os.Bundle
import android.view.View
import androidx.activity.addCallback
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import com.example.coffeemood.data.MenuRepository
import com.example.coffeemood.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private var _binding: ActivityMainBinding? = null
    private val binding get() = _binding!!

    private var keyboardWatcher: KeyboardWatcher? = null

    private var currentTab = TAB_HOME
    private val visitedTabs = mutableSetOf<String>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Если меню не загружено, идём на заставку
        if (!MenuRepository.isLoaded) {
            SplashActivity.open(this)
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

        if (savedInstanceState == null) {
            visitedTabs.add(TAB_HOME)
            supportFragmentManager.beginTransaction()
                .setReorderingAllowed(true)
                .replace(R.id.fragmentContainer, createRoot(TAB_HOME))
                .addToBackStack(TAB_HOME)
                .commit()
        } else {
            currentTab = savedInstanceState.getString(KEY_TAB) ?: TAB_HOME
            visitedTabs.addAll(savedInstanceState.getStringArrayList(KEY_VISITED).orEmpty())
        }
        selectNav(currentTab)

        binding.navHome.setOnClickListener { openTab(TAB_HOME) }
        binding.navPromo.setOnClickListener { openTab(TAB_PROMO) }
        binding.navCart.setOnClickListener { openTab(TAB_CART) }
        binding.navProfile.setOnClickListener { openTab(TAB_PROFILE) }

        onBackPressedDispatcher.addCallback(this) {
            if (supportFragmentManager.backStackEntryCount > 1) {
                supportFragmentManager.popBackStack()
            } else {
                finish()
            }
        }
    }

    // Переключает вкладку
    private fun openTab(tab: String) {
        if (tab == currentTab) {
            // Повторное нажатие: возвращаем вкладку на первый экран
            supportFragmentManager.popBackStack(tab, 0)
            return
        }

        supportFragmentManager.saveBackStack(currentTab)
        if (tab in visitedTabs) {
            supportFragmentManager.restoreBackStack(tab)
        } else {
            visitedTabs.add(tab)
            supportFragmentManager.beginTransaction()
                .setReorderingAllowed(true)
                .replace(R.id.fragmentContainer, createRoot(tab))
                .addToBackStack(tab)
                .commit()
        }
        currentTab = tab
        selectNav(tab)
    }

    // Открывает вкладку «Корзина»
    fun openCartTab() {
        openTab(TAB_CART)
    }

    private fun createRoot(tab: String): Fragment = when (tab) {
        TAB_PROMO -> PromoFragment()
        TAB_CART -> CartFragment()
        TAB_PROFILE -> ProfileFragment()
        else -> HomeFragment()
    }

    private fun selectNav(tab: String) {
        binding.navHome.isSelected = tab == TAB_HOME
        binding.navPromo.isSelected = tab == TAB_PROMO
        binding.navCart.isSelected = tab == TAB_CART
        binding.navProfile.isSelected = tab == TAB_PROFILE
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putString(KEY_TAB, currentTab)
        outState.putStringArrayList(KEY_VISITED, ArrayList(visitedTabs))
    }

    override fun onDestroy() {
        super.onDestroy()
        keyboardWatcher?.stop()
        _binding = null
    }

    companion object {
        private const val TAB_HOME = "home"
        private const val TAB_PROMO = "promo"
        private const val TAB_CART = "cart"
        private const val TAB_PROFILE = "profile"
        private const val KEY_TAB = "tab"
        private const val KEY_VISITED = "visited_tabs"
    }
}