package com.example.coffeemood

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.PagerSnapHelper
import androidx.recyclerview.widget.RecyclerView
import com.example.coffeemood.adapter.CurrentOrdersAdapter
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
    private lateinit var ordersAdapter: CurrentOrdersAdapter
    private var snapHelper = PagerSnapHelper()

    private var dotsCount = 0
    private var currentPage = 0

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

        binding.btnAbout.setOnClickListener {
            startActivity(Intent(requireContext(), AuthorActivity::class.java))
        }

        // Плитки категорий
        binding.cardCoffee.setOnClickListener { openCategory(1, R.string.category_coffee) }
        binding.cardTea.setOnClickListener { openCategory(2, R.string.category_tea) }
        binding.cardMatcha.setOnClickListener { openCategory(3, R.string.category_matcha) }
        binding.cardDessert.setOnClickListener { openCategory(4, R.string.category_dessert) }

        // Карусель текущих заказов
        dotsCount = 0
        currentPage = 0
        ordersAdapter = CurrentOrdersAdapter(emptyList()) { order ->
            parentFragmentManager.beginTransaction()
                .setReorderingAllowed(true)
                .replace(R.id.fragmentContainer, OrderDetailsFragment.newInstance(order.number))
                .addToBackStack(null)
                .commit()
        }
        val layoutManager = LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)
        binding.rvCurrentOrders.layoutManager = layoutManager
        binding.rvCurrentOrders.adapter = ordersAdapter
        snapHelper = PagerSnapHelper()
        snapHelper.attachToRecyclerView(binding.rvCurrentOrders)

        // Когда листание остановилось, определяем страницу и обновляем точки
        binding.rvCurrentOrders.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrollStateChanged(recyclerView: RecyclerView, newState: Int) {
                if (newState == RecyclerView.SCROLL_STATE_IDLE) {
                    val snapView = snapHelper.findSnapView(layoutManager) ?: return
                    currentPage = recyclerView.getChildAdapterPosition(snapView)
                    updateDots()
                }
            }
        })
    }

    override fun onResume() {
        super.onResume()
        // Сразу показываем то, что уже есть в памяти
        showCurrentOrders()
        refreshJob = viewLifecycleOwner.lifecycleScope.launch {
            while (isActive) {
                try {
                    OrderRepository.refresh()
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    Log.e("Orders", "Не удалось обновить заказы", e)
                }
                showCurrentOrders()
                delay(10_000)
            }
        }
    }

    override fun onPause() {
        super.onPause()
        refreshJob?.cancel()
    }

    // Показывает карусель, если есть заказы, которые ещё не выданы
    private fun showCurrentOrders() {
        val b = _binding ?: return
        val orders = OrderRepository.currentOrders()
        b.layoutCurrentOrders.isVisible = orders.isNotEmpty()
        if (orders.isEmpty()) return

        ordersAdapter.setOrders(orders)
        if (currentPage >= orders.size) currentPage = orders.size - 1
        if (orders.size != dotsCount) buildDots(orders.size)
        updateDots()
    }

    // Создаёт точки по числу заказов (при одном заказе точек нет)
    private fun buildDots(count: Int) {
        val container = binding.layoutDots
        container.removeAllViews()
        dotsCount = count
        container.isVisible = count > 1
        if (count <= 1) return

        val margin = (3 * resources.displayMetrics.density).toInt()
        repeat(count) {
            val dot = View(requireContext())
            dot.setBackgroundResource(R.drawable.bg_page_dot)
            val params = LinearLayout.LayoutParams(0, 0)
            params.setMargins(margin, 0, margin, 0)
            dot.layoutParams = params
            container.addView(dot)
        }
    }

    // Точка текущего заказа крупнее и ярче остальных
    private fun updateDots() {
        val container = _binding?.layoutDots ?: return
        val density = resources.displayMetrics.density
        for (i in 0 until container.childCount) {
            val dot = container.getChildAt(i)
            val selected = i == currentPage
            val size = ((if (selected) 9 else 6) * density).toInt()
            dot.isSelected = selected
            val params = dot.layoutParams as LinearLayout.LayoutParams
            params.width = size
            params.height = size
            dot.layoutParams = params
        }
    }

    // Открывает экран списка выбранной категории
    private fun openCategory(categoryId: Int, titleRes: Int) {
        parentFragmentManager.beginTransaction()
            .setReorderingAllowed(true)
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