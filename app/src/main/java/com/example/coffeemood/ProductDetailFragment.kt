package com.example.coffeemood

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import androidx.core.os.bundleOf
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import com.example.coffeemood.data.CartRepository
import com.example.coffeemood.data.Milk
import com.example.coffeemood.data.OptionsRepository
import com.example.coffeemood.data.Product
import com.example.coffeemood.data.ProductRepository
import com.example.coffeemood.data.Size
import com.example.coffeemood.databinding.FragmentProductDetailBinding
import com.example.coffeemood.databinding.ItemChipBinding

class ProductDetailFragment : Fragment() {

    private var _binding: FragmentProductDetailBinding? = null
    private val binding get() = _binding!!

    private lateinit var product: Product
    private var selectedSize: Size? = null
    private var selectedMilk: Milk? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val productId = requireArguments().getInt(ARG_PRODUCT_ID)
        product = ProductRepository.getById(productId)!!
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProductDetailBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Название, описание и фото
        binding.tvProductName.setText(product.nameRes)
        binding.tvProductDescription.setText(product.descriptionRes)

        val imageId = resources.getIdentifier(product.imageName, "drawable", requireContext().packageName)
        if (imageId != 0) {
            binding.ivProductPhoto.setImageResource(imageId)
        }

        // Размеры (у десертов их нет, блок скрывается)
        val sizes = OptionsRepository.getSizes(product)
        selectedSize = sizes.firstOrNull()
        binding.layoutSizes.isVisible = sizes.isNotEmpty()
        addChips(binding.layoutSizes, sizes.map { it.name }) { index ->
            selectedSize = sizes[index]
            updatePrice()
        }

        // Молоко (у чая, эспрессо и десертов блок скрывается)
        val milks = OptionsRepository.getMilks(product)
        selectedMilk = milks.firstOrNull()
        binding.layoutMilkBlock.isVisible = milks.isNotEmpty()
        addChips(binding.layoutMilk, milks.map { getString(it.nameRes) }) { index ->
            selectedMilk = milks[index]
            updatePrice()
        }

        updatePrice()

        // Стрелка назад
        binding.btnBack.setOnClickListener {
            parentFragmentManager.popBackStack()
        }

        // Добавить в корзину
        binding.btnAddToCart.setOnClickListener {
            CartRepository.add(product, selectedSize, selectedMilk)
            Log.d("Cart", "В корзине штук: ${CartRepository.totalCount()}") // временно, уберём на шаге 6

            // На 1,5 секунды меняем текст кнопки, потом возвращаем
            binding.btnAddToCart.setText(R.string.product_added)
            binding.btnAddToCart.postDelayed({
                _binding?.btnAddToCart?.setText(R.string.product_add_to_cart)
            }, 1500)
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
                // Снимаем выделение со всех и выделяем нажатую
                for (i in 0 until container.childCount) {
                    container.getChildAt(i).isSelected = false
                }
                chip.isSelected = true
                onSelected(index)
            }
            container.addView(chip)
        }
    }

    // Цена = базовая + доплата за размер + доплата за молоко
    private fun updatePrice() {
        val price = product.basePrice + (selectedSize?.extraPrice ?: 0) + (selectedMilk?.extraPrice ?: 0)
        binding.tvProductPrice.text = getString(R.string.price_format, price)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        private const val ARG_PRODUCT_ID = "product_id"

        fun newInstance(productId: Int) = ProductDetailFragment().apply {
            arguments = bundleOf(ARG_PRODUCT_ID to productId)
        }
    }
}