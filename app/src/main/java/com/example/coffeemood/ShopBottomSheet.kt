package com.example.coffeemood

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.os.bundleOf
import androidx.core.view.isVisible
import com.example.coffeemood.data.CartRepository
import com.example.coffeemood.data.ShopRepository
import com.example.coffeemood.databinding.BottomSheetShopsBinding
import com.example.coffeemood.databinding.ItemShopBinding
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.bottomsheet.BottomSheetDialogFragment

class ShopBottomSheet : BottomSheetDialogFragment() {

    private var _binding: BottomSheetShopsBinding? = null
    private val binding get() = _binding!!

    override fun getTheme(): Int = R.style.Theme_CoffeeMood_BottomSheetDialog

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = BottomSheetShopsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onStart() {
        super.onStart()
        (dialog as? BottomSheetDialog)?.behavior?.state = BottomSheetBehavior.STATE_EXPANDED
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.btnCloseShops.setOnClickListener { dismiss() }

        // Строка для каждой кофейни; выбранная закрашена и с галочкой
        ShopRepository.shops.forEachIndexed { index, address ->
            val row = ItemShopBinding.inflate(layoutInflater, binding.layoutShops, false)
            row.tvShopRowAddress.text = address

            val isChosen = index == CartRepository.selectedShopIndex
            row.root.isSelected = isChosen
            row.ivShopCheck.isVisible = isChosen

            row.root.setOnClickListener {
                CartRepository.selectedShopIndex = index
                parentFragmentManager.setFragmentResult(RESULT_KEY, bundleOf())
                dismiss()
            }
            binding.layoutShops.addView(row.root)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        const val RESULT_KEY = "shop_changed"
    }
}