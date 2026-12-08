package com.example.coffeemood

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.widget.Toast
import androidx.core.os.bundleOf
import androidx.lifecycle.lifecycleScope
import com.example.coffeemood.data.UserRepository
import com.example.coffeemood.databinding.BottomSheetConfirmEmailBinding
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import io.github.jan.supabase.exceptions.HttpRequestException
import io.github.jan.supabase.exceptions.RestException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

// Окно ввода кода из письма при регистрации
class ConfirmEmailBottomSheet : BottomSheetDialogFragment() {

    private var _binding: BottomSheetConfirmEmailBinding? = null
    private val binding get() = _binding!!

    private val email: String get() = requireArguments().getString(ARG_EMAIL).orEmpty()

    override fun getTheme(): Int = R.style.Theme_CoffeeMood_BottomSheetDialog

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = BottomSheetConfirmEmailBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onStart() {
        super.onStart()
        (dialog as? BottomSheetDialog)?.behavior?.apply {
            state = BottomSheetBehavior.STATE_EXPANDED
            skipCollapsed = true
        }
        dialog?.window?.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.tvConfirmHint.text = getString(R.string.confirm_hint_format, email)
        binding.btnCloseConfirm.setOnClickListener { dismiss() }
        binding.btnConfirm.setOnClickListener { confirm() }
        binding.tvConfirmResend.setOnClickListener { resend() }
    }

    private fun confirm() {
        val code = binding.etConfirmCode.text.toString().trim()
        binding.etConfirmCode.error = null
        if (code.isEmpty()) {
            binding.etConfirmCode.error = getString(R.string.error_empty_field)
            return
        }

        setBusy(true)
        val appContext = requireContext().applicationContext
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                UserRepository.confirmEmail(email, code)
                parentFragmentManager.setFragmentResult(RESULT_KEY, bundleOf())
                dismiss()
            } catch (e: CancellationException) {
                throw e
            } catch (e: HttpRequestException) {
                Toast.makeText(appContext, R.string.common_no_internet, Toast.LENGTH_SHORT).show()
            } catch (e: RestException) {
                _binding?.etConfirmCode?.error = getString(R.string.error_code_wrong)
            } catch (e: Exception) {
                Log.e("Confirm", "Ошибка подтверждения почты", e)
                Toast.makeText(appContext, R.string.error_generic, Toast.LENGTH_SHORT).show()
            } finally {
                if (_binding != null) setBusy(false)
            }
        }
    }

    private fun resend() {
        val appContext = requireContext().applicationContext
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                UserRepository.resendConfirmation(email)
                Toast.makeText(appContext, R.string.forgot_resent, Toast.LENGTH_SHORT).show()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("Confirm", "Не удалось отправить код", e)
                Toast.makeText(appContext, R.string.forgot_send_failed, Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun setBusy(busy: Boolean) {
        val b = _binding ?: return
        b.btnConfirm.isEnabled = !busy
        b.btnConfirm.alpha = if (busy) 0.5f else 1f
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        const val RESULT_KEY = "email_confirmed"
        private const val ARG_EMAIL = "email"

        fun newInstance(email: String) = ConfirmEmailBottomSheet().apply {
            arguments = bundleOf(ARG_EMAIL to email)
        }
    }
}