package com.example.coffeemood

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.example.coffeemood.databinding.BottomSheetLoginRequiredBinding
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.bottomsheet.BottomSheetDialogFragment

// показывается гостю при попытке оформить заказ
class LoginRequiredBottomSheet : BottomSheetDialogFragment() {

    private var _binding: BottomSheetLoginRequiredBinding? = null
    private val binding get() = _binding!!

    override fun getTheme(): Int = R.style.Theme_CoffeeMood_BottomSheetDialog

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = BottomSheetLoginRequiredBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onStart() {
        super.onStart()
        (dialog as? BottomSheetDialog)?.behavior?.state = BottomSheetBehavior.STATE_EXPANDED
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.btnCloseLogin.setOnClickListener { dismiss() }
        // Корзина гостя не очищается, после входа товары останутся
        binding.btnGoLogin.setOnClickListener { AuthActivity.open(requireContext()) }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}