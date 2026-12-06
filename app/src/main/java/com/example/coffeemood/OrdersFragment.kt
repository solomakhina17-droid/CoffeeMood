package com.example.coffeemood

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.coffeemood.adapter.OrdersAdapter
import com.example.coffeemood.data.OrderRepository
import com.example.coffeemood.databinding.FragmentOrdersBinding

class OrdersFragment : Fragment() {

    private var _binding: FragmentOrdersBinding? = null
    private val binding get() = _binding!!

    private lateinit var adapter: OrdersAdapter

    // Статусы в списке обновляются раз в 3 секунды
    private val handler = Handler(Looper.getMainLooper())
    private val refreshTask = object : Runnable {
        override fun run() {
            if (_binding != null) adapter.notifyDataSetChanged()
            handler.postDelayed(this, 3000)
        }
    }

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

        val orders = OrderRepository.getAll()
        binding.tvOrdersEmpty.isVisible = orders.isEmpty()

        adapter = OrdersAdapter(orders) { order ->
            parentFragmentManager.beginTransaction()
                .replace(R.id.fragmentContainer, OrderDetailsFragment.newInstance(order.number))
                .addToBackStack(null)
                .commit()
        }
        binding.rvOrders.layoutManager = LinearLayoutManager(requireContext())
        binding.rvOrders.adapter = adapter
    }

    override fun onResume() {
        super.onResume()
        handler.postDelayed(refreshTask, 3000)
    }

    override fun onPause() {
        super.onPause()
        handler.removeCallbacks(refreshTask)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        handler.removeCallbacks(refreshTask)
        _binding = null
    }
}