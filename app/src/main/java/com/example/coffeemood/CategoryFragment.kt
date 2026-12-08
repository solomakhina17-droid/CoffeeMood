package com.example.coffeemood

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import androidx.core.os.bundleOf
import androidx.core.view.isVisible
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.GridLayoutManager
import com.example.coffeemood.adapter.ProductAdapter
import com.example.coffeemood.data.CartRepository
import com.example.coffeemood.data.OptionsRepository
import com.example.coffeemood.data.Product
import com.example.coffeemood.data.ProductRepository
import com.example.coffeemood.data.SortOrder
import com.example.coffeemood.databinding.FragmentCategoryBinding

class CategoryFragment : Fragment() {

    private var _binding: FragmentCategoryBinding? = null
    private val binding get() = _binding!!

    private var categoryId: Int = 0
    private var titleRes: Int = 0

    private lateinit var adapter: ProductAdapter

    // Текущее состояние поиска и сортировки
    private var query = ""
    private var sortOrder = SortOrder.DEFAULT
    private var searchMode = false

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
        binding.btnBack.setOnClickListener { parentFragmentManager.popBackStack() }

        adapter = ProductAdapter(
            emptyList(),
            onAddClick = { product -> addProduct(product) },
            onProductClick = { product -> openDetails(product) }
        )
        binding.rvProducts.layoutManager = GridLayoutManager(requireContext(), 2)
        binding.rvProducts.adapter = adapter

        // Поиск
        binding.btnSearch.setOnClickListener { if (searchMode) closeSearch() else openSearch() }
        binding.etSearch.doAfterTextChanged {
            query = it?.toString().orEmpty()
            refreshList()
        }
        binding.etSearch.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                hideKeyboard()
                true
            } else {
                false
            }
        }

        // Сортировка
        binding.tvSort.setOnClickListener {
            SortBottomSheet.newInstance(sortOrder.ordinal).show(parentFragmentManager, "sort")
        }
        parentFragmentManager.setFragmentResultListener(
            SortBottomSheet.RESULT_KEY,
            viewLifecycleOwner
        ) { _, result ->
            sortOrder = SortOrder.values()[result.getInt(SortBottomSheet.KEY_ORDER)]
            refreshList()
        }

        // Когда панель выбора добавила товар в корзину, обновляем счётчики на карточках
        parentFragmentManager.setFragmentResultListener(
            OptionsBottomSheet.RESULT_KEY,
            viewLifecycleOwner
        ) { _, _ -> adapter.notifyDataSetChanged() }

        refreshList()
    }

    // Собирает список
    private fun refreshList() {
        val b = _binding ?: return
        b.tvSort.text = getString(R.string.sort_label_format, getString(sortOrder.labelRes))

        val q = query.trim().lowercase()
        val own = ProductRepository.getByCategory(categoryId)

        val list: List<Product>
        if (q.isEmpty()) {
            list = sort(own)
            adapter.setProducts(list, null)
        } else {
            val ownMatches = sort(own.filter { it.name.lowercase().contains(q) })
            val others = sort(
                ProductRepository.getAll().filter {
                    it.categoryId != categoryId && it.name.lowercase().contains(q)
                }
            )
            list = ownMatches + others
            adapter.setProducts(list, categoryId)
        }
        b.tvNoResults.isVisible = list.isEmpty()
    }

    private fun sort(list: List<Product>): List<Product> = when (sortOrder) {
        SortOrder.DEFAULT -> list.sortedBy { it.id }
        SortOrder.PRICE_ASC -> list.sortedBy { it.basePrice }
        SortOrder.PRICE_DESC -> list.sortedByDescending { it.basePrice }
        SortOrder.NAME -> list.sortedBy { it.name.lowercase() }
    }

    private fun openSearch() {
        searchMode = true
        binding.tvCategoryTitle.isVisible = false
        binding.etSearch.isVisible = true
        binding.etSearch.requestFocus()
        val imm = requireContext().getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
        imm.showSoftInput(binding.etSearch, InputMethodManager.SHOW_IMPLICIT)
    }

    private fun closeSearch() {
        searchMode = false
        binding.etSearch.setText("")
        binding.etSearch.isVisible = false
        binding.tvCategoryTitle.isVisible = true
        hideKeyboard()
        query = ""
        refreshList()
    }

    private fun hideKeyboard() {
        val imm = requireContext().getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
        imm.hideSoftInputFromWindow(binding.etSearch.windowToken, 0)
    }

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
        parentFragmentManager.beginTransaction()
            .setReorderingAllowed(true)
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