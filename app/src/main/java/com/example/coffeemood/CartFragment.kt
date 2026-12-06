package com.example.coffeemood

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.coffeemood.adapter.CartAdapter
import com.example.coffeemood.data.CartRepository
import com.example.coffeemood.data.ShopRepository
import com.example.coffeemood.databinding.FragmentCartBinding
import android.content.Context
import android.view.inputmethod.InputMethodManager

class CartFragment : Fragment() {

    private var _binding: FragmentCartBinding? = null
    private val binding get() = _binding!!

    private lateinit var adapter: CartAdapter
    private var keyboardWatcher: KeyboardWatcher? = null
    private var keyboardOpen = false

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCartBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Список позиций корзины
        adapter = CartAdapter(CartRepository.getItems()) { refresh() }
        binding.rvCartItems.layoutManager = LinearLayoutManager(requireContext())
        binding.rvCartItems.adapter = adapter

        // Выбор кофейни, промокод, заказ
        showShop()
        // Когда в панели выбрана другая кофейня, обновляем адрес
        parentFragmentManager.setFragmentResultListener(
            ShopBottomSheet.RESULT_KEY,
            viewLifecycleOwner
        ) { _, _ -> showShop() }
        binding.layoutShopSelect.setOnClickListener { chooseShop() }
        binding.btnApplyPromo.setOnClickListener { applyPromo() }
        binding.btnOrder.setOnClickListener { placeOrder() }

        // Пока открыта клавиатура, блок «Итого» и кнопка «Заказать» скрыты
        keyboardWatcher = KeyboardWatcher(binding.root) { isOpen ->
            keyboardOpen = isOpen
            _binding?.layoutSummary?.isVisible = CartRepository.getItems().isNotEmpty() && !isOpen
        }
        keyboardWatcher?.start()

        refresh()
    }

    // Обновляет экран: пустая корзина или список, итог, сообщение о промокоде
    private fun refresh() {
        val hasItems = CartRepository.getItems().isNotEmpty()
        binding.scrollCart.isVisible = hasItems
        binding.layoutSummary.isVisible = hasItems && !keyboardOpen
        binding.layoutEmpty.isVisible = !hasItems

        binding.tvTotal.text = getString(R.string.price_format, CartRepository.total())
        adapter.notifyDataSetChanged()
        showPromoMessage()
    }

    private fun showShop() {
        binding.tvShopAddress.text = ShopRepository.shops[CartRepository.selectedShopIndex]
    }

    // Окно со списком кофеен
    // Нижняя панель со списком кофеен
    private fun chooseShop() {
        ShopBottomSheet().show(parentFragmentManager, "shops")
    }

    private fun applyPromo() {
        hideKeyboard()
        val code = binding.etPromo.text.toString().trim()
        if (CartRepository.applyPromo(code)) {
            refresh()
        } else {
            // Такого промокода нет
            binding.tvPromoMessage.isVisible = true
            binding.tvPromoMessage.setTextColor(ContextCompat.getColor(requireContext(), R.color.error))
            binding.tvPromoMessage.setText(R.string.cart_promo_invalid)
        }
    }

    // Закрывает клавиатуру после нажатия «Применить»
    private fun hideKeyboard() {
        val imm = requireContext().getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
        imm.hideSoftInputFromWindow(binding.etPromo.windowToken, 0)
        binding.etPromo.clearFocus()
    }

    // Сообщение под полем промокода: сколько сэкономили или что нужно для скидки
    private fun showPromoMessage() {
        if (CartRepository.appliedPromo == null) {
            binding.tvPromoMessage.isVisible = false
            return
        }
        val discount = CartRepository.discount()
        binding.tvPromoMessage.isVisible = true
        binding.tvPromoMessage.setTextColor(ContextCompat.getColor(requireContext(), R.color.primary))
        binding.tvPromoMessage.text = if (discount > 0) {
            getString(R.string.cart_promo_applied_format, discount)
        } else {
            getString(R.string.cart_promo_need_large)
        }
    }

    private fun placeOrder() {
        if (CartRepository.getItems().isEmpty()) return

        // На шаге 7 здесь заказ будет сохраняться в историю
        CartRepository.clear()
        binding.etPromo.text?.clear()
        refresh()
        Toast.makeText(requireContext(), R.string.cart_order_done, Toast.LENGTH_SHORT).show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        keyboardWatcher?.stop()
        keyboardWatcher = null
        keyboardOpen = false
        _binding = null
    }
}