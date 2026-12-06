package com.example.coffeemood

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.os.bundleOf
import androidx.core.view.isVisible
import com.example.coffeemood.data.CartRepository
import com.example.coffeemood.data.Milk
import com.example.coffeemood.data.OptionsRepository
import com.example.coffeemood.data.Product
import com.example.coffeemood.data.ProductRepository
import com.example.coffeemood.data.Size
import com.example.coffeemood.databinding.BottomSheetOptionsBinding
import com.example.coffeemood.databinding.ItemChipBinding
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.bottomsheet.BottomSheetDialogFragment

class OptionsBottomSheet : BottomSheetDialogFragment() {

    private var _binding: BottomSheetOptionsBinding? = null
    private val binding get() = _binding!!

    private lateinit var product: Product
    private var selectedSize: Size? = null
    private var selectedMilk: Milk? = null

    // Своя тема панели (прозрачная подложка, шрифты)
    override fun getTheme(): Int = R.style.Theme_CoffeeMood_BottomSheetDialog

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        product = ProductRepository.getById(requireArguments().getInt(ARG_PRODUCT_ID))!!
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = BottomSheetOptionsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onStart() {
        super.onStart()
        // Панель сразу раскрывается целиком
        (dialog as? BottomSheetDialog)?.behavior?.state = BottomSheetBehavior.STATE_EXPANDED
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.tvSheetTitle.setText(product.nameRes)
        binding.tvSheetPrice.text = getString(R.string.price_from_format, product.basePrice)

        // Размеры
        val sizes = OptionsRepository.getSizes(product)
        selectedSize = sizes.firstOrNull()
        binding.layoutSheetSizes.isVisible = sizes.isNotEmpty()
        addChips(binding.layoutSheetSizes, sizes.map { it.name }) { index ->
            selectedSize = sizes[index]
            updatePrice()
        }

        // Молоко (блок скрыт, если для товара его нет)
        val milks = OptionsRepository.getMilks(product)
        selectedMilk = milks.firstOrNull()
        binding.layoutSheetMilkBlock.isVisible = milks.isNotEmpty()
        addChips(binding.layoutSheetMilk, milks.map { getString(it.nameRes) }) { index ->
            selectedMilk = milks[index]
            updatePrice()
        }

        updatePrice()

        binding.btnCloseSheet.setOnClickListener { dismiss() }

        // Кнопка с ценой: кладёт товар в корзину, сообщает списку и закрывается
        binding.btnSheetAdd.setOnClickListener {
            CartRepository.add(product, selectedSize, selectedMilk)
            parentFragmentManager.setFragmentResult(RESULT_KEY, bundleOf())
            dismiss()
        }
    }

    // Создаёт кнопки-«таблетки» из item_chip. Первая выбрана сразу.
    private fun addChips(container: ViewGroup, titles: List<String>, onSelected: (Int) -> Unit) {
        container.removeAllViews()
        titles.forEachIndexed { index, title ->
            val chip = ItemChipBinding.inflate(layoutInflater, container, false).root
            chip.text = title
            chip.isSelected = index == 0
            chip.setOnClickListener {
                for (i in 0 until container.childCount) {
                    container.getChildAt(i).isSelected = false
                }
                chip.isSelected = true
                onSelected(index)
            }
            container.addView(chip)
        }
    }

    // Цена на кнопке = базовая + доплата за размер + доплата за молоко
    private fun updatePrice() {
        val price = product.basePrice + (selectedSize?.extraPrice ?: 0) + (selectedMilk?.extraPrice ?: 0)
        binding.btnSheetAdd.text = getString(R.string.price_format, price)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        const val RESULT_KEY = "cart_changed"
        private const val ARG_PRODUCT_ID = "product_id"

        fun newInstance(productId: Int) = OptionsBottomSheet().apply {
            arguments = bundleOf(ARG_PRODUCT_ID to productId)
        }
    }
}