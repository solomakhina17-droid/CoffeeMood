package com.example.coffeemood

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.coffeemood.adapter.PromoAdapter
import com.example.coffeemood.data.PromoRepository
import com.example.coffeemood.databinding.FragmentPromoBinding

class PromoFragment : Fragment() {

    private var _binding: FragmentPromoBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentPromoBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val promos = PromoRepository.getAll()

        // Если акций нет, показываем «Здесь пока пусто»
        binding.tvPromoEmpty.isVisible = promos.isEmpty()

        binding.rvPromos.layoutManager = LinearLayoutManager(requireContext())
        binding.rvPromos.adapter = PromoAdapter(promos)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}