package com.example.coffeemood

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.os.bundleOf
import androidx.core.view.isVisible
import com.example.coffeemood.data.SortOrder
import com.example.coffeemood.databinding.BottomSheetSortBinding
import com.example.coffeemood.databinding.ItemOptionBinding
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.bottomsheet.BottomSheetDialogFragment

// Панель выбора сортировки
class SortBottomSheet : BottomSheetDialogFragment() {

    private var _binding: BottomSheetSortBinding? = null
    private val binding get() = _binding!!

    override fun getTheme(): Int = R.style.Theme_CoffeeMood_BottomSheetDialog

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = BottomSheetSortBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onStart() {
        super.onStart()
        (dialog as? BottomSheetDialog)?.behavior?.state = BottomSheetBehavior.STATE_EXPANDED
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.btnCloseSort.setOnClickListener { dismiss() }

        val selected = requireArguments().getInt(ARG_SELECTED)
        SortOrder.values().forEach { order ->
            val row = ItemOptionBinding.inflate(layoutInflater, binding.layoutSortOptions, false)
            row.tvOptionTitle.text = getString(order.labelRes).replaceFirstChar { it.uppercase() }

            val isChosen = order.ordinal == selected
            row.root.isSelected = isChosen
            row.ivOptionCheck.isVisible = isChosen

            row.root.setOnClickListener {
                parentFragmentManager.setFragmentResult(RESULT_KEY, bundleOf(KEY_ORDER to order.ordinal))
                dismiss()
            }
            binding.layoutSortOptions.addView(row.root)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        const val RESULT_KEY = "sort_changed"
        const val KEY_ORDER = "order"
        private const val ARG_SELECTED = "selected"

        fun newInstance(selectedOrdinal: Int) = SortBottomSheet().apply {
            arguments = bundleOf(ARG_SELECTED to selectedOrdinal)
        }
    }
}