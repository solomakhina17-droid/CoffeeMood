package com.example.coffeemood

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.coffeemood.adapter.OrdersAdapter
import com.example.coffeemood.data.OrderRepository
import com.example.coffeemood.databinding.FragmentOrdersBinding
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class OrdersFragment : Fragment() {

    private var _binding: FragmentOrdersBinding? = null
    private val binding get() = _binding!!

    private lateinit var adapter: OrdersAdapter
    private var refreshJob: Job? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentOrdersBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.btnBack.setOnClickListener { parentFragmentManager.popBackStack() }

        adapter = OrdersAdapter(OrderRepository.getAll()) { order ->
            parentFragmentManager.beginTransaction().setReorderingAllowed(true)
                .replace(R.id.fragmentContainer, OrderDetailsFragment.newInstance(order.number))
                .addToBackStack(null)
                .commit()
        }
        binding.rvOrders.layoutManager = LinearLayoutManager(requireContext())
        binding.rvOrders.adapter = adapter
        showOrders()
    }

    override fun onResume() {
        super.onResume()
        // Пока экран на виду, раз в 10 секунд обновляем заказы и статусы из базы
        refreshJob = viewLifecycleOwner.lifecycleScope.launch {
            while (isActive) {
                try {
                    OrderRepository.refresh()
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    Log.e("Orders", "Не удалось обновить заказы", e)
                }
                showOrders()
                delay(10_000)
            }
        }
    }

    override fun onPause() {
        super.onPause()
        refreshJob?.cancel()
    }

    private fun showOrders() {
        val b = _binding ?: return
        val orders = OrderRepository.getAll()
        adapter.setOrders(orders)
        b.tvOrdersEmpty.isVisible = orders.isEmpty()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        refreshJob?.cancel()
        _binding = null
    }
}