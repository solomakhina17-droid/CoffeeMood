package com.example.coffeemood

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.os.bundleOf
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.coffeemood.data.CartRepository
import com.example.coffeemood.data.Order
import com.example.coffeemood.data.OrderRepository
import com.example.coffeemood.databinding.FragmentOrderDetailsBinding
import com.example.coffeemood.databinding.ItemCartBinding
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class OrderDetailsFragment : Fragment() {

    private var _binding: FragmentOrderDetailsBinding? = null
    private val binding get() = _binding!!

    private lateinit var order: Order
    private var refreshJob: Job? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        order = OrderRepository.getByNumber(requireArguments().getInt(ARG_NUMBER))!!
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentOrderDetailsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.btnBack.setOnClickListener { parentFragmentManager.popBackStack() }

        binding.tvOrderDate.text = OrderUi.formatDate(order.createdAt)
        binding.tvOrderNumber.text = getString(R.string.order_number_format, order.number)

        showItems()

        binding.btnRepeatOrder.setOnClickListener {
            for (item in order.items) {
                repeat(item.quantity) {
                    CartRepository.add(item.product, item.size, item.milk)
                }
            }
            (requireActivity() as MainActivity).openCartTab()
        }
    }

    private fun showItems() {
        val container = binding.layoutOrderItems
        container.removeAllViews()
        for (item in order.items) {
            val row = ItemCartBinding.inflate(layoutInflater, container, false)

            row.tvCartItemName.text = item.product.name

            val options = OrderUi.optionsText(requireContext(), item)
            row.tvCartItemOptions.text = options
            row.tvCartItemOptions.isVisible = options.isNotEmpty()

            row.tvCartItemPrice.text = getString(R.string.price_format, item.unitPrice * item.quantity)

            // Вместо счётчика пишем «1 шт.»
            row.layoutStepper.isVisible = false
            row.tvCartItemOldPrice.isVisible = true
            row.tvCartItemOldPrice.text = getString(R.string.order_quantity_format, item.quantity)

            OrderUi.setProductImage(row.ivCartItem, item.product)
            container.addView(row.root)
        }
    }

    override fun onResume() {
        super.onResume()
        OrderUi.bindProgress(binding.includeProgress, OrderRepository.statusOf(order))
        refreshJob = viewLifecycleOwner.lifecycleScope.launch {
            while (isActive) {
                delay(10_000)
                try {
                    OrderRepository.refresh()
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    Log.e("Orders", "Не удалось обновить заказ", e)
                }
                _binding?.let {
                    OrderUi.bindProgress(it.includeProgress, OrderRepository.statusOf(order))
                }
            }
        }
    }

    override fun onPause() {
        super.onPause()
        refreshJob?.cancel()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        refreshJob?.cancel()
        _binding = null
    }

    companion object {
        private const val ARG_NUMBER = "order_number"

        fun newInstance(orderNumber: Int) = OrderDetailsFragment().apply {
            arguments = bundleOf(ARG_NUMBER to orderNumber)
        }
    }
}
