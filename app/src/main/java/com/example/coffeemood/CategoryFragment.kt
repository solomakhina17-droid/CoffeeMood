package com.example.coffeemood

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.GridLayoutManager
import com.example.coffeemood.adapter.ProductAdapter
import com.example.coffeemood.data.ProductRepository
import com.example.coffeemood.databinding.FragmentCategoryBinding

class CategoryFragment : Fragment() {

    private var _binding: FragmentCategoryBinding? = null
    private val binding get() = _binding!!

    private var categoryId: Int = 0
    private var titleRes: Int = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        categoryId = requireArguments().getInt(ARG_CATEGORY_ID)
        titleRes = requireArguments().getInt(ARG_TITLE_RES)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCategoryBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.tvCategoryTitle.setText(titleRes)

        binding.btnBack.setOnClickListener {
            parentFragmentManager.popBackStack()
        }

        // Берём товары этой категории и показываем сеткой в 2 колонки
        val products = ProductRepository.getByCategory(categoryId)
        binding.rvProducts.layoutManager = GridLayoutManager(requireContext(), 2)
        binding.rvProducts.adapter = ProductAdapter(products) { product ->
            parentFragmentManager.beginTransaction()
                .replace(R.id.fragmentContainer, ProductDetailFragment.newInstance(product.id))
                .addToBackStack(null)
                .commit()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        private const val ARG_CATEGORY_ID = "category_id"
        private const val ARG_TITLE_RES = "title_res"

        fun newInstance(categoryId: Int, titleRes: Int) = CategoryFragment().apply {
            arguments = bundleOf(
                ARG_CATEGORY_ID to categoryId,
                ARG_TITLE_RES to titleRes
            )
        }
    }
}