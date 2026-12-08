package com.example.coffeemood

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import androidx.core.os.bundleOf
import androidx.core.view.isVisible
import androidx.core.widget.doAfterTextChanged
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
        (dialog as? BottomSheetDialog)?.behavior?.apply {
            state = BottomSheetBehavior.STATE_EXPANDED
            skipCollapsed = true
        }
        // Панель поднимается над клавиатурой, когда вводишь адрес
        dialog?.window?.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.btnCloseShops.setOnClickListener { dismiss() }

        showShops("")
        binding.etShopSearch.doAfterTextChanged { showShops(it?.toString().orEmpty()) }
    }

    private fun showShops(query: String) {
        val b = _binding ?: return
        val container = b.layoutShops
        container.removeAllViews()

        val q = query.trim().lowercase()
        var found = 0

        ShopRepository.shops.forEachIndexed { index, address ->
            if (q.isNotEmpty() && !address.lowercase().contains(q)) return@forEachIndexed
            found++

            val row = ItemShopBinding.inflate(layoutInflater, container, false)
            row.tvShopRowAddress.text = address

            // Выбранная кофейня закрашена и с галочкой
            val isChosen = index == CartRepository.selectedShopIndex
            row.root.isSelected = isChosen
            row.ivShopCheck.isVisible = isChosen

            row.root.setOnClickListener {
                CartRepository.selectedShopIndex = index
                parentFragmentManager.setFragmentResult(RESULT_KEY, bundleOf())
                dismiss()
            }
            container.addView(row.root)
        }
        b.tvShopsEmpty.isVisible = found == 0
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        const val RESULT_KEY = "shop_changed"
    }
}