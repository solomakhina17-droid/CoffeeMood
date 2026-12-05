package com.example.coffeemood

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.example.coffeemood.databinding.FragmentHomeBinding

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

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

        // Кнопка «i» открывает экран автора (явный Intent)
        binding.btnAbout.setOnClickListener {
            startActivity(Intent(requireContext(), AuthorActivity::class.java))
        }

        // Плитки категорий. Номера: 1 Кофе, 2 Чай, 3 Матча, 4 Десерты
        binding.cardCoffee.setOnClickListener { openCategory(1, R.string.category_coffee) }
        binding.cardTea.setOnClickListener { openCategory(2, R.string.category_tea) }
        binding.cardMatcha.setOnClickListener { openCategory(3, R.string.category_matcha) }
        binding.cardDessert.setOnClickListener { openCategory(4, R.string.category_dessert) }
    }

    // Открывает экран списка выбранной категории
    private fun openCategory(categoryId: Int, titleRes: Int) {
        parentFragmentManager.beginTransaction()
            .replace(R.id.fragmentContainer, CategoryFragment.newInstance(categoryId, titleRes))
            .addToBackStack(null)
            .commit()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}