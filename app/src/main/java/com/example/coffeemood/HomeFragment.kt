package com.example.coffeemood

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.coffeemood.data.OrderRepository
import com.example.coffeemood.databinding.FragmentHomeBinding
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    private var refreshJob: Job? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Кнопка «i» открывает экран автора
        binding.btnAbout.setOnClickListener {
            startActivity(Intent(requireContext(), AuthorActivity::class.java))
        }

        // Плитки категорий
        binding.cardCoffee.setOnClickListener { openCategory(1, R.string.category_coffee) }
        binding.cardTea.setOnClickListener { openCategory(2, R.string.category_tea) }
        binding.cardMatcha.setOnClickListener { openCategory(3, R.string.category_matcha) }
        binding.cardDessert.setOnClickListener { openCategory(4, R.string.category_dessert) }
    }

    override fun onResume() {
        super.onResume()
        // Сразу показываем то, что уже есть в памяти
        showCurrentOrder()
        // Пока экран на виду, раз в 10 секунд берём свежие статусы из базы
        refreshJob = viewLifecycleOwner.lifecycleScope.launch {
            while (isActive) {
                try {
                    OrderRepository.refresh()
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    Log.e("Orders", "Не удалось обновить заказы", e)
                }
                showCurrentOrder()
                delay(10_000)
            }
        }
    }

    override fun onPause() {
        super.onPause()
        refreshJob?.cancel()
    }

    // Показывает блок текущего заказа, если есть заказ, который ещё не выдан
    private fun showCurrentOrder() {
        val b = _binding ?: return
        val order = OrderRepository.currentOrder()
        b.cardCurrentOrder.isVisible = order != null
        if (order == null) return

        val first = order.items.first()
        b.tvCurrentOrderName.text = first.product.name

        val options = if (order.items.size == 1) {
            OrderUi.optionsText(requireContext(), first)
        } else {
            getString(R.string.order_more_format, order.items.size - 1)
        }
        b.tvCurrentOrderOptions.text = options
        b.tvCurrentOrderOptions.isVisible = options.isNotEmpty()

        b.tvCurrentOrderPrice.text = getString(R.string.price_format, order.total)
        b.tvCurrentOrderQty.text = getString(R.string.order_quantity_format, order.totalCount)
        OrderUi.setProductImage(b.ivCurrentOrder, first.product)
        OrderUi.bindProgress(b.includeProgress, OrderRepository.statusOf(order))

        // Нажатие на блок открывает детали заказа
        b.cardCurrentOrder.setOnClickListener {
            parentFragmentManager.beginTransaction().setReorderingAllowed(true)
                .replace(R.id.fragmentContainer, OrderDetailsFragment.newInstance(order.number))
                .addToBackStack(null)
                .commit()
        }
    }

    // Открывает экран списка выбранной категории
    private fun openCategory(categoryId: Int, titleRes: Int) {
        parentFragmentManager.beginTransaction().setReorderingAllowed(true)
            .replace(R.id.fragmentContainer, CategoryFragment.newInstance(categoryId, titleRes))
            .addToBackStack(null)
            .commit()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        refreshJob?.cancel()
        _binding = null
    }
}