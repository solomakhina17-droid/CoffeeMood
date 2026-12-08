package com.example.coffeemood

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.InputMethodManager
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import com.example.coffeemood.data.CartItem
import com.example.coffeemood.data.CartRepository
import com.example.coffeemood.data.ShopRepository
import com.example.coffeemood.databinding.FragmentCartBinding
import com.example.coffeemood.databinding.ItemCartBinding
import android.graphics.Paint
import com.example.coffeemood.data.OrderRepository
import com.example.coffeemood.data.UserRepository
import android.util.Log
import androidx.lifecycle.lifecycleScope
import io.github.jan.supabase.exceptions.HttpRequestException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

class CartFragment : Fragment() {

    private var _binding: FragmentCartBinding? = null
    private val binding get() = _binding!!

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
        CartRepository.appliedPromo?.let { binding.etPromo.setText(it.code) }

        refresh()
    }

    private fun refresh() {
        val hasItems = CartRepository.getItems().isNotEmpty()
        binding.scrollCart.isVisible = hasItems
        binding.layoutSummary.isVisible = hasItems && !keyboardOpen
        binding.layoutEmpty.isVisible = !hasItems

        binding.tvTotal.text = getString(R.string.price_format, CartRepository.total())
        showItems()
        showPromoMessage()
    }

    // Рисует строки корзины
    private fun showItems() {
        val container = binding.layoutCartItems
        container.removeAllViews()
        for (item in CartRepository.getItems().toList()) {
            val row = ItemCartBinding.inflate(layoutInflater, container, false)
            bindItem(row, item)
            container.addView(row.root)
        }
    }

    private fun bindItem(row: ItemCartBinding, item: CartItem) {
        row.tvCartItemName.text = item.product.name

        // Строки «Размер: S» и название молока (у десертов их нет)
        val lines = mutableListOf<String>()
        item.size?.let { lines.add(getString(R.string.cart_size_format, it.name)) }
        item.milk?.let { lines.add(it.name) }
        row.tvCartItemOptions.text = lines.joinToString("\n")
        row.tvCartItemOptions.isVisible = lines.isNotEmpty()

        // Цена с учётом скидки, старая цена зачёркнута
        val fullUnit = item.unitPrice
        val nowUnit = CartRepository.discountedPrice(item.product, fullUnit)
        row.tvCartItemPrice.text = getString(R.string.price_format, nowUnit * item.quantity)

        val hasDiscount = nowUnit != fullUnit
        row.tvCartItemOldPrice.isVisible = hasDiscount
        if (hasDiscount) {
            row.tvCartItemOldPrice.text = getString(R.string.price_format, fullUnit * item.quantity)
            row.tvCartItemOldPrice.paintFlags =
                row.tvCartItemOldPrice.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
        }
        row.tvQuantity.text = item.quantity.toString()

        ImageLoader.load(row.ivCartItem, item.product.imageName)

        row.btnPlus.setOnClickListener {
            CartRepository.changeQuantity(item, +1)
            refresh()
        }
        row.btnMinus.setOnClickListener {
            CartRepository.changeQuantity(item, -1)
            refresh()
        }
    }

    private fun showShop() {
        binding.tvShopAddress.text = ShopRepository.shops[CartRepository.selectedShopIndex]
    }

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
            binding.tvPromoMessage.isVisible = true
            binding.tvPromoMessage.setTextColor(ContextCompat.getColor(requireContext(), R.color.error))
            binding.tvPromoMessage.setText(R.string.cart_promo_invalid)
        }
    }

    // Сообщение под полем промокода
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

        // Гость не может оформить заказ
        if (!UserRepository.isLoggedIn) {
            LoginRequiredBottomSheet().show(parentFragmentManager, "login_required")
            return
        }

        binding.btnOrder.isEnabled = false
        val appContext = requireContext().applicationContext

        viewLifecycleOwner.lifecycleScope.launch {
            try {
                // Заказ сохраняется в базе
                if (OrderRepository.create()) {
                    CartRepository.clear()
                    _binding?.etPromo?.text?.clear()
                    if (_binding != null) refresh()
                    Toast.makeText(appContext, R.string.cart_order_done, Toast.LENGTH_SHORT).show()
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: HttpRequestException) {
                Toast.makeText(appContext, R.string.common_no_internet, Toast.LENGTH_SHORT).show()
            } catch (e: Exception) {
                Log.e("Orders", "Не удалось оформить заказ", e)
                Toast.makeText(appContext, R.string.error_generic, Toast.LENGTH_SHORT).show()
            } finally {
                _binding?.btnOrder?.isEnabled = true
            }
        }
    }

    // Закрывает клавиатуру после нажатия «Применить»
    private fun hideKeyboard() {
        val imm = requireContext().getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
        imm.hideSoftInputFromWindow(binding.etPromo.windowToken, 0)
        binding.etPromo.clearFocus()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        keyboardWatcher?.stop()
        keyboardWatcher = null
        keyboardOpen = false
        _binding = null
    }
}