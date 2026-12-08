package com.example.coffeemood

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.GridLayoutManager
import com.example.coffeemood.adapter.ProductAdapter
import com.example.coffeemood.data.CartRepository
import com.example.coffeemood.data.OptionsRepository
import com.example.coffeemood.data.Product
import com.example.coffeemood.data.ProductRepository
import com.example.coffeemood.databinding.FragmentCategoryBinding

class CategoryFragment : Fragment() {

    private var _binding: FragmentCategoryBinding? = null
    private val binding get() = _binding!!

    private var categoryId: Int = 0
    private var titleRes: Int = 0

    private lateinit var adapter: ProductAdapter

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

        val products = ProductRepository.getByCategory(categoryId)
        adapter = ProductAdapter(
            products,
            onAddClick = { product -> addProduct(product) },
            onProductClick = { product -> openDetails(product) }
        )
        binding.rvProducts.layoutManager = GridLayoutManager(requireContext(), 2)
        binding.rvProducts.adapter = adapter

        // Когда панель выбора добавила товар в корзину, обновляем счётчики на карточках
        parentFragmentManager.setFragmentResultListener(
            OptionsBottomSheet.RESULT_KEY,
            viewLifecycleOwner
        ) { _, _ -> adapter.notifyDataSetChanged() }
    }

    // Нажатие на «+»: если есть что выбирать (размер или молоко), открываем панель.
    // Если выбора нет (десерты, эспрессо), сразу кладём в корзину.
    private fun addProduct(product: Product) {
        val needsChoice = OptionsRepository.getSizes(product).size > 1 ||
                OptionsRepository.getMilks(product).isNotEmpty()

        if (needsChoice) {
            OptionsBottomSheet.newInstance(product.id)
                .show(parentFragmentManager, "options")
        } else {
            CartRepository.addDefault(product)
            adapter.notifyDataSetChanged()
        }
    }

    // Нажатие на карточку открывает полную карточку товара
    private fun openDetails(product: Product) {
        parentFragmentManager.beginTransaction().setReorderingAllowed(true)
            .replace(R.id.fragmentContainer, ProductDetailFragment.newInstance(product.id))
            .addToBackStack(null)
            .commit()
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
